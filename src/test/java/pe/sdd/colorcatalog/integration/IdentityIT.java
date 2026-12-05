package pe.sdd.colorcatalog.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import pe.sdd.colorcatalog.infrastructure.rest.ActorResolver;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.Role;

/**
 * Identidad por cabeceras X-Usuario y X-Rol (research R-04, FR-011). T015.
 *
 * <p>Las operaciones del contrato llegan en las historias; aquí se usa un controlador de prueba
 * que declara las cabeceras igual que las interfaces generadas desde {@code api/openapi.yaml}.
 */
@Import(IdentityIT.IdentityProbeController.class)
class IdentityIT extends AbstractIntegrationTest {

  private static final String PROBE = "/test/identity-probe";

  @Test
  void FR011_withoutUserHeader_returns401() throws Exception {
    mvc.perform(get(PROBE).header("X-Rol", "CREATOR"))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("IDENTITY_MISSING"))
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void FR011_withBlankUserHeader_returns401() throws Exception {
    mvc.perform(get(PROBE).header("X-Usuario", "   ").header("X-Rol", "CREATOR"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("IDENTITY_MISSING"));
  }

  @Test
  void FR011_withoutRoleHeader_returns401() throws Exception {
    mvc.perform(get(PROBE).header("X-Usuario", "ana"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("IDENTITY_MISSING"));
  }

  @Test
  void FR011_withUnknownRole_returns401() throws Exception {
    mvc.perform(get(PROBE).header("X-Usuario", "ana").header("X-Rol", "ADMIN"))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("IDENTITY_MISSING"))
        .andExpect(jsonPath("$.detail").isNotEmpty());
  }

  @Test
  void FR011_withUserAndRole_resolvesTheActor() throws Exception {
    mvc.perform(get(PROBE).header("X-Usuario", "ana").header("X-Rol", "APPROVER"))
        .andExpect(status().isOk())
        .andExpect(content().string("ana/APPROVER"));
  }

  /** CR-001 (T085): el rol Evaluador es una identidad válida (R-04, R-18). */
  @Test
  void CR001_evaluatorRole_resolvesTheActor() throws Exception {
    mvc.perform(get(PROBE).header("X-Usuario", "eva").header("X-Rol", "EVALUATOR"))
        .andExpect(status().isOk())
        .andExpect(content().string("eva/EVALUATOR"));
  }

  @RestController
  static class IdentityProbeController {

    private final ActorResolver actorResolver;

    IdentityProbeController(ActorResolver actorResolver) {
      this.actorResolver = actorResolver;
    }

    @GetMapping(PROBE)
    String probe(
        @RequestHeader(value = "X-Usuario", required = true) String xUsuario,
        @RequestHeader(value = "X-Rol", required = true) Role xRol) {
      var actor = actorResolver.resolve(xUsuario, xRol);
      return actor.userId() + "/" + actor.role();
    }
  }
}
