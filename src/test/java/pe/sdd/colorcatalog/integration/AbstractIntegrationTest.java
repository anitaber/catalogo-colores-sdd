package pe.sdd.colorcatalog.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Base de las pruebas de integración: aplicación completa con MockMvc y MySQL 8.4 real en
 * Testcontainers, compartido por todas las pruebas (H2 prohibido; research R-13). T013.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

  @ServiceConnection
  static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

  static {
    MYSQL.start();
  }

  @Autowired protected MockMvc mvc;

  @Autowired protected JdbcTemplate jdbc;

  protected static final String REQUESTS = "/api/v1/color-requests";

  /** Cuerpo JSON de una propuesta de color (contrato: ColorProposal). */
  protected static String proposal(String name, String group, String value, String parentCode) {
    StringBuilder json = new StringBuilder("{\"name\":\"").append(name).append('"');
    if (group != null) {
      json.append(",\"group\":\"").append(group).append('"');
    }
    if (value != null) {
      json.append(",\"value\":\"").append(value).append('"');
    }
    if (parentCode != null) {
      json.append(",\"parentCode\":\"").append(parentCode).append('"');
    }
    return json.append('}').toString();
  }

  protected ResultActions register(String user, String body) throws Exception {
    return mvc.perform(
        post(REQUESTS)
            .header("X-Usuario", user)
            .header("X-Rol", "CREATOR")
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content(body));
  }

  protected long registerId(String user, String body) throws Exception {
    String json = register(user, body).andReturn().getResponse().getContentAsString();
    return ((Number) JsonPath.read(json, "$.id")).longValue();
  }

  protected ResultActions edit(String user, long id, String body) throws Exception {
    return mvc.perform(
        put(REQUESTS + "/" + id)
            .header("X-Usuario", user)
            .header("X-Rol", "CREATOR")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body));
  }

  protected ResultActions action(String user, String role, long id, String action) throws Exception {
    return mvc.perform(
        post(REQUESTS + "/" + id + "/" + action)
            .header("X-Usuario", user)
            .header("X-Rol", role)
            .header("Idempotency-Key", UUID.randomUUID().toString()));
  }

  protected ResultActions verify(String user, long id) throws Exception {
    return action(user, "CREATOR", id, "verification");
  }

  protected ResultActions delete(String user, long id) throws Exception {
    return action(user, "CREATOR", id, "deletion");
  }

  // --- US2 ---

  /** Denominación única en toda la base: las pruebas comparten MySQL y aprueban colores. */
  protected static String uniqueName(String base) {
    String letters = UUID.randomUUID().toString().replaceAll("[^a-f]", "");
    return base + " " + (letters + "abcdef").substring(0, 6);
  }

  /** Registra y verifica una solicitud de {@code user}; devuelve su número. */
  protected long verifiedId(String user, String body) throws Exception {
    long id = registerId(user, body);
    verify(user, id);
    return id;
  }

  /** El Evaluador valida la solicitud (CR-001, FR-019). */
  protected ResultActions validate(String user, long id) throws Exception {
    return action(user, "EVALUATOR", id, "validation");
  }

  /**
   * Registra y verifica una solicitud de {@code user} y la valida {@code eva} como Evaluadora
   * (CR-001, R-20); devuelve su número, listo para el Aprobador.
   */
  protected long validatedId(String user, String body) throws Exception {
    long id = verifiedId(user, body);
    validate("eva", id);
    return id;
  }

  protected ResultActions approve(String user, long id) throws Exception {
    return action(user, "APPROVER", id, "approval");
  }

  protected ResultActions decide(String user, String role, long id, String action, String comment)
      throws Exception {
    return mvc.perform(
        post(REQUESTS + "/" + id + "/" + action)
            .header("X-Usuario", user)
            .header("X-Rol", role)
            .header("Idempotency-Key", UUID.randomUUID().toString())
            .contentType(MediaType.APPLICATION_JSON)
            .content(comment == null ? "{}" : "{\"comment\":\"" + comment + "\"}"));
  }

  protected String statusOf(long id) {
    return jdbc.queryForObject("SELECT status FROM color_request WHERE id = ?", String.class, id);
  }

  // --- US3 ---

  /** Aprueba un color nuevo y devuelve su código {@code COL-}. */
  protected String approvedCode(String name, String group, String value, String parentCode) throws Exception {
    String json =
        approve("luis", validatedId("ana", proposal(name, group, value, parentCode)))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(json, "$.color.code");
  }

  protected ResultActions query(String user, String role, String url) throws Exception {
    return mvc.perform(get(url).header("X-Usuario", user).header("X-Rol", role));
  }
}
