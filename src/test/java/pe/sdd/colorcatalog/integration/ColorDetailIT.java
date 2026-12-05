package pe.sdd.colorcatalog.integration;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Detalle de un color con sus hijos contra MySQL (US3, FR-014, D20). T068. */
class ColorDetailIT extends AbstractIntegrationTest {

  @Test
  void US3_CA04_detail_withChildren() throws Exception {
    String child = approvedCode(uniqueName("Verde bosque"), "HEXADECIMAL", "#228B22", "BAS-004");

    query("ana", "CREATOR", "/api/v1/colors/BAS-004")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("BAS-004"))
        .andExpect(jsonPath("$.name").value("Verde"))
        .andExpect(jsonPath("$.status").value("ACTIVE"))
        .andExpect(jsonPath("$.children[*].code", hasItem(child)));
  }

  @Test
  void unknownCode_returns404() throws Exception {
    query("ana", "CREATOR", "/api/v1/colors/BAS-999")
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COLOR_NOT_FOUND"));
  }
}
