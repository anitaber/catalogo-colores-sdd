package pe.sdd.colorcatalog.integration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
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
}
