package pe.sdd.colorcatalog.contract;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.sdd.colorcatalog.application.idempotency.IdempotentExecution;
import pe.sdd.colorcatalog.application.idempotency.IdempotentResponse;
import pe.sdd.colorcatalog.application.usecase.ApproveColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.DeleteColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetRequestHistoryUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorRequestsUseCase;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ValidateColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestMapper;

/**
 * Contrato de las operaciones de la US1 según {@code api/openapi.yaml} (Principio II): rutas,
 * cabeceras, cuerpos y errores problem+json, con los casos de uso simulados. T029.
 */
@WebMvcTest(ColorRequestController.class)
@Import({ActorResolver.class, ColorRequestMapper.class})
class ColorRequestsUS1ContractTest {

  private static final String REQUESTS = "/api/v1/color-requests";
  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final String BODY = "{\"name\":\"Turquesa\",\"group\":\"BASIC\",\"value\":\"#40E0D0\"}";

  @Autowired private MockMvc mvc;

  @MockitoBean private RegisterColorRequestUseCase register;
  @MockitoBean private EditColorRequestUseCase edit;
  @MockitoBean private VerifyColorRequestUseCase verify;
  @MockitoBean private DeleteColorRequestUseCase delete;
  @MockitoBean private IdempotentExecution idempotentExecution;
  // Consultas de la US3: el controlador las necesita, esta prueba no las usa.
  @MockitoBean private SearchColorRequestsUseCase searchRequests;
  @MockitoBean private GetColorRequestUseCase getRequest;
  @MockitoBean private GetRequestHistoryUseCase history;
  // Operaciones de la US2: el controlador las necesita, esta prueba no las usa.
  @MockitoBean private ApproveColorRequestUseCase approve;
  @MockitoBean private ReturnColorRequestUseCase returnRequest;
  @MockitoBean private RejectColorRequestUseCase reject;
  @MockitoBean private ValidateColorRequestUseCase validate; // CR-001

  @BeforeEach
  @SuppressWarnings("unchecked")
  void idempotencyRunsTheOperation() {
    when(idempotentExecution.execute(any(), any()))
        .thenAnswer(inv -> ((Supplier<IdempotentResponse>) inv.getArgument(1)).get());
  }

  private static ColorRequest drafted() {
    return ColorRequest.register(
        12L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
  }

  @Test
  void registerColorRequest_returns201_withColorRequest() throws Exception {
    when(register.register(eq(ANA), any())).thenReturn(drafted());

    mvc.perform(
            post(REQUESTS)
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value(12))
        .andExpect(jsonPath("$.actionType").value("CREATION"))
        .andExpect(jsonPath("$.status").value("DRAFTED"))
        .andExpect(jsonPath("$.creatorId").value("ana"))
        .andExpect(jsonPath("$.proposal.name").value("Turquesa"))
        .andExpect(jsonPath("$.proposal.group").value("BASIC"))
        .andExpect(jsonPath("$.createdAt").value("2026-12-05T10:00:00-05:00"));
  }

  @Test
  void registerColorRequest_withoutIdempotencyKey_returns400() throws Exception {
    mvc.perform(
            post(REQUESTS)
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
    verifyNoInteractions(register);
  }

  @Test
  void registerColorRequest_withoutIdentity_returns401() throws Exception {
    mvc.perform(post(REQUESTS).header("Idempotency-Key", "k-1").contentType(MediaType.APPLICATION_JSON).content(BODY))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("IDENTITY_MISSING"));
  }

  @Test
  void registerColorRequest_withMalformedBody_returns400() throws Exception {
    mvc.perform(
            post(REQUESTS)
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
  }

  @Test
  void editColorRequest_returns200_withoutIdempotencyKey() throws Exception {
    when(edit.edit(eq(ANA), eq(12L), any())).thenReturn(drafted());

    mvc.perform(
            put(REQUESTS + "/12")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(12));
  }

  @Test
  void verifyColorRequest_returns200_withVerificationResultAndWarnings() throws Exception {
    ColorRequest request =
        ColorRequest.register(13L, ANA, ProposedColor.of("Rojo tráfico", ColorGroup.RAL, "RAL 3020", null), false, NOW);
    List<Warning> warnings = request.verify(ANA, Optional.empty(), false, LocalDate.of(2026, 12, 5), NOW);
    when(verify.verify(ANA, 13L)).thenReturn(new VerificationOutcome(request, warnings));

    mvc.perform(
            post(REQUESTS + "/13/verification")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.request.status").value("VERIFIED"))
        .andExpect(jsonPath("$.warnings[0].code").value("PARENT_RECOMMENDED"))
        .andExpect(jsonPath("$.warnings[0].message").isNotEmpty());
  }

  @Test
  void verifyColorRequest_businessRules_returnProblemWithViolations() throws Exception {
    when(verify.verify(any(), anyLong()))
        .thenThrow(
            new BusinessRuleException(
                List.of(
                    new Violation("INVALID_VALUE_FORMAT", "RN-01", "value", "El valor no corresponde al formato."),
                    new Violation("PARENT_NOT_ALLOWED", "RN-02", "parentCode", "El grupo no admite color padre."))));

    mvc.perform(
            post(REQUESTS + "/13/verification")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-3"))
        .andExpect(status().isUnprocessableContent())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(422))
        .andExpect(jsonPath("$.title").isNotEmpty())
        .andExpect(jsonPath("$.code").value("INVALID_VALUE_FORMAT"))
        .andExpect(jsonPath("$.rule").value("RN-01"))
        .andExpect(jsonPath("$.violations[0].field").value("value"))
        .andExpect(jsonPath("$.violations[1].code").value("PARENT_NOT_ALLOWED"));
  }

  @Test
  void deleteColorRequest_returns200_withColorRequest() throws Exception {
    ColorRequest request = drafted();
    request.delete(ANA, NOW);
    when(delete.delete(ANA, 12L)).thenReturn(request);

    mvc.perform(
            post(REQUESTS + "/12/deletion")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-4"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("DELETED"));
  }

  @Test
  void deleteColorRequest_withoutIdempotencyKey_returns400() throws Exception {
    mvc.perform(post(REQUESTS + "/12/deletion").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
  }
}
