package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.model.ResultPage;

/** Consultar el catálogo (FR-013, D28, D30). T065. */
class SearchColorsServiceTest {

  private InMemoryPorts.Colors colors;
  private SearchColorsService service;

  @BeforeEach
  void setUp() {
    colors = new InMemoryPorts.Colors();
    colors.save(new Color("COL-000001", "Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004", null, null, RecordStatus.ACTIVE, false, 1L));
    colors.save(new Color("COL-000002", "Rojo óxido", ColorGroup.RAL, "RAL 3009", "BAS-003", null, null, RecordStatus.ACTIVE, false, 2L));
    service = new SearchColorsService(colors);
  }

  @Test
  void FR013_combinedFilters() {
    ResultPage<Color> page =
        service.search(new ColorFilter(ColorGroup.RAL, "BAS-003", RecordStatus.ACTIVE, "ROJO"), 0, 20);

    assertThat(page.content()).extracting(Color::code).containsExactly("COL-000002");
    assertThat(page.message()).isNull();
  }

  @Test
  void D28_text_ignoresCaseAndAccents() {
    ResultPage<Color> page = service.search(new ColorFilter(null, null, null, "OXIDO"), 0, 20);

    assertThat(page.content()).extracting(Color::code).containsExactly("COL-000002");
  }

  @Test
  void D30_noMatches_emptyPageWithMessage() {
    ResultPage<Color> page = service.search(new ColorFilter(null, null, null, "zzz"), 0, 20);

    assertThat(page.content()).isEmpty();
    assertThat(page.totalPages()).isZero();
    assertThat(page.message()).isEqualTo("No hay coincidencias con la búsqueda.");
  }
}
