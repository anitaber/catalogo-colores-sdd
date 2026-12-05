package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.ColorNotFoundException;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorDetail;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.RecordStatus;

/** Detalle de un color con sus hijos (FR-014, D20). T065. */
class GetColorDetailServiceTest {

  @Test
  void D20_detail_listsActiveAndInactiveChildren() {
    var colors = new InMemoryPorts.Colors();
    colors.save(new Color("COL-000001", "Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004", null, null, RecordStatus.ACTIVE, false, 1L));
    colors.save(new Color("COL-000002", "Verde viejo", ColorGroup.HEXADECIMAL, "#3CB372", "BAS-004", null, null, RecordStatus.INACTIVE, false, 2L));

    ColorDetail detail = new GetColorDetailService(colors).get("BAS-004");

    assertThat(detail.color().name()).isEqualTo("Verde");
    assertThat(detail.children()).extracting(Color::code).containsExactlyInAnyOrder("COL-000001", "COL-000002");
  }

  @Test
  void unknownCode_throwsColorNotFound() {
    assertThatThrownBy(() -> new GetColorDetailService(new InMemoryPorts.Colors()).get("BAS-999"))
        .isInstanceOf(ColorNotFoundException.class);
  }
}
