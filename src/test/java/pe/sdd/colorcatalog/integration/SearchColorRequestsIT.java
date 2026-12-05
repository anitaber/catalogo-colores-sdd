package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Consultar solicitudes contra MySQL (US3, FR-015, RN-06, D6, D19, D30). T069. */
class SearchColorRequestsIT extends AbstractIntegrationTest {

  private long returned(String creator) throws Exception {
    long id = validatedId(creator, proposal(uniqueName("Ocre"), "BASIC", "#CC7722", null));
    decide("luis", "APPROVER", id, "return", "Corregir").andExpect(status().isOk());
    return id;
  }

  @Test
  void US3_CA05_creatorSeesEveryReturned_butActsOnlyOnOwn() throws Exception {
    long ana = returned("ana");
    long eva = returned("eva");

    query("eva", "CREATOR", REQUESTS + "?status=RETURNED&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].status", everyItem(is("RETURNED"))))
        .andExpect(jsonPath("$.content[*].id", hasItems((int) ana, (int) eva)));

    edit("eva", ana, proposal(uniqueName("Ocre"), "BASIC", "#CC7723", null))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.rule").value("RN-06"));
    delete("eva", ana).andExpect(status().isForbidden());
  }

  /** CR-001 (US3-CA06 modificado): el Evaluador ve las VERIFIED y el Aprobador las VALIDATED. */
  @Test
  void US3_CA06_evaluatorSeesVerified_approverSeesValidated() throws Exception {
    long verified = verifiedId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));
    long validated = validatedId("ana", proposal(uniqueName("Salmón"), "BASIC", "#FA8072", null));

    query("eva", "EVALUATOR", REQUESTS + "?status=VERIFIED&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].status", everyItem(is("VERIFIED"))))
        .andExpect(jsonPath("$.content[*].id", hasItems((int) verified)));
    query("luis", "APPROVER", REQUESTS + "?status=VALIDATED&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].status", everyItem(is("VALIDATED"))))
        .andExpect(jsonPath("$.content[*].id", hasItems((int) validated)));
  }

  @Test
  void D19_newestFirst() throws Exception {
    registerId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));
    registerId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F51", null));

    String json = query("ana", "CREATOR", REQUESTS + "?creator=ana&size=100").andReturn().getResponse().getContentAsString();
    List<String> createdAt = JsonPath.read(json, "$.content[*].createdAt");
    assertThat(createdAt.stream().map(OffsetDateTime::parse).toList())
        .hasSizeGreaterThan(1)
        .isSortedAccordingTo(Comparator.reverseOrder());
  }

  @Test
  void D30_noMatches_hasMessage() throws Exception {
    query("ana", "CREATOR", REQUESTS + "?creator=nadie")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty())
        .andExpect(jsonPath("$.message").value("No hay coincidencias con la búsqueda."));
  }

  @Test
  void getUnknownRequest_returns404() throws Exception {
    query("ana", "CREATOR", REQUESTS + "/999999")
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"));
  }
}
