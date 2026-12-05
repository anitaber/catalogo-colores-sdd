package pe.sdd.colorcatalog.integration;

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
}
