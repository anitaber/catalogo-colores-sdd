package pe.sdd.colorcatalog.contract;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.sdd.colorcatalog.application.idempotency.IdempotentExecution;
import pe.sdd.colorcatalog.application.usecase.ApproveColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.DeleteColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetColorDetailUseCase;
import pe.sdd.colorcatalog.application.usecase.GetColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.GetRequestHistoryUseCase;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorRequestsUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorsUseCase;
import pe.sdd.colorcatalog.application.usecase.ValidateColorRequestUseCase;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.ColorNotFoundException;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorDetail;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.ColorController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestMapper;

/** Contrato de las consultas de la US3 según {@code api/openapi.yaml} (Principio II). T064. */
@WebMvcTest({ColorController.class, ColorRequestController.class})
@Import({ActorResolver.class, ColorRequestMapper.class})
class QueriesUS3ContractTest {

  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final Color VERDE =
      new Color("BAS-004", "Verde", ColorGroup.BASIC, "#008000", null, null, null, RecordStatus.ACTIVE, false, null);
  private static final Color VERDE_MAR =
      new Color("COL-000001", "Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004", NOW.toLocalDate(), null, RecordStatus.ACTIVE, false, 7L);

  @Autowired private MockMvc mvc;

  @MockitoBean private RegisterColorRequestUseCase register;
  @MockitoBean private EditColorRequestUseCase edit;
  @MockitoBean private VerifyColorRequestUseCase verifyUseCase;
  @MockitoBean private DeleteColorRequestUseCase delete;
  @MockitoBean private ApproveColorRequestUseCase approve;
  @MockitoBean private ReturnColorRequestUseCase returnRequest;
  @MockitoBean private RejectColorRequestUseCase reject;
  @MockitoBean private ValidateColorRequestUseCase validate; // CR-001
  @MockitoBean private IdempotentExecution idempotentExecution;
  @MockitoBean private SearchColorsUseCase searchColors;
  @MockitoBean private GetColorDetailUseCase colorDetail;
  @MockitoBean private SearchColorRequestsUseCase searchRequests;
  @MockitoBean private GetColorRequestUseCase getRequest;
  @MockitoBean private GetRequestHistoryUseCase history;

  private static ColorRequest drafted() {
    return ColorRequest.register(
        12L, new Actor("ana", Role.CREATOR), ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
  }

  @Test
  void searchColors_returnsPage_withFilters() throws Exception {
    ColorFilter filter = new ColorFilter(ColorGroup.HEXADECIMAL, "BAS-004", RecordStatus.ACTIVE, "verde");
    when(searchColors.search(filter, 1, 5)).thenReturn(new ResultPage<>(List.of(VERDE_MAR), 1, 5, 6));

    mvc.perform(
            get("/api/v1/colors?group=HEXADECIMAL&parentCode=BAS-004&status=ACTIVE&text=verde&page=1&size=5")
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].code").value("COL-000001"))
        .andExpect(jsonPath("$.content[0].parentCode").value("BAS-004"))
        .andExpect(jsonPath("$.page").value(1))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.totalElements").value(6))
        .andExpect(jsonPath("$.totalPages").value(2))
        .andExpect(jsonPath("$.message").doesNotExist());
  }

  @Test
  void searchColors_withoutParams_usesDefaults_andEmptyPageHasMessage() throws Exception {
    when(searchColors.search(new ColorFilter(null, null, null, null), 0, 20))
        .thenReturn(new ResultPage<>(List.of(), 0, 20, 0));

    mvc.perform(get("/api/v1/colors").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty())
        .andExpect(jsonPath("$.totalPages").value(0))
        .andExpect(jsonPath("$.message").value("No hay coincidencias con la búsqueda."));
  }

  @Test
  void paging_outOfRange_returns400() throws Exception {
    mvc.perform(get("/api/v1/colors?page=-1").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/v1/color-requests?size=101").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/v1/colors?size=0").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(searchColors, searchRequests);
  }

  @Test
  void getColorDetail_returnsColorWithChildren() throws Exception {
    when(colorDetail.get("BAS-004")).thenReturn(new ColorDetail(VERDE, List.of(VERDE_MAR)));

    mvc.perform(get("/api/v1/colors/BAS-004").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("BAS-004"))
        .andExpect(jsonPath("$.name").value("Verde"))
        .andExpect(jsonPath("$.children[0].code").value("COL-000001"));
  }

  @Test
  void getColorDetail_unknownCode_returns404_problemJson() throws Exception {
    when(colorDetail.get("BAS-999")).thenThrow(new ColorNotFoundException("BAS-999"));

    mvc.perform(get("/api/v1/colors/BAS-999").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("COLOR_NOT_FOUND"));
  }

  @Test
  void searchColorRequests_returnsPage() throws Exception {
    when(searchRequests.search(new RequestFilter(RequestStatus.DRAFTED, "ana"), 0, 20))
        .thenReturn(new ResultPage<>(List.of(drafted()), 0, 20, 1));

    mvc.perform(
            get("/api/v1/color-requests?status=DRAFTED&creator=ana")
                .header("X-Usuario", "luis")
                .header("X-Rol", "APPROVER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].id").value(12))
        .andExpect(jsonPath("$.content[0].status").value("DRAFTED"))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1));
  }

  @Test
  void getColorRequest_and_history() throws Exception {
    ColorRequest request = drafted();
    when(getRequest.get(12L)).thenReturn(request);
    when(history.history(12L)).thenReturn(request.history());

    mvc.perform(get("/api/v1/color-requests/12").header("X-Usuario", "eva").header("X-Rol", "CREATOR"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.creatorId").value("ana"));
    mvc.perform(get("/api/v1/color-requests/12/history").header("X-Usuario", "eva").header("X-Rol", "CREATOR"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].action").value("REGISTERED"))
        .andExpect(jsonPath("$[0].userId").value("ana"))
        .andExpect(jsonPath("$[0].role").value("CREATOR"))
        .andExpect(jsonPath("$[0].occurredAt").value("2026-12-05T10:00:00-05:00"))
        .andExpect(jsonPath("$[0].fromStatus").doesNotExist())
        .andExpect(jsonPath("$[0].toStatus").value("DRAFTED"));
    verify(history).history(eq(12L));
  }

  @Test
  void getColorRequest_unknown_returns404() throws Exception {
    when(getRequest.get(99L)).thenThrow(new RequestNotFoundException(99L));
    when(history.history(99L)).thenThrow(new RequestNotFoundException(99L));

    mvc.perform(get("/api/v1/color-requests/99").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"));
    mvc.perform(get("/api/v1/color-requests/99/history").header("X-Usuario", "ana").header("X-Rol", "CREATOR"))
        .andExpect(status().isNotFound());
  }

  @Test
  void queries_withoutIdentity_return401() throws Exception {
    mvc.perform(get("/api/v1/colors")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/color-requests").header("X-Usuario", "ana"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(searchColors, searchRequests);
  }
}
