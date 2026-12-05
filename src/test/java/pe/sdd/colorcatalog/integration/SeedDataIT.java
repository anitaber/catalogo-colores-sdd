package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Datos iniciales del catálogo (spec FR-017, D8, D23, RN-12). T014. */
class SeedDataIT extends AbstractIntegrationTest {

  private static final Map<String, String[]> BASIC_COLORS =
      Map.ofEntries(
          Map.entry("BAS-001", new String[] {"Negro", "#000000"}),
          Map.entry("BAS-002", new String[] {"Blanco", "#FFFFFF"}),
          Map.entry("BAS-003", new String[] {"Rojo", "#FF0000"}),
          Map.entry("BAS-004", new String[] {"Verde", "#008000"}),
          Map.entry("BAS-005", new String[] {"Azul", "#0000FF"}),
          Map.entry("BAS-006", new String[] {"Amarillo", "#FFFF00"}),
          Map.entry("BAS-007", new String[] {"Naranja", "#FFA500"}),
          Map.entry("BAS-008", new String[] {"Morado", "#800080"}),
          Map.entry("BAS-009", new String[] {"Marrón", "#A52A2A"}),
          Map.entry("BAS-010", new String[] {"Gris", "#808080"}),
          Map.entry("BAS-011", new String[] {"Rosa", "#FFC0CB"}),
          Map.entry("BAS-012", new String[] {"Cian", "#00FFFF"}));

  private static final Map<String, String> EXCEPTIONS =
      Map.of(
          "EXC-001", "Transparente",
          "EXC-002", "Bicolor",
          "EXC-003", "Tricolor",
          "EXC-004", "Multicolor");

  @Test
  void FR017_eightColorGroups_exist() {
    List<String> groups =
        jdbc.queryForList("SELECT code FROM color_group ORDER BY code", String.class);

    assertThat(groups)
        .containsExactlyInAnyOrder(
            "BASIC", "HEXADECIMAL", "RAL", "PANTONE", "VITA", "CMYK", "COLOR_INDEX", "EXCEPTION");
  }

  @Test
  void FR017_twelveBasicColors_withTheirNamesAndValues() {
    List<Map<String, Object>> rows =
        jdbc.queryForList("SELECT code, name, value FROM color WHERE group_code = 'BASIC' AND code NOT LIKE 'COL-%'");

    assertThat(rows).hasSize(12);
    for (Map<String, Object> row : rows) {
      String[] expected = BASIC_COLORS.get((String) row.get("code"));
      assertThat(expected).as("código %s", row.get("code")).isNotNull();
      assertThat(row.get("name")).isEqualTo(expected[0]);
      assertThat(row.get("value")).isEqualTo(expected[1]);
    }
  }

  @Test
  void RN12_fourProtectedExceptions_withoutValue() {
    List<Map<String, Object>> rows =
        jdbc.queryForList(
            "SELECT code, name, value, protected_record FROM color WHERE group_code = 'EXCEPTION' AND code NOT LIKE 'COL-%'");

    assertThat(rows).hasSize(4);
    for (Map<String, Object> row : rows) {
      assertThat(row.get("name")).isEqualTo(EXCEPTIONS.get((String) row.get("code")));
      assertThat(row.get("value")).isNull();
      assertThat(row.get("protected_record")).isEqualTo(true);
    }
  }

  @Test
  void D8_D23_seedColors_areActive_withoutOriginRequestNorValidFrom() {
    Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE code NOT LIKE 'COL-%'", Integer.class);
    Integer conforming =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM color WHERE code NOT LIKE 'COL-%' AND status = 'ACTIVE' AND origin_request_id IS NULL"
                + " AND valid_from IS NULL AND valid_to IS NULL",
            Integer.class);
    Integer basicProtected =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM color WHERE group_code = 'BASIC' AND protected_record",
            Integer.class);

    assertThat(total).isEqualTo(16);
    assertThat(conforming).isEqualTo(16);
    assertThat(basicProtected).isZero();
  }

  @Test
  void D18_sequenceCounters_haveNoGaps() {
    Long requestNext =
        jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'REQUEST'", Long.class);
    Long requests = jdbc.queryForObject("SELECT COUNT(*) FROM color_request", Long.class);
    Long colorNext =
        jdbc.queryForObject("SELECT next_value FROM sequence_counter WHERE name = 'COLOR'", Long.class);
    Long approvedColors =
        jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE code LIKE 'COL-%'", Long.class);

    // Los contadores empiezan en 1 (V2) y avanzan uno por solicitud o color creado, sin huecos.
    assertThat(requestNext).isEqualTo(requests + 1);
    assertThat(colorNext).isEqualTo(approvedColors + 1);
  }
}
