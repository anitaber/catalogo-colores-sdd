package pe.sdd.colorcatalog.contract;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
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
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.ColorController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestController;
import pe.sdd.colorcatalog.infrastructure.rest.ColorRequestMapper;

/**
 * Errores que no son de negocio también salen en Problem Details, en español y con código
 * (Constitución II, FR-018). T081.
 */
@WebMvcTest({ColorController.class, ColorRequestController.class})
@Import({ActorResolver.class, ColorRequestMapper.class})
class GenericErrorsContractTest {

  @Autowired private MockMvc mvc;

  @MockitoBean private RegisterColorRequestUseCase register;
  @MockitoBean private EditColorRequestUseCase edit;
  @MockitoBean private VerifyColorRequestUseCase verifyUseCase;
  @MockitoBean private DeleteColorRequestUseCase deleteUseCase;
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

  @Test
  void T081_unknownRoute_returns404_ROUTE_NOT_FOUND() throws Exception {
    problem(mvc.perform(get("/api/v1/nada").header("X-Usuario", "ana").header("X-Rol", "CREATOR")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("ROUTE_NOT_FOUND"))
        .andExpect(jsonPath("$.title").value("No encontrado"))
        .andExpect(jsonPath("$.detail").value("La ruta /api/v1/nada no existe."));
  }

  @Test
  void T081_unsupportedMethod_returns405_METHOD_NOT_ALLOWED() throws Exception {
    problem(mvc.perform(delete("/api/v1/colors").header("X-Usuario", "ana").header("X-Rol", "CREATOR")))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"))
        .andExpect(jsonPath("$.title").value("Método no permitido"))
        .andExpect(jsonPath("$.detail").value("El método DELETE no está permitido en esta ruta."));
  }

  @Test
  void T081_unsupportedContentType_returns415_UNSUPPORTED_MEDIA_TYPE() throws Exception {
    problem(
            mvc.perform(
                post("/api/v1/color-requests")
                    .header("X-Usuario", "ana")
                    .header("X-Rol", "CREATOR")
                    .header("Idempotency-Key", "k-415")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("hola")))
        .andExpect(status().isUnsupportedMediaType())
        .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"))
        .andExpect(jsonPath("$.title").value("Tipo de contenido no soportado"))
        .andExpect(
            jsonPath("$.detail")
                .value("El tipo de contenido text/plain no está soportado; usa application/json."));
  }

  @Test
  void T081_unexpectedError_returns500_INTERNAL_ERROR_withoutInternalDetails() throws Exception {
    when(searchColors.search(any(), anyInt(), anyInt()))
        .thenThrow(new IllegalStateException("conexión perdida con jdbc:mysql://secreto"));

    problem(mvc.perform(get("/api/v1/colors").header("X-Usuario", "ana").header("X-Rol", "CREATOR")))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
        .andExpect(jsonPath("$.title").value("Error interno"))
        .andExpect(jsonPath("$.detail").value("Ocurrió un error inesperado. Intenta de nuevo más tarde."));
  }

  private static ResultActions problem(ResultActions result) throws Exception {
    return result.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
  }
}
