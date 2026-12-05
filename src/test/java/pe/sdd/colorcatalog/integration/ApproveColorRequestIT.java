package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

/**
 * Aprobar una solicitud contra MySQL (US2, FR-007, RN-07, RN-09, D2, D3, D17). T054. CR-001
 * (T096): el Aprobador decide sobre solicitudes VALIDATED.
 */
class ApproveColorRequestIT extends AbstractIntegrationTest {

  private static final LocalDate TODAY = LocalDate.now(ZoneId.of("America/Lima"));

  private static int number(String code) {
    return Integer.parseInt(code.substring("COL-".length()));
  }

  @Test
  void US2_CA01_approve_createsActiveColorWithCode() throws Exception {
    String name = uniqueName("Turquesa");
    long id = validatedId("ana", proposal(name, "BASIC", "#40E0D0", null));

    String json =
        approve("luis", id)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.request.status").value("APPROVED"))
            .andExpect(jsonPath("$.request.approverId").value("luis"))
            .andExpect(jsonPath("$.request.decidedAt").isNotEmpty())
            .andExpect(jsonPath("$.color.code").value(org.hamcrest.Matchers.matchesPattern("COL-\\d{6}")))
            .andExpect(jsonPath("$.color.name").value(name))
            .andExpect(jsonPath("$.color.status").value("ACTIVE"))
            .andExpect(jsonPath("$.color.validFrom").value(TODAY.toString()))
            .andExpect(jsonPath("$.color.validTo").doesNotExist())
            .andExpect(jsonPath("$.color.originRequestId").value(id))
            .andReturn()
            .getResponse()
            .getContentAsString();
    String code = JsonPath.read(json, "$.color.code");
    assertThat(statusOf(id)).isEqualTo("APPROVED");
    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM color WHERE code = ? AND status = 'ACTIVE' AND valid_to IS NULL",
                Long.class,
                code))
        .isEqualTo(1L);
  }

  @Test
  void US2_CA10_twoApprovals_getConsecutiveCodes() throws Exception {
    long first = validatedId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));
    long second = validatedId("ana", proposal(uniqueName("Salmón"), "BASIC", "#FA8072", null));

    String a = JsonPath.read(approve("luis", first).andReturn().getResponse().getContentAsString(), "$.color.code");
    String b = JsonPath.read(approve("luis", second).andReturn().getResponse().getContentAsString(), "$.color.code");

    assertThat(number(b)).isEqualTo(number(a) + 1);
  }

  @Test
  void US2_CA08_approveDrafted_returns409() throws Exception {
    long id = registerId("ana", proposal(uniqueName("Ocre"), "BASIC", "#CC7722", null));

    approve("luis", id).andExpect(status().isConflict()).andExpect(jsonPath("$.rule").value("RN-11"));
    assertThat(statusOf(id)).isEqualTo("DRAFTED");
  }

  @Test
  void US2_CA09_approveAsCreator_returns403() throws Exception {
    long id = validatedId("ana", proposal(uniqueName("Ámbar"), "BASIC", "#FFBF00", null));

    action("ana", "CREATOR", id, "approval")
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("ROLE_NOT_ALLOWED"))
        .andExpect(jsonPath("$.rule").value("RN-07"));
    assertThat(statusOf(id)).isEqualTo("VALIDATED");
  }

  @Test
  void US2_CA12_D2_secondSameName_returns422_andStaysValidated() throws Exception {
    String name = uniqueName("Turquesa");
    long first = validatedId("ana", proposal(name, "BASIC", "#40E0D0", null));
    long second = validatedId("eva", proposal(name.toUpperCase(), "BASIC", "#40E0D1", null));
    approve("luis", first).andExpect(status().isOk());
    Long codesBefore = jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class);

    approve("luis", second)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("NAME_ALREADY_EXISTS"))
        .andExpect(jsonPath("$.rule").value("RN-04"));
    assertThat(statusOf(second)).isEqualTo("VALIDATED");
    assertThat(jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class))
        .isEqualTo(codesBefore);
  }

  @Test
  void D17_userWithBothRoles_approvesOwnRequest() throws Exception {
    long id = validatedId("rosa", proposal(uniqueName("Lavanda"), "BASIC", "#E6E6FA", null));

    approve("rosa", id).andExpect(status().isOk()).andExpect(jsonPath("$.request.approverId").value("rosa"));
  }

  @Test
  void D3_sameValueDifferentName_isApproved() throws Exception {
    approve("luis", validatedId("ana", proposal(uniqueName("Negro carbón"), "BASIC", "#000001", null)))
        .andExpect(status().isOk());

    approve("luis", validatedId("ana", proposal(uniqueName("Negro tinta"), "BASIC", "#000001", null)))
        .andExpect(status().isOk());
  }
}
