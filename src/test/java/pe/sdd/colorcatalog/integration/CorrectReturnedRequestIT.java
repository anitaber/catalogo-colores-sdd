package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Corregir o eliminar una solicitud observada contra MySQL (US2, D12, D13). T056. */
class CorrectReturnedRequestIT extends AbstractIntegrationTest {

  @Test
  void US2_CA06_D12_D13_editReturned_leavesDrafted_withOneEditedEntry() throws Exception {
    String name = uniqueName("Turquesa");
    long id = validatedId("ana", proposal(name, "BASIC", "#40E0D0", null));
    decide("luis", "APPROVER", id, "return", "Corregir el valor del color").andExpect(status().isOk());

    edit("ana", id, proposal(name, "BASIC", "#40E0D1", null))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("DRAFTED"))
        .andExpect(jsonPath("$.proposal.value").value("#40E0D1"));

    List<Map<String, Object>> history =
        jdbc.queryForList(
            "SELECT action, from_status, to_status FROM request_history WHERE request_id = ? ORDER BY id", id);
    assertThat(history).hasSize(5); // CR-001: incluye la entrada VALIDATED
    assertThat(history.getLast())
        .containsEntry("action", "EDITED")
        .containsEntry("from_status", "RETURNED")
        .containsEntry("to_status", "DRAFTED");

    // Para volver al Aprobador debe verificarse y validarse otra vez (CR-001).
    approve("luis", id).andExpect(status().isConflict());
    verify("ana", id).andExpect(status().isOk());
    approve("luis", id).andExpect(status().isConflict());
    validate("eva", id).andExpect(status().isOk());
    approve("luis", id).andExpect(status().isOk());
  }

  @Test
  void US2_CA07_deleteReturned_leavesDeleted() throws Exception {
    long id = validatedId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));
    decide("luis", "APPROVER", id, "return", "No se necesita").andExpect(status().isOk());

    delete("ana", id).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELETED"));
    assertThat(statusOf(id)).isEqualTo("DELETED");
  }
}
