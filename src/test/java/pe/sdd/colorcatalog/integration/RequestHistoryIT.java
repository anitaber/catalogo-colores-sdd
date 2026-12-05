package pe.sdd.colorcatalog.integration;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Historial de una solicitud contra MySQL (US3, FR-012, FR-016, D13, D25). T070. */
class RequestHistoryIT extends AbstractIntegrationTest {

  @Test
  void US3_CA07_sixEntries_inOrder_oneByAction() throws Exception {
    String name = uniqueName("Turquesa");
    long id = verifiedId("ana", proposal(name, "BASIC", "#40E0D0", null));
    decide("luis", "APPROVER", id, "return", "Corregir el valor del color").andExpect(status().isOk());
    edit("ana", id, proposal(name, "BASIC", "#40E0D1", null)).andExpect(status().isOk());
    verify("ana", id).andExpect(status().isOk());
    approve("luis", id).andExpect(status().isOk());

    query("eva", "CREATOR", REQUESTS + "/" + id + "/history")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(6))
        .andExpect(jsonPath("$[*].action").value(org.hamcrest.Matchers.contains(
            "REGISTERED", "VERIFIED", "RETURNED", "EDITED", "VERIFIED", "APPROVED")))
        .andExpect(jsonPath("$[0].fromStatus").doesNotExist())
        .andExpect(jsonPath("$[0].toStatus").value("DRAFTED"))
        .andExpect(jsonPath("$[0].userId").value("ana"))
        .andExpect(jsonPath("$[0].role").value("CREATOR"))
        .andExpect(jsonPath("$[0].occurredAt").isNotEmpty())
        .andExpect(jsonPath("$[2].userId").value("luis"))
        .andExpect(jsonPath("$[2].role").value("APPROVER"))
        .andExpect(jsonPath("$[2].comment").value("Corregir el valor del color"))
        .andExpect(jsonPath("$[3].fromStatus").value("RETURNED"))
        .andExpect(jsonPath("$[3].toStatus").value("DRAFTED"))
        .andExpect(jsonPath("$[5].toStatus").value("APPROVED"))
        .andExpect(jsonPath("$[5].comment").doesNotExist());
  }

  @Test
  void unknownRequest_returns404() throws Exception {
    query("ana", "CREATOR", REQUESTS + "/999999/history").andExpect(status().isNotFound());
  }
}
