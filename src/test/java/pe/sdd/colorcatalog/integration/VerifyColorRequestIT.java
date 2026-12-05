package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Verificar una solicitud contra MySQL (US1, FR-005, FR-006, RN-01 a RN-04). T040. */
class VerifyColorRequestIT extends AbstractIntegrationTest {

  private String statusOf(long id) {
    return jdbc.queryForObject("SELECT status FROM color_request WHERE id = ?", String.class, id);
  }

  @Test
  void US1_CA02_hexadecimalWithBasicParent_isVerified() throws Exception {
    long id = registerId("ana", proposal("Verde mar medio", "HEXADECIMAL", "#3CB371", "BAS-004"));

    verify("ana", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.request.status").value("VERIFIED"))
        .andExpect(jsonPath("$.request.verifiedAt").isNotEmpty())
        .andExpect(jsonPath("$.warnings").isEmpty());
    assertThat(statusOf(id)).isEqualTo("VERIFIED");
  }

  @Test
  void US1_CA03_basicWithoutHash_returns422_andStaysDrafted() throws Exception {
    long id = registerId("ana", proposal("Rojo intenso", "BASIC", "FF0000", null));

    verify("ana", id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("INVALID_VALUE_FORMAT"))
        .andExpect(jsonPath("$.violations[0].rule").value("RN-01"))
        .andExpect(jsonPath("$.violations[0].field").value("value"));
    assertThat(statusOf(id)).isEqualTo("DRAFTED");
  }

  @Test
  void US1_CA04_cmyk100_isVerified_and101_isRejected() throws Exception {
    long ok = registerId("ana", proposal("Rojo proceso", "CMYK", "0,100,100,0", "BAS-003"));
    long bad = registerId("ana", proposal("Rojo imposible", "CMYK", "0,101,0,0", "BAS-003"));

    verify("ana", ok).andExpect(status().isOk());
    verify("ana", bad)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("INVALID_VALUE_FORMAT"));
  }

  @Test
  void US1_CA05_hexadecimalWithoutParent_returns422() throws Exception {
    long id = registerId("ana", proposal("Verde huérfano", "HEXADECIMAL", "#3CB372", null));

    verify("ana", id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("PARENT_REQUIRED"));
  }

  @Test
  void US1_CA06_ralWithoutParent_isVerified_withWarning() throws Exception {
    long id = registerId("ana", proposal("Rojo tráfico", "RAL", "RAL 3020", null));

    verify("ana", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.request.status").value("VERIFIED"))
        .andExpect(jsonPath("$.warnings[0].code").value("PARENT_RECOMMENDED"))
        .andExpect(jsonPath("$.warnings[0].message").isNotEmpty());
  }

  @Test
  void US1_CA07_parentNotBasic_orUnknown_returns422() throws Exception {
    long notBasic = registerId("ana", proposal("Hijo de excepción", "RAL", "RAL 3021", "EXC-001"));
    long unknown = registerId("ana", proposal("Hijo de nadie", "RAL", "RAL 3022", "BAS-999"));

    verify("ana", notBasic)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("INVALID_PARENT"));
    verify("ana", unknown)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("INVALID_PARENT"));
  }

  @Test
  void US1_CA08_basicWithParent_returns422() throws Exception {
    long id = registerId("ana", proposal("Rojo hijo", "BASIC", "#FF0002", "BAS-003"));

    verify("ana", id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("PARENT_NOT_ALLOWED"));
  }

  @Test
  void FR005_severalViolations_areReportedTogether() throws Exception {
    long id = registerId("ana", proposal("Todo mal", "BASIC", "FF0000", "BAS-003"));

    verify("ana", id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(
            jsonPath("$.violations[*].code")
                .value(containsInAnyOrder("INVALID_VALUE_FORMAT", "PARENT_NOT_ALLOWED")));
  }

  @Test
  void US1_CA13_D22_exceptionBicolor_isVerified_andStoredUppercase() throws Exception {
    long id = registerId("ana", proposal("Bicolor rojo y blanco", "EXCEPTION", "bicolor", null));

    verify("ana", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.request.proposal.value").value("BICOLOR"));
    assertThat(jdbc.queryForObject("SELECT value FROM color_request WHERE id = ?", String.class, id))
        .isEqualTo("BICOLOR");
  }

  @Test
  void US1_CA10_otherCreator_returns403() throws Exception {
    long id = registerId("ana", proposal("Siena", "BASIC", "#A0522D", null));

    verify("luis", id)
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_REQUEST_OWNER"));
  }
}
