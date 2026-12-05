package pe.sdd.colorcatalog.contract;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetRequestHistoryUseCase;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorRequestsUseCase;
import pe.sdd.colorcatalog.application.usecase.ValidateColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestMapper;

/**
 * Contrato de la operación {@code validateColorRequest} según {@code api/openapi.yaml} 1.1.0
 * (CR-001, FR-019; Principio II), con el caso de uso simulado. T092.
 */
@WebMvcTest(ColorRequestController.class)
@Import({ActorResolver.class, ColorRequestMapper.class})
class ValidationCR001ContractTest {

  private static final String REQUESTS = "/api/v1/color-requests";
  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor EVA = new Actor("eva", Role.EVALUATOR);

  @Autowired private MockMvc mvc;

  @MockitoBean private ValidateColorRequestUseCase validate;
  @MockitoBean private IdempotentExecution idempotentExecution;
  // El controlador necesita los demás casos de uso; esta prueba no los usa.
  @MockitoBean private RegisterColorRequestUseCase register;
  @MockitoBean private EditColorRequestUseCase edit;
  @MockitoBean private VerifyColorRequestUseCase verify;
  @MockitoBean private DeleteColorRequestUseCase delete;
  @MockitoBean private ApproveColorRequestUseCase approve;
  @MockitoBean private ReturnColorRequestUseCase returnRequest;
  @MockitoBean private RejectColorRequestUseCase reject;
  @MockitoBean private SearchColorRequestsUseCase searchRequests;
  @MockitoBean private GetColorRequestUseCase getRequest;
  @MockitoBean private GetRequestHistoryUseCase history;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void idempotencyRunsTheOperation() {
    when(idempotentExecution.execute(any(), any()))
        .thenAnswer(inv -> ((Supplier<IdempotentResponse>) inv.getArgument(1)).get());
  }

  @Test
  void validateColorRequest_returns200_withValidatedRequest() throws Exception {
    ColorRequest request =
        ColorRequest.register(
            12L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
    request.verify(ANA, Optional.empty(), false, NOW.toLocalDate(), NOW);
    request.validate(EVA, NOW);
    when(validate.validate(EVA, 12L)).thenReturn(request);

    mvc.perform(
            post(REQUESTS + "/12/validation")
                .header("X-Usuario", "eva")
                .header("X-Rol", "EVALUATOR")
                .header("Idempotency-Key", "k-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(12))
        .andExpect(jsonPath("$.status").value("VALIDATED"))
        .andExpect(jsonPath("$.approverId").doesNotExist());
  }

  @Test
  void validateColorRequest_withoutIdempotencyKey_returns400() throws Exception {
    mvc.perform(post(REQUESTS + "/12/validation").header("X-Usuario", "eva").header("X-Rol", "EVALUATOR"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
    verifyNoInteractions(validate);
  }

  @Test
  void validateColorRequest_byApprover_returns403_problemJson() throws Exception {
    when(validate.validate(any(), anyLong()))
        .thenThrow(new RoleNotAllowedException("RN-13", "Solo un Evaluador puede validar."));

    mvc.perform(
            post(REQUESTS + "/12/validation")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-2"))
        .andExpect(status().isForbidden())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-13"));
  }
}
