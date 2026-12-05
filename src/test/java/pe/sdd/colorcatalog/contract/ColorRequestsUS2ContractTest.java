package pe.sdd.colorcatalog.contract;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
import pe.sdd.colorcatalog.application.usecase.GetColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetRequestHistoryUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorRequestsUseCase;
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ValidateColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestMapper;

/**
 * Contrato de las operaciones de la US2 según {@code api/openapi.yaml} (Principio II): aprobar,
 * observar y rechazar, con los casos de uso simulados. T050.
 */
@WebMvcTest(ColorRequestController.class)
@Import({ActorResolver.class, ColorRequestMapper.class})
class ColorRequestsUS2ContractTest {

  private static final String REQUESTS = "/api/v1/color-requests";
  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor LUIS = new Actor("luis", Role.APPROVER);
  private static final String COMMENT = "{\"comment\":\"Corregir el valor del color\"}";

  @Autowired private MockMvc mvc;

  @MockitoBean private RegisterColorRequestUseCase register;
  @MockitoBean private EditColorRequestUseCase edit;
  @MockitoBean private VerifyColorRequestUseCase verify;
  @MockitoBean private DeleteColorRequestUseCase delete;
  @MockitoBean private ApproveColorRequestUseCase approve;
  @MockitoBean private ReturnColorRequestUseCase returnRequest;
  @MockitoBean private RejectColorRequestUseCase reject;
  @MockitoBean private ValidateColorRequestUseCase validate; // CR-001
  @MockitoBean private IdempotentExecution idempotentExecution;
  // Consultas de la US3: el controlador las necesita, esta prueba no las usa.
  @MockitoBean private SearchColorRequestsUseCase searchRequests;
  @MockitoBean private GetColorRequestUseCase getRequest;
  @MockitoBean private GetRequestHistoryUseCase history;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void idempotencyRunsTheOperation() {
    when(idempotentExecution.execute(any(), any()))
        .thenAnswer(inv -> ((Supplier<IdempotentResponse>) inv.getArgument(1)).get());
  }

  private static ColorRequest validated() {
    ColorRequest request =
        ColorRequest.register(
            12L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
    request.verify(ANA, Optional.empty(), false, NOW.toLocalDate(), NOW);
    request.validate(new Actor("eva", Role.EVALUATOR), NOW); // CR-001: el Aprobador decide sobre VALIDATED
    return request;
  }

  @Test
  void approveColorRequest_returns200_withRequestAndColor() throws Exception {
    ColorRequest request = validated();
    Color color = request.approve(LUIS, () -> "COL-000001", false, LocalDate.of(2026, 12, 5), NOW);
    when(approve.approve(LUIS, 12L)).thenReturn(new ApprovalOutcome(request, color));

    mvc.perform(
            post(REQUESTS + "/12/approval")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.request.status").value("APPROVED"))
        .andExpect(jsonPath("$.request.approverId").value("luis"))
        .andExpect(jsonPath("$.request.colorCode").value("COL-000001"))
        .andExpect(jsonPath("$.color.code").value("COL-000001"))
        .andExpect(jsonPath("$.color.status").value("ACTIVE"))
        .andExpect(jsonPath("$.color.validFrom").value("2026-12-05"))
        .andExpect(jsonPath("$.color.protectedRecord").value(false))
        .andExpect(jsonPath("$.color.originRequestId").value(12));
  }

  @Test
  void returnColorRequest_withComment_returns200() throws Exception {
    ColorRequest request = validated();
    request.returnWithComment(LUIS, "Corregir el valor del color", NOW);
    when(returnRequest.returnWithComment(LUIS, 12L, "Corregir el valor del color")).thenReturn(request);

    mvc.perform(
            post(REQUESTS + "/12/return")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(COMMENT))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("RETURNED"));
  }

  @Test
  void rejectColorRequest_withComment_returns200() throws Exception {
    ColorRequest request = validated();
    request.reject(LUIS, "No corresponde", NOW);
    when(reject.reject(LUIS, 12L, "No corresponde")).thenReturn(request);

    mvc.perform(
            post(REQUESTS + "/12/rejection")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"comment\":\"No corresponde\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("REJECTED"));
  }

  @Test
  void decisions_withoutIdempotencyKey_return400() throws Exception {
    mvc.perform(post(REQUESTS + "/12/approval").header("X-Usuario", "luis").header("X-Rol", "APPROVER"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
    mvc.perform(
            post(REQUESTS + "/12/return")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(COMMENT))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
    verifyNoInteractions(approve, returnRequest);
  }

  @Test
  void approve_byCreator_returns403_problemJson() throws Exception {
    when(approve.approve(eq(ANA), anyLong()))
        .thenThrow(new RoleNotAllowedException("RN-07", "Solo un Aprobador puede decidir."));

    mvc.perform(
            post(REQUESTS + "/12/approval")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .header("Idempotency-Key", "k-4"))
        .andExpect(status().isForbidden())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-07"));
  }

  @Test
  void approve_drafted_returns409() throws Exception {
    when(approve.approve(any(), anyLong()))
        .thenThrow(new TransitionNotAllowedException(RequestStatus.DRAFTED, RequestStatus.APPROVED));

    mvc.perform(
            post(REQUESTS + "/12/approval")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-5"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.rule").value("RN-11"));
  }

  @Test
  void return_withoutComment_returns422_commentRequired() throws Exception {
    when(returnRequest.returnWithComment(any(), anyLong(), anyString()))
        .thenThrow(
            new BusinessRuleException(
                new Violation("COMMENT_REQUIRED", "RN-08", "comment", "El comentario es obligatorio.")));

    mvc.perform(
            post(REQUESTS + "/12/return")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-6")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"comment\":\"\"}"))
        .andExpect(status().isUnprocessableContent())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("COMMENT_REQUIRED"))
        .andExpect(jsonPath("$.violations[0].field").value("comment"));
  }
}
