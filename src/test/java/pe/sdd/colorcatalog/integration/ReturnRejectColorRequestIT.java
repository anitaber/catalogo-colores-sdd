package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Observar y rechazar contra MySQL (US2, FR-008, FR-009, RN-07, RN-08, RN-10). T055. CR-001
 * (T096): el Aprobador decide sobre solicitudes VALIDATED.
 */
class ReturnRejectColorRequestIT extends AbstractIntegrationTest {

  private long validated() throws Exception {
    return validatedId("ana", proposal(uniqueName("Turquesa"), "BASIC", "#40E0D0", null));
  }

  private String lastComment(long id) {
    return jdbc.queryForObject(
        "SELECT comment FROM request_history WHERE request_id = ? ORDER BY id DESC LIMIT 1", String.class, id);
  }

  @Test
  void US2_CA02_return_withComment_leavesReturned() throws Exception {
    long id = validated();

    decide("luis", "APPROVER", id, "return", "Corregir el valor del color")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("RETURNED"));
    assertThat(statusOf(id)).isEqualTo("RETURNED");
    assertThat(lastComment(id)).isEqualTo("Corregir el valor del color");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void US2_CA03_withoutComment_returns422(String comment) throws Exception {
    long id = validated();

    decide("luis", "APPROVER", id, "return", comment)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("COMMENT_REQUIRED"))
        .andExpect(jsonPath("$.rule").value("RN-08"));
    decide("luis", "APPROVER", id, "rejection", comment)
        .andExpect(jsonPath("$.code").value("COMMENT_REQUIRED"));
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
  }

  @Test
  void missingCommentField_returns400_asTheContractRequiresIt() throws Exception {
    decide("luis", "APPROVER", validated(), "rejection", null)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("REQUIRED_FIELD"))
        .andExpect(jsonPath("$.violations[0].field").value("comment"));
  }

  @Test
  void US2_CA04_comment1000_isAccepted() throws Exception {
    long id = validated();

    decide("luis", "APPROVER", id, "return", "x".repeat(1000)).andExpect(status().isOk());
    assertThat(lastComment(id)).hasSize(1000);
  }

  @Test
  void US2_CA04_RN08_comment1001_returns422() throws Exception {
    long id = validated();

    decide("luis", "APPROVER", id, "return", "x".repeat(1001))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("COMMENT_TOO_LONG"))
        .andExpect(jsonPath("$.rule").value("RN-08"));
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
  }

  @Test
  void US2_CA05_reject_isFinal_andCatalogUnchanged() throws Exception {
    long id = validated();

    decide("luis", "APPROVER", id, "rejection", "No corresponde al catálogo")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("REJECTED"));
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE origin_request_id = ?", Long.class, id)).isZero();

    approve("luis", id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("FINAL_STATE"));
    decide("luis", "APPROVER", id, "return", "otra vez").andExpect(status().isConflict());
    edit("ana", id, proposal("Otro", "BASIC", "#000000", null)).andExpect(status().isConflict());
    delete("ana", id).andExpect(status().isConflict());
    assertThat(statusOf(id)).isEqualTo("REJECTED");
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE origin_request_id = ?", Long.class, id)).isZero();
  }

  @Test
  void US2_CA09_decideAsCreator_returns403() throws Exception {
    long id = validated();

    decide("ana", "CREATOR", id, "return", "x").andExpect(status().isForbidden());
    decide("ana", "CREATOR", id, "rejection", "x")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.rule").value("RN-07"));
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
  }
}
