package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rendimiento de la consulta del catálogo (SC-006). Los 1000 colores se cargan dentro de la
 * transacción de la prueba y se deshacen al terminar, para no alterar las demás pruebas.
 * T071.
 */
@Transactional
class CatalogPerformanceIT extends AbstractIntegrationTest {

  @Test
  void SC006_filteredQuery_with1000Colors_under2Seconds() throws Exception {
    jdbc.batchUpdate(
        "INSERT INTO color (code, name, name_key, group_code, value, status, protected_record)"
            + " VALUES (?, ?, ?, 'RAL', ?, 'ACTIVE', FALSE)",
        IntStream.rangeClosed(1, 1000)
            .mapToObj(i -> new Object[] {"PRF-%04d".formatted(i), "Prueba carga " + i, "prueba carga " + i, "RAL %04d".formatted(i)})
            .toList());
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color", Long.class)).isGreaterThanOrEqualTo(1000L);

    long start = System.nanoTime();
    query("ana", "CREATOR", "/api/v1/colors?group=RAL&text=carga 99&size=20")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(11));
    long millis = (System.nanoTime() - start) / 1_000_000;

    assertThat(millis).isLessThan(2000);
  }
}
