package pe.sdd.colorcatalog.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;

/** Denominación: obligatoria, hasta 150, comparada normalizada (FR-001, D14, D15, D21). T032. */
class ColorNameTest {

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void FR001_nameIsRequired(String raw) {
    assertThatThrownBy(() -> ColorName.of(raw))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "REQUIRED_FIELD");
  }

  @Test
  void D15_upTo150Characters() {
    assertThat(ColorName.of("A".repeat(150)).value()).hasSize(150);
    assertThatThrownBy(() -> ColorName.of("A".repeat(151)))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "REQUIRED_FIELD");
  }

  @Test
  void D14_key_ignoresCaseAccentsAndExtraSpaces() {
    assertThat(ColorName.of("  marron ").key()).isEqualTo(ColorName.of("Marrón").key());
    assertThat(ColorName.of("Verde   oliva").key()).isEqualTo(ColorName.of(" VERDE OLIVA").key());
    assertThat(ColorName.of("Rojo").key()).isNotEqualTo(ColorName.of("Rojo vivo").key());
  }

  @Test
  void D21_originalName_isKeptAsWritten() {
    assertThat(ColorName.of("  Turquesa  claro ").value()).isEqualTo("  Turquesa  claro ");
  }
}
