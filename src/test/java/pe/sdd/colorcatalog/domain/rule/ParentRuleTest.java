package pe.sdd.colorcatalog.domain.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.RecordStatus;

/** Color padre por grupo (RN-02, RN-03, FR-006, D9, D16). T031. */
class ParentRuleTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);

  private static Color basic(String code, LocalDate validTo, RecordStatus status) {
    return new Color(code, "Verde", ColorGroup.BASIC, "#008000", null, null, validTo, status, false, null);
  }

  private static final Color GREEN = basic("BAS-004", null, RecordStatus.ACTIVE);

  @ParameterizedTest
  @EnumSource(names = {"BASIC", "EXCEPTION"})
  void US1_CA08_groupWithoutParent_rejectsAParent(ColorGroup group) {
    assertThat(ParentRule.violation(group, "BAS-004", Optional.of(GREEN), TODAY))
        .hasValueSatisfying(v -> assertThat(v.code()).isEqualTo("PARENT_NOT_ALLOWED"));
    assertThat(ParentRule.violation(group, null, Optional.empty(), TODAY)).isEmpty();
  }

  @Test
  void US1_CA05_hexadecimal_requiresAParent() {
    assertThat(ParentRule.violation(ColorGroup.HEXADECIMAL, null, Optional.empty(), TODAY))
        .hasValueSatisfying(
            v -> {
              assertThat(v.code()).isEqualTo("PARENT_REQUIRED");
              assertThat(v.rule()).isEqualTo("RN-02");
            });
    assertThat(ParentRule.violation(ColorGroup.HEXADECIMAL, "BAS-004", Optional.of(GREEN), TODAY))
        .isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"RAL", "PANTONE", "VITA", "CMYK", "COLOR_INDEX"})
  void US1_CA06_optionalParentMissing_givesWarning(ColorGroup group) {
    assertThat(ParentRule.violation(group, null, Optional.empty(), TODAY)).isEmpty();
    assertThat(ParentRule.warning(group, null))
        .hasValueSatisfying(w -> assertThat(w.code()).isEqualTo("PARENT_RECOMMENDED"));
    assertThat(ParentRule.warning(group, "BAS-004")).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"BASIC", "HEXADECIMAL", "EXCEPTION"})
  void FR006_noWarning_forGroupsWithoutOptionalParent(ColorGroup group) {
    assertThat(ParentRule.warning(group, null)).isEmpty();
  }

  @Test
  void US1_CA07_parentNotBasic_isRejected() {
    Color ral = new Color("COL-000001", "Rojo tráfico", ColorGroup.RAL, "RAL 3020", null, TODAY, null, RecordStatus.ACTIVE, false, 1L);

    assertThat(ParentRule.violation(ColorGroup.HEXADECIMAL, "COL-000001", Optional.of(ral), TODAY))
        .hasValueSatisfying(
            v -> {
              assertThat(v.code()).isEqualTo("INVALID_PARENT");
              assertThat(v.rule()).isEqualTo("RN-03");
            });
  }

  @Test
  void US1_CA07_parentNotCurrent_isRejected() {
    Color inactive = basic("BAS-004", null, RecordStatus.INACTIVE);
    Color expiredYesterday = basic("BAS-004", TODAY.minusDays(1), RecordStatus.ACTIVE);

    assertThat(ParentRule.violation(ColorGroup.RAL, "BAS-004", Optional.of(inactive), TODAY))
        .hasValueSatisfying(v -> assertThat(v.code()).isEqualTo("INVALID_PARENT"));
    assertThat(ParentRule.violation(ColorGroup.RAL, "BAS-004", Optional.of(expiredYesterday), TODAY))
        .hasValueSatisfying(v -> assertThat(v.code()).isEqualTo("INVALID_PARENT"));
  }

  @Test
  void D16_parentValidToToday_isStillCurrent() {
    Color untilToday = basic("BAS-004", TODAY, RecordStatus.ACTIVE);

    assertThat(untilToday.isCurrent(TODAY)).isTrue();
    assertThat(ParentRule.violation(ColorGroup.RAL, "BAS-004", Optional.of(untilToday), TODAY))
        .isEmpty();
  }

  @Test
  void edgeCase_parentThatDoesNotExist_isRejected() {
    assertThat(ParentRule.violation(ColorGroup.HEXADECIMAL, "BAS-999", Optional.empty(), TODAY))
        .hasValueSatisfying(v -> assertThat(v.code()).isEqualTo("INVALID_PARENT"));
  }
}
