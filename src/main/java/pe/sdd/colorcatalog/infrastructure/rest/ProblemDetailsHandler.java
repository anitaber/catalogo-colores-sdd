package pe.sdd.colorcatalog.infrastructure.rest;

import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pe.sdd.colorcatalog.application.idempotency.IdempotencyKeyReusedException;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.ColorNotFoundException;
import pe.sdd.colorcatalog.domain.exception.DomainException;
import pe.sdd.colorcatalog.domain.exception.FinalStateException;
import pe.sdd.colorcatalog.domain.exception.NotRequestOwnerException;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.Violation;

/**
 * Traduce los errores a {@code application/problem+json} (RFC 9457) con {@code code},
 * {@code rule} y {@code violations}, y mensajes en español (research R-11, FR-018).
 */
@RestControllerAdvice
public class ProblemDetailsHandler {

  static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

  private static final Map<HttpStatus, String> TITLES =
      Map.of(
          HttpStatus.BAD_REQUEST, "Petición no válida",
          HttpStatus.UNAUTHORIZED, "Usuario no identificado",
          HttpStatus.FORBIDDEN, "Acción no permitida",
          HttpStatus.NOT_FOUND, "No encontrado",
          HttpStatus.CONFLICT, "Estado no permitido",
          HttpStatus.UNPROCESSABLE_CONTENT, "Regla de negocio incumplida");

  @ExceptionHandler(DomainException.class)
  ResponseEntity<ProblemDetail> domain(DomainException ex) {
    ProblemDetail problem = problem(statusOf(ex), ex.getCode(), ex.getMessage());
    if (ex.getRule() != null) {
      problem.setProperty("rule", ex.getRule());
    }
    if (ex instanceof BusinessRuleException rules) {
      problem.setProperty("violations", rules.getViolations().stream().map(this::toMap).toList());
    }
    return respond(problem);
  }

  @ExceptionHandler(IdentityMissingException.class)
  ResponseEntity<ProblemDetail> identity(IdentityMissingException ex) {
    return respond(identityMissing(ex.getMessage()));
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  ResponseEntity<ProblemDetail> missingHeader(MissingRequestHeaderException ex) {
    String header = ex.getHeaderName();
    if (isIdentityHeader(header)) {
      return respond(identityMissing("Falta la cabecera " + header + "."));
    }
    if (IDEMPOTENCY_HEADER.equalsIgnoreCase(header)) {
      return respond(
          problem(
              HttpStatus.BAD_REQUEST,
              "IDEMPOTENCY_KEY_MISSING",
              "Falta la cabecera Idempotency-Key."));
    }
    return respond(
        problem(HttpStatus.BAD_REQUEST, "REQUIRED_FIELD", "Falta la cabecera " + header + "."));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  ResponseEntity<ProblemDetail> typeMismatch(MethodArgumentTypeMismatchException ex) {
    if (isIdentityHeader(headerName(ex.getParameter()))) {
      return respond(identityMissing("El rol '" + ex.getValue() + "' no es válido."));
    }
    return respond(
        problem(
            HttpStatus.BAD_REQUEST,
            "MALFORMED_REQUEST",
            "El valor '" + ex.getValue() + "' de " + ex.getName() + " no es válido."));
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  ResponseEntity<ProblemDetail> methodValidation(HandlerMethodValidationException ex) {
    boolean identity =
        ex.getParameterValidationResults().stream()
            .anyMatch(r -> isIdentityHeader(headerName(r.getMethodParameter())));
    if (identity) {
      return respond(identityMissing("Faltan el usuario o el rol en las cabeceras."));
    }
    return respond(
        problem(HttpStatus.BAD_REQUEST, "REQUIRED_FIELD", "Hay datos obligatorios vacíos o no válidos."));
  }

  /** Parámetros fuera de rango, como {@code page} negativo o {@code size} mayor que 100. */
  @ExceptionHandler(ConstraintViolationException.class)
  ResponseEntity<ProblemDetail> constraintViolation(ConstraintViolationException ex) {
    boolean identity =
        ex.getConstraintViolations().stream()
            .anyMatch(v -> v.getPropertyPath().toString().matches(".*\\.(xUsuario|xRol)$"));
    if (identity) {
      return respond(identityMissing("Faltan el usuario o el rol en las cabeceras."));
    }
    return respond(
        problem(HttpStatus.BAD_REQUEST, "REQUIRED_FIELD", "Hay datos obligatorios vacíos o no válidos."));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ProblemDetail> invalidBody(MethodArgumentNotValidException ex) {
    ProblemDetail problem =
        problem(HttpStatus.BAD_REQUEST, "REQUIRED_FIELD", "Hay datos obligatorios vacíos o no válidos.");
    List<Map<String, Object>> violations =
        ex.getBindingResult().getFieldErrors().stream()
            .map(
                e ->
                    toMap(
                        new Violation(
                            "REQUIRED_FIELD",
                            null,
                            e.getField(),
                            "El campo " + e.getField() + " no es válido.")))
            .toList();
    problem.setProperty("violations", violations);
    return respond(problem);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ProblemDetail> unreadable(HttpMessageNotReadableException ex) {
    return respond(
        problem(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "El cuerpo de la petición no es válido."));
  }

  private static HttpStatus statusOf(DomainException ex) {
    return switch (ex) {
      case RoleNotAllowedException e -> HttpStatus.FORBIDDEN;
      case NotRequestOwnerException e -> HttpStatus.FORBIDDEN;
      case RequestNotFoundException e -> HttpStatus.NOT_FOUND;
      case ColorNotFoundException e -> HttpStatus.NOT_FOUND;
      case TransitionNotAllowedException e -> HttpStatus.CONFLICT;
      case FinalStateException e -> HttpStatus.CONFLICT;
      case BusinessRuleException e -> HttpStatus.UNPROCESSABLE_CONTENT;
      case IdempotencyKeyReusedException e -> HttpStatus.UNPROCESSABLE_CONTENT;
      default -> HttpStatus.UNPROCESSABLE_CONTENT;
    };
  }

  private static boolean isIdentityHeader(String header) {
    return ActorResolver.USER_HEADER.equalsIgnoreCase(header)
        || ActorResolver.ROLE_HEADER.equalsIgnoreCase(header);
  }

  private static String headerName(MethodParameter parameter) {
    RequestHeader header = parameter.getParameterAnnotation(RequestHeader.class);
    if (header == null) {
      return null;
    }
    return header.value().isEmpty() ? header.name() : header.value();
  }

  private static ProblemDetail identityMissing(String detail) {
    return problem(HttpStatus.UNAUTHORIZED, "IDENTITY_MISSING", detail);
  }

  private static ProblemDetail problem(HttpStatus status, String code, String detail) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(TITLES.getOrDefault(status, status.getReasonPhrase()));
    problem.setProperty("code", code);
    return problem;
  }

  private Map<String, Object> toMap(Violation v) {
    var map = new java.util.LinkedHashMap<String, Object>();
    map.put("code", v.code());
    if (v.rule() != null) {
      map.put("rule", v.rule());
    }
    if (v.field() != null) {
      map.put("field", v.field());
    }
    map.put("message", v.message());
    return map;
  }

  private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
    return ResponseEntity.status(problem.getStatus()).body(problem);
  }
}
