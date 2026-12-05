package pe.sdd.colorcatalog.infrastructure.rest;

import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pe.sdd.colorcatalog.application.idempotency.IdempotentExecution;
import pe.sdd.colorcatalog.application.idempotency.IdempotentRequest;
import pe.sdd.colorcatalog.application.idempotency.IdempotentResponse;
import pe.sdd.colorcatalog.application.usecase.ApproveColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.DeleteColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.infrastructure.rest.api.ColorRequestsApi;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ApprovalResult;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorProposal;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorRequest;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.DecisionComment;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.Role;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.VerificationResult;
import tools.jackson.databind.json.JsonMapper;

/**
 * Operaciones de las solicitudes de color: implementa la interfaz generada desde
 * {@code api/openapi.yaml} (Principio II). Los POST pasan por {@link IdempotentExecution}
 * (research R-05). Las operaciones de la US3 responden 501 hasta implementarse.
 */
@RestController
public class ColorRequestController implements ColorRequestsApi {

  private static final String REQUESTS = "/api/v1/color-requests";

  private final RegisterColorRequestUseCase register;
  private final EditColorRequestUseCase edit;
  private final VerifyColorRequestUseCase verify;
  private final DeleteColorRequestUseCase delete;
  private final ApproveColorRequestUseCase approve;
  private final ReturnColorRequestUseCase returnRequest;
  private final RejectColorRequestUseCase reject;
  private final IdempotentExecution idempotentExecution;
  private final ActorResolver actorResolver;
  private final ColorRequestMapper mapper;
  private final JsonMapper json;

  public ColorRequestController(
      RegisterColorRequestUseCase register,
      EditColorRequestUseCase edit,
      VerifyColorRequestUseCase verify,
      DeleteColorRequestUseCase delete,
      ApproveColorRequestUseCase approve,
      ReturnColorRequestUseCase returnRequest,
      RejectColorRequestUseCase reject,
      IdempotentExecution idempotentExecution,
      ActorResolver actorResolver,
      ColorRequestMapper mapper,
      JsonMapper json) {
    this.register = register;
    this.edit = edit;
    this.verify = verify;
    this.delete = delete;
    this.approve = approve;
    this.returnRequest = returnRequest;
    this.reject = reject;
    this.idempotentExecution = idempotentExecution;
    this.actorResolver = actorResolver;
    this.mapper = mapper;
    this.json = json;
  }

  @Override
  public ResponseEntity<ColorRequest> registerColorRequest(
      String xUsuario, Role xRol, String idempotencyKey, ColorProposal colorProposal) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    ProposedColor proposal = mapper.toDomain(colorProposal);
    return idempotent(
        actor,
        "POST " + REQUESTS,
        idempotencyKey,
        json.writeValueAsString(colorProposal),
        HttpStatus.CREATED,
        () -> mapper.toDto(register.register(actor, proposal)),
        ColorRequest.class);
  }

  @Override
  public ResponseEntity<ColorRequest> editColorRequest(
      String xUsuario, Role xRol, Long id, ColorProposal colorProposal) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return ResponseEntity.ok(mapper.toDto(edit.edit(actor, id, mapper.toDomain(colorProposal))));
  }

  @Override
  public ResponseEntity<VerificationResult> verifyColorRequest(
      Long id, String xUsuario, Role xRol, String idempotencyKey) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return idempotent(
        actor,
        "POST " + REQUESTS + "/" + id + "/verification",
        idempotencyKey,
        "",
        HttpStatus.OK,
        () -> mapper.toDto(verify.verify(actor, id)),
        VerificationResult.class);
  }

  @Override
  public ResponseEntity<ColorRequest> deleteColorRequest(
      Long id, String xUsuario, Role xRol, String idempotencyKey) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return idempotent(
        actor,
        "POST " + REQUESTS + "/" + id + "/deletion",
        idempotencyKey,
        "",
        HttpStatus.OK,
        () -> mapper.toDto(delete.delete(actor, id)),
        ColorRequest.class);
  }

  @Override
  public ResponseEntity<ApprovalResult> approveColorRequest(
      Long id, String xUsuario, Role xRol, String idempotencyKey) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return idempotent(
        actor,
        "POST " + REQUESTS + "/" + id + "/approval",
        idempotencyKey,
        "",
        HttpStatus.OK,
        () -> mapper.toDto(approve.approve(actor, id)),
        ApprovalResult.class);
  }

  @Override
  public ResponseEntity<ColorRequest> returnColorRequest(
      Long id, String xUsuario, Role xRol, String idempotencyKey, DecisionComment decisionComment) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return idempotent(
        actor,
        "POST " + REQUESTS + "/" + id + "/return",
        idempotencyKey,
        json.writeValueAsString(decisionComment),
        HttpStatus.OK,
        () -> mapper.toDto(returnRequest.returnWithComment(actor, id, decisionComment.getComment())),
        ColorRequest.class);
  }

  @Override
  public ResponseEntity<ColorRequest> rejectColorRequest(
      Long id, String xUsuario, Role xRol, String idempotencyKey, DecisionComment decisionComment) {
    Actor actor = actorResolver.resolve(xUsuario, xRol);
    return idempotent(
        actor,
        "POST " + REQUESTS + "/" + id + "/rejection",
        idempotencyKey,
        json.writeValueAsString(decisionComment),
        HttpStatus.OK,
        () -> mapper.toDto(reject.reject(actor, id, decisionComment.getComment())),
        ColorRequest.class);
  }

  /** Ejecuta la operación una sola vez por clave y devuelve la respuesta guardada (R-05). */
  private <T> ResponseEntity<T> idempotent(
      Actor actor,
      String operation,
      String key,
      String requestBody,
      HttpStatus status,
      Supplier<T> operationResult,
      Class<T> type) {
    IdempotentResponse response =
        idempotentExecution.execute(
            new IdempotentRequest(actor.userId(), operation, key, requestBody),
            () -> new IdempotentResponse(status.value(), json.writeValueAsString(operationResult.get())));
    return ResponseEntity.status(response.status()).body(json.readValue(response.body(), type));
  }
}
