package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Consultar el catálogo contra MySQL (US3, FR-013, D19, D28, D30). T067. */
class SearchColorsIT extends AbstractIntegrationTest {

  private static final String COLORS = "/api/v1/colors";

  @Test
  void US3_CA01_filterByGroup_onlyThatGroup() throws Exception {
    String code = approvedCode(uniqueName("Rojo señal"), "RAL", "RAL 3020", null);

    query("ana", "CREATOR", COLORS + "?group=RAL&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].group", everyItem(is("RAL"))))
        .andExpect(jsonPath("$.content[*].code", hasItem(code)));
  }

  @Test
  void US3_CA02_filterByParent_showsItsChildren() throws Exception {
    String code = approvedCode(uniqueName("Verde mar"), "HEXADECIMAL", "#3CB371", "BAS-004");

    query("ana", "CREATOR", COLORS + "?parentCode=BAS-004&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].parentCode", everyItem(is("BAS-004"))))
        .andExpect(jsonPath("$.content[*].code", hasItem(code)));
  }

  @Test
  void FR013_filterByStatus() throws Exception {
    query("ana", "CREATOR", COLORS + "?status=ACTIVE&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].status", everyItem(is("ACTIVE"))));
  }

  @Test
  void US3_CA03_D28_text_ignoresCaseAndAccents() throws Exception {
    query("ana", "CREATOR", COLORS + "?text=ROJO&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].code", hasItem("BAS-003")));
    query("ana", "CREATOR", COLORS + "?text=marron")
        .andExpect(jsonPath("$.content[*].code", hasItem("BAS-009")))
        .andExpect(jsonPath("$.content[*].name", hasItem("Marrón")));
    query("ana", "CREATOR", COLORS + "?text=bas-00")
        .andExpect(jsonPath("$.content[*].code", hasItem("BAS-001")));
  }

  @Test
  void D30_noMatches_emptyContentWithMessage() throws Exception {
    query("ana", "CREATOR", COLORS + "?text=zzzz")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty())
        .andExpect(jsonPath("$.totalElements").value(0))
        .andExpect(jsonPath("$.message").value("No hay coincidencias con la búsqueda."));
  }

  @Test
  void D19_approvedFirstByDate_thenSeedByCode() throws Exception {
    approvedCode(uniqueName("Coral"), "BASIC", "#FF7F50", null);

    String json = query("ana", "CREATOR", COLORS + "?size=100").andReturn().getResponse().getContentAsString();
    List<Map<String, Object>> content = JsonPath.read(json, "$.content");
    assertThat((Integer) JsonPath.read(json, "$.totalElements")).isLessThanOrEqualTo(100);

    List<Map<String, Object>> approved = content.stream().filter(c -> c.get("validFrom") != null).toList();
    List<Map<String, Object>> seed = content.stream().filter(c -> c.get("validFrom") == null).toList();
    assertThat(content.subList(0, approved.size())).isEqualTo(approved);
    assertThat(approved)
        .extracting(c -> (String) c.get("validFrom"))
        .isSortedAccordingTo(Comparator.reverseOrder());
    assertThat(seed).extracting(c -> (String) c.get("code")).isSorted().contains("BAS-001", "EXC-004");
  }

  @Test
  void FR013_paging() throws Exception {
    query("ana", "CREATOR", COLORS + "?group=BASIC&page=1&size=5")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page").value(1))
        .andExpect(jsonPath("$.size").value(5))
        .andExpect(jsonPath("$.content.length()").value(5));
  }
}
