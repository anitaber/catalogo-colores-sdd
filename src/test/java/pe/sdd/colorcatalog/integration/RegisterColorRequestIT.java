package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Registrar una solicitud contra MySQL (US1, FR-001, FR-002, RN-04, D14, D15, D18, D24). T038. */
class RegisterColorRequestIT extends AbstractIntegrationTest {

  @Test
  void US1_CA01_register_returns201Drafted_withRegisteredHistory() throws Exception {
    String json =
        register("ana", proposal("Turquesa", "BASIC", "#40E0D0", null))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("DRAFTED"))
            .andExpect(jsonPath("$.actionType").value("CREATION"))
            .andExpect(jsonPath("$.creatorId").value("ana"))
            .andExpect(jsonPath("$.proposal.name").value("Turquesa"))
            .andExpect(jsonPath("$.proposal.group").value("BASIC"))
            .andExpect(jsonPath("$.proposal.value").value("#40E0D0"))
            .andExpect(jsonPath("$.createdAt").isNotEmpty())
            .andReturn().getResponse().getContentAsString();
    long id = ((Number) com.jayway.jsonpath.JsonPath.read(json, "$.id")).longValue();

    Map<String, Object> entry =
        jdbc.queryForMap("SELECT action, from_status, to_status, user_id, role FROM request_history WHERE request_id = ?", id);
    assertThat(entry)
        .containsEntry("action", "REGISTERED")
        .containsEntry("to_status", "DRAFTED")
        .containsEntry("user_id", "ana")
        .containsEntry("role", "CREATOR");
    assertThat(entry.get("from_status")).isNull();
  }

  @Test
  void US1_CA09_D14_nameOfActiveColor_isRejected() throws Exception {
    for (String name : new String[] {"rojo", "  ROJO "}) {
      register("ana", proposal(name, "BASIC", "#FF0001", null))
          .andExpect(status().isUnprocessableContent())
          .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
          .andExpect(jsonPath("$.code").value("NAME_ALREADY_EXISTS"))
          .andExpect(jsonPath("$.rule").value("RN-04"));
    }
  }

  @Test
  void D15_nameOf151Characters_returns400() throws Exception {
    register("ana", proposal("A".repeat(151), "BASIC", "#40E0D0", null))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("REQUIRED_FIELD"));
    register("ana", proposal("B".repeat(150), "BASIC", "#40E0D0", null)).andExpect(status().isCreated());
  }

  @Test
  void D24_withoutGroup_returns400() throws Exception {
    register("ana", proposal("Sin grupo", null, "#40E0D0", null))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("REQUIRED_FIELD"));
  }

  @Test
  void US1_CA14_approverRole_returns403() throws Exception {
    mvc.perform(
            post(REQUESTS)
                .header("X-Usuario", "eva")
                .header("X-Rol", "APPROVER")
                .header("Idempotency-Key", "k-approver")
                .contentType(MediaType.APPLICATION_JSON)
                .content(proposal("Turquesa", "BASIC", "#40E0D0", null)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"));
  }

  @Test
  void R05_withoutIdempotencyKey_returns400() throws Exception {
    mvc.perform(
            post(REQUESTS)
                .header("X-Usuario", "ana")
                .header("X-Rol", "CREATOR")
                .contentType(MediaType.APPLICATION_JSON)
                .content(proposal("Turquesa", "BASIC", "#40E0D0", null)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MISSING"));
  }

  @Test
  void D18_numbersAreConsecutive_withoutGaps_evenWhenOneIsRejected() throws Exception {
    long first = registerId("ana", proposal("Lila", "BASIC", "#C8A2C8", null));
    register("ana", proposal("Rojo", "BASIC", "#FF0001", null)).andExpect(status().isUnprocessableContent());
    long second = registerId("ana", proposal("Lavanda", "BASIC", "#E6E6FA", null));

    assertThat(second).isEqualTo(first + 1);
  }
}
