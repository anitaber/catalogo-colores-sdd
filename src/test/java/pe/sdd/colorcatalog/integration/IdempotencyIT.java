package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** Reintentos con la misma Idempotency-Key en todos los POST (research R-05). T058. */
class IdempotencyIT extends AbstractIntegrationTest {

  private ResultActions post(String user, String role, String path, String key, String body) throws Exception {
    var request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(REQUESTS + path)
        .header("X-Usuario", user)
        .header("X-Rol", role)
        .header("Idempotency-Key", key);
    if (body != null) {
      request.contentType(MediaType.APPLICATION_JSON).content(body);
    }
    return mvc.perform(request);
  }

  /** Repite la llamada y comprueba que la segunda respuesta es idéntica a la primera. */
  private String twice(String user, String role, String path, String body) throws Exception {
    String key = UUID.randomUUID().toString();
    var first = post(user, role, path, key, body).andReturn().getResponse();
    var second = post(user, role, path, key, body).andReturn().getResponse();
    assertThat(second.getStatus()).isEqualTo(first.getStatus());
    assertThat(second.getContentAsString()).isEqualTo(first.getContentAsString());
    return first.getContentAsString();
  }

  private long countRequests(String name) {
    return jdbc.queryForObject("SELECT COUNT(*) FROM color_request WHERE name = ?", Long.class, name);
  }

  @Test
  void register_verify_approve_twice_doNotDuplicate() throws Exception {
    String name = uniqueName("Turquesa");
    String body = proposal(name, "BASIC", "#40E0D0", null);

    long id = ((Number) JsonPath.read(twice("ana", "CREATOR", "", body), "$.id")).longValue();
    assertThat(countRequests(name)).isEqualTo(1L);

    twice("ana", "CREATOR", "/" + id + "/verification", null);
    String validation = twice("eva", "EVALUATOR", "/" + id + "/validation", null); // CR-001
    assertThat((String) JsonPath.read(validation, "$.status")).isEqualTo("VALIDATED");
    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM request_history WHERE request_id = ? AND action = 'VALIDATED'", Long.class, id))
        .isEqualTo(1L);
    Long codesBefore = jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class);

    String approval = twice("luis", "APPROVER", "/" + id + "/approval", null);
    assertThat((String) JsonPath.read(approval, "$.request.status")).isEqualTo("APPROVED");
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE origin_request_id = ?", Long.class, id)).isEqualTo(1L);
    assertThat(jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class))
        .isEqualTo(codesBefore + 1);
  }

  @Test
  void delete_twice_returnsSameResponse() throws Exception {
    long id = registerId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));

    String json = twice("ana", "CREATOR", "/" + id + "/deletion", null);

    assertThat((String) JsonPath.read(json, "$.status")).isEqualTo("DELETED");
  }

  @Test
  void return_and_reject_twice_returnSameResponse() throws Exception {
    long returned = validatedId("ana", proposal(uniqueName("Ocre"), "BASIC", "#CC7722", null));
    long rejected = validatedId("ana", proposal(uniqueName("Ámbar"), "BASIC", "#FFBF00", null));

    twice("luis", "APPROVER", "/" + returned + "/return", "{\"comment\":\"Corregir\"}");
    twice("luis", "APPROVER", "/" + rejected + "/rejection", "{\"comment\":\"No\"}");

    assertThat(statusOf(returned)).isEqualTo("RETURNED");
    assertThat(statusOf(rejected)).isEqualTo("REJECTED");
    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM request_history WHERE request_id IN (?, ?) AND action IN ('RETURNED','REJECTED')",
                Long.class,
                returned,
                rejected))
        .isEqualTo(2L);
  }

  @Test
  void sameKeyWithAnotherBody_returns422() throws Exception {
    String key = UUID.randomUUID().toString();
    post("ana", "CREATOR", "", key, proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null))
        .andExpect(status().isCreated());

    post("ana", "CREATOR", "", key, proposal(uniqueName("Coral"), "BASIC", "#FF7F51", null))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
  }
}
