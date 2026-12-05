package pe.sdd.colorcatalog.domain.rule;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.model.ColorGroup;

/** Formato del valor por grupo de color (RN-01, D22, D27). T030. */
class ColorValueRuleTest {

  private static Optional<Violation> check(ColorGroup group, String value) {
    return ColorValueRule.forGroup(group).check(value);
  }

  private static void assertValid(ColorGroup group, String value) {
    assertThat(check(group, value)).as("%s «%s»", group, value).isEmpty();
  }

  private static void assertInvalid(ColorGroup group, String value) {
    assertThat(check(group, value))
        .as("%s «%s»", group, value)
        .hasValueSatisfying(
            v -> {
              assertThat(v.code()).isEqualTo("INVALID_VALUE_FORMAT");
              assertThat(v.rule()).isEqualTo("RN-01");
              assertThat(v.field()).isEqualTo("value");
              assertThat(v.message()).isNotBlank();
            });
  }

  @ParameterizedTest
  @EnumSource(names = {"BASIC", "HEXADECIMAL"})
  void RN01_basicAndHexadecimal_hashAndSixHexDigits(ColorGroup group) {
    assertValid(group, "#FF0000");
    assertValid(group, "#3CB371");
    assertInvalid(group, "#FF000");
    assertInvalid(group, "#GG0000");
  }

  @Test
  void US1_CA03_basicWithoutHash_isRejected() {
    assertInvalid(ColorGroup.BASIC, "FF0000");
  }

  @Test
  void RN01_ral_ralSpaceAndFourDigits() {
    assertValid(ColorGroup.RAL, "RAL 3020");
    assertInvalid(ColorGroup.RAL, "RAL3020");
    assertInvalid(ColorGroup.RAL, "RAL 302");
    assertInvalid(ColorGroup.RAL, "3020");
  }

  @ParameterizedTest
  @ValueSource(strings = {"286", "PANTONE 286 C", "286 C", "PANTONE 7621", "12 TCX", "PANTONE 21"})
  void D27_pantone_valid(String value) {
    assertValid(ColorGroup.PANTONE, value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"2", "28600", "PANTONE", "286 ABCD", "PANTONE286 C", "286C"})
  void D27_pantone_invalid(String value) {
    assertInvalid(ColorGroup.PANTONE, value);
  }

  @Test
  void RN01_vita_letterDigitAndOptionalHalf() {
    assertValid(ColorGroup.VITA, "A3.5");
    assertValid(ColorGroup.VITA, "D4");
    assertInvalid(ColorGroup.VITA, "E1");
    assertInvalid(ColorGroup.VITA, "A5");
    assertInvalid(ColorGroup.VITA, "A3.4");
  }

  @Test
  void US1_CA04_cmyk100_isValid() {
    assertValid(ColorGroup.CMYK, "0,100,100,0");
  }

  @Test
  void US1_CA04_cmykAbove100_isRejected() {
    assertInvalid(ColorGroup.CMYK, "0,101,0,0");
  }

  @ParameterizedTest
  @ValueSource(strings = {"0, 100, 100, 0", "0,100,100", "0,100,100,0,0", "-1,0,0,0", "a,b,c,d"})
  void D22_cmyk_badFormat_isRejected(String value) {
    assertInvalid(ColorGroup.CMYK, value);
  }

  @Test
  void D27_colorIndex_notEmptyUpTo80() {
    assertValid(ColorGroup.COLOR_INDEX, "CI PIGMENT BLUE 15:3");
    assertValid(ColorGroup.COLOR_INDEX, "X".repeat(80));
    assertInvalid(ColorGroup.COLOR_INDEX, "X".repeat(81));
    assertInvalid(ColorGroup.COLOR_INDEX, "   ");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"TRANSPARENTE", "BICOLOR", "TRICOLOR", "MULTICOLOR"})
  void RN01_exception_emptyOrClosedList(String value) {
    assertValid(ColorGroup.EXCEPTION, value);
  }

  @Test
  void RN01_exception_outsideTheList_isRejected() {
    assertInvalid(ColorGroup.EXCEPTION, "ARCOIRIS");
  }

  @ParameterizedTest
  @CsvSource({"BASIC,#40e0d0", "RAL,ral 3020", "EXCEPTION,bicolor", "PANTONE,pantone 286 c"})
  void D22_lowercaseValues_areUppercasedBeforeValidating(ColorGroup group, String value) {
    assertValid(group, value);
    assertThat(ColorValueRule.normalize(value)).isEqualTo(value.toUpperCase());
  }

  @ParameterizedTest
  @EnumSource(names = {"BASIC", "HEXADECIMAL", "RAL", "PANTONE", "VITA", "CMYK", "COLOR_INDEX"})
  void edgeCase_emptyValue_inGroupsThatRequireIt_isRejected(ColorGroup group) {
    assertInvalid(group, null);
    assertInvalid(group, "");
  }
}
