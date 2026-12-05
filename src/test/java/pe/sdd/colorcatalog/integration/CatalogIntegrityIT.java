package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.infrastructure.persistence.RequestHistoryJpaRepository;

/** Integridad del catálogo y del historial (SC-005, FR-012, research R-09). T059. */
class CatalogIntegrityIT extends AbstractIntegrationTest {

  @Test
  void SC005_everyApprovedColor_hasAnApprovedOriginRequest() throws Exception {
    approve("luis", validatedId("ana", proposal(uniqueName("Turquesa"), "BASIC", "#40E0D0", null)))
        .andExpect(status().isOk());

    Long withoutApprovedOrigin =
        jdbc.queryForObject(
            """
            SELECT COUNT(*) FROM color c
            LEFT JOIN color_request r ON r.id = c.origin_request_id
            WHERE c.code LIKE 'COL-%' AND (r.id IS NULL OR r.status <> 'APPROVED' OR r.color_code <> c.code)
            """,
            Long.class);
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE code LIKE 'COL-%'", Long.class)).isPositive();
    assertThat(withoutApprovedOrigin).isZero();
  }

  @Test
  void FR012_historyRepository_offersNoUpdateOrDelete() {
    assertThat(Arrays.stream(RequestHistoryJpaRepository.class.getMethods()).map(Method::getName))
        .containsOnly("save", "findByRequestIdOrderByIdAsc", "countByRequestId");
  }
}
