package pe.sdd.colorcatalog.integration;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Eliminar una solicitud contra MySQL (FR-004, RN-06, RN-10). T041. */
class DeleteColorRequestIT extends AbstractIntegrationTest {

  @Test
  void US1_CA11_deleteDrafted_returnsDeleted_andThenAnyActionIsFinal() throws Exception {
    long id = registerId("ana", proposal("Beige", "BASIC", "#F5F5DC", null));

    delete("ana", id).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELETED"));

    verify("ana", id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("FINAL_STATE"));
    edit("ana", id, proposal("Beige claro", "BASIC", "#F5F5DD", null))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("FINAL_STATE"));
    delete("ana", id).andExpect(status().isConflict()).andExpect(jsonPath("$.rule").value("RN-10"));
  }

  @Test
  void US1_CA12_deleteVerified_returns409() throws Exception {
    long id = registerId("ana", proposal("Salmón", "BASIC", "#FA8072", null));
    verify("ana", id).andExpect(status().isOk());

    delete("ana", id).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("TRANSITION_NOT_ALLOWED"));
  }

  @Test
  void US1_CA10_otherCreator_returns403() throws Exception {
    long id = registerId("ana", proposal("Oliva", "BASIC", "#808000", null));

    delete("luis", id).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("NOT_REQUEST_OWNER"));
  }
}
