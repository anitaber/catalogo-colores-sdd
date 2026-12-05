package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Editar una solicitud contra MySQL (FR-003, D10, D11, RN-06). T039. */
class EditColorRequestIT extends AbstractIntegrationTest {

  @Test
  void FR003_editDrafted_returns200_withEditedEntry() throws Exception {
    long id = registerId("ana", proposal("Celeste", "BASIC", "#87CEEB", null));

    edit("ana", id, proposal("Celeste claro", "BASIC", "#87CEFA", null))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("DRAFTED"))
        .andExpect(jsonPath("$.proposal.name").value("Celeste claro"))
        .andExpect(jsonPath("$.proposal.value").value("#87CEFA"));

    List<String> actions =
        jdbc.queryForList("SELECT action FROM request_history WHERE request_id = ? ORDER BY id", String.class, id);
    assertThat(actions).containsExactly("REGISTERED", "EDITED");
  }

  @Test
  void US1_CA09_editToActiveName_returns422() throws Exception {
    long id = registerId("ana", proposal("Carmesí", "BASIC", "#DC143C", null));

    edit("ana", id, proposal("Rojo", "BASIC", "#FF0000", null))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("NAME_ALREADY_EXISTS"));
  }

  @Test
  void US1_CA10_otherCreator_returns403() throws Exception {
    long id = registerId("ana", proposal("Ocre", "BASIC", "#CC7722", null));

    edit("luis", id, proposal("Ocre oscuro", "BASIC", "#CC7723", null))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("NOT_REQUEST_OWNER"));
  }

  @Test
  void US1_CA12_editVerified_returns409() throws Exception {
    long id = registerId("ana", proposal("Índigo", "BASIC", "#4B0082", null));
    verify("ana", id).andExpect(status().isOk());

    edit("ana", id, proposal("Índigo claro", "BASIC", "#4B0083", null))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("TRANSITION_NOT_ALLOWED"));
  }

  @Test
  void edit_unknownRequest_returns404() throws Exception {
    edit("ana", 999_999L, proposal("Nada", "BASIC", "#000001", null))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("REQUEST_NOT_FOUND"));
  }
}
