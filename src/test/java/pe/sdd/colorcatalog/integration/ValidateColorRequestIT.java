package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Validación del Evaluador contra MySQL (CR-001: US2-CA13 a CA20, FR-019, RN-07, RN-08, RN-13,
 * SC-007). T095.
 */
class ValidateColorRequestIT extends AbstractIntegrationTest {

  private long verified() throws Exception {
    return verifiedId("ana", proposal(uniqueName("Turquesa"), "BASIC", "#40E0D0", null));
  }

  private Map<String, Object> lastEntry(long id) {
    return jdbc.queryForMap(
        "SELECT action, user_id, role, from_status, to_status, comment FROM request_history"
            + " WHERE request_id = ? ORDER BY id DESC LIMIT 1",
        id);
  }

  @Test
  void US2_CA13_validate_leavesValidated_withHistoryEntry() throws Exception {
    long id = verified();

    validate("eva", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.status").value("VALIDATED"))
        .andExpect(jsonPath("$.approverId").doesNotExist());
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
    assertThat(lastEntry(id))
        .containsEntry("action", "VALIDATED")
        .containsEntry("user_id", "eva")
        .containsEntry("role", "EVALUATOR")
        .containsEntry("from_status", "VERIFIED")
        .containsEntry("to_status", "VALIDATED")
        .containsEntry("comment", null);
  }

  @Test
  void US2_CA14_evaluatorReturns_creatorCorrects_andItIsValidatedAgain() throws Exception {
    String name = uniqueName("Turquesa");
    long id = verifiedId("ana", proposal(name, "BASIC", "#40E0D0", null));

    decide("eva", "EVALUATOR", id, "return", "Revisar el valor del color")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("RETURNED"));
    assertThat(lastEntry(id))
        .containsEntry("role", "EVALUATOR")
        .containsEntry("from_status", "VERIFIED")
        .containsEntry("comment", "Revisar el valor del color");

    edit("ana", id, proposal(name, "BASIC", "#40E0D1", null)).andExpect(status().isOk());
    verify("ana", id).andExpect(status().isOk());
    validate("eva", id).andExpect(status().isOk());
    approve("luis", id).andExpect(status().isOk());
    assertThat(statusOf(id)).isEqualTo("APPROVED");
  }

  @Test
  void US2_CA15_evaluatorRejects_isFinal_andCatalogUnchanged() throws Exception {
    long id = verified();

    decide("eva", "EVALUATOR", id, "rejection", "No corresponde al catálogo")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("REJECTED"));
    validate("eva", id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("FINAL_STATE"));
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE origin_request_id = ?", Long.class, id)).isZero();
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void US2_CA16_evaluatorWithoutComment_returns422(String comment) throws Exception {
    long id = verified();

    decide("eva", "EVALUATOR", id, "return", comment)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("COMMENT_REQUIRED"))
        .andExpect(jsonPath("$.rule").value("RN-08"));
    assertThat(statusOf(id)).isEqualTo("VERIFIED");
  }

  @Test
  void US2_CA16_evaluatorComment_1000Accepted_1001Rejected() throws Exception {
    long tooLong = verified();
    decide("eva", "EVALUATOR", tooLong, "rejection", "x".repeat(1001))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("COMMENT_TOO_LONG"));
    assertThat(statusOf(tooLong)).isEqualTo("VERIFIED");

    long id = verified();
    decide("eva", "EVALUATOR", id, "return", "x".repeat(1000)).andExpect(status().isOk());
  }

  @Test
  void US2_CA17_validateDrafted_returns409() throws Exception {
    long id = registerId("ana", proposal(uniqueName("Ocre"), "BASIC", "#CC7722", null));

    validate("eva", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("TRANSITION_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-11"));
    assertThat(statusOf(id)).isEqualTo("DRAFTED");
  }

  @Test
  void US2_CA17_evaluatorOnValidated_returns403_RN07() throws Exception {
    long id = validatedId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));

    decide("eva", "EVALUATOR", id, "return", "x")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-07"));
    validate("eva", id).andExpect(status().isConflict());
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
  }

  @Test
  void US2_CA18_validateAsApproverOrCreator_returns403_RN13() throws Exception {
    long id = verified();

    action("luis", "APPROVER", id, "validation")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-13"));
    action("ana", "CREATOR", id, "validation")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.rule").value("RN-13"));
    decide("luis", "APPROVER", id, "return", "x")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.rule").value("RN-13"));
    assertThat(statusOf(id)).isEqualTo("VERIFIED");
  }

  @Test
  void US2_CA19_approveVerified_returns409_untilTheEvaluatorValidates() throws Exception {
    long id = verified();
    Long codesBefore = jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class);

    approve("luis", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("TRANSITION_NOT_ALLOWED"));
    assertThat(statusOf(id)).isEqualTo("VERIFIED");
    assertThat(jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class))
        .isEqualTo(codesBefore);

    validate("eva", id).andExpect(status().isOk());
    approve("luis", id).andExpect(status().isOk());
  }

  @Test
  void US2_CA20_D17_userWithThreeRoles_completesTheFlow() throws Exception {
    long id = verifiedId("rosa", proposal(uniqueName("Lavanda"), "BASIC", "#E6E6FA", null));

    validate("rosa", id).andExpect(status().isOk());
    approve("rosa", id).andExpect(status().isOk()).andExpect(jsonPath("$.request.approverId").value("rosa"));

    List<String> roles =
        jdbc.queryForList("SELECT role FROM request_history WHERE request_id = ? ORDER BY id", String.class, id);
    assertThat(roles).containsExactly("CREATOR", "CREATOR", "EVALUATOR", "APPROVER");
  }
}
