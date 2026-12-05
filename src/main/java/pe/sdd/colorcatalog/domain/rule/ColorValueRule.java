package pe.sdd.colorcatalog.domain.rule;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.model.ColorGroup;

/**
 * Formato del valor según el grupo de color (RN-01). Una implementación por grupo: agregar un
 * grupo no cambia los demás (Principio VIII). El valor se pasa a mayúsculas antes de comprobarlo
 * (D22).
 */
public sealed interface ColorValueRule
    permits ColorValueRule.FormattedValue, ColorValueRule.Cmyk, ColorValueRule.ColorIndex,
        ColorValueRule.ExceptionList {

  /** Devuelve el incumplimiento, si lo hay. */
  Optional<Violation> check(String value);

  static ColorValueRule forGroup(ColorGroup group) {
    return switch (group) {
      case BASIC -> new FormattedValue(group, "^#[0-9A-F]{6}$", "# y 6 caracteres hexadecimales");
      case HEXADECIMAL -> new FormattedValue(group, "^#[0-9A-F]{6}$", "# y 6 caracteres hexadecimales");
      case RAL -> new FormattedValue(group, "^RAL \\d{4}$", "«RAL», un espacio y 4 dígitos");
      case PANTONE ->
          new FormattedValue(
              group,
              "^(PANTONE )?\\d{2,4}( [A-Z]{1,3})?$",
              "2 a 4 dígitos y, opcionalmente, un espacio y hasta 3 letras, con o sin «PANTONE»");
      case VITA -> new FormattedValue(group, "^[A-D][1-4](\\.5)?$", "letra A–D, dígito 1–4 y «.5» opcional");
      case CMYK -> new Cmyk();
      case COLOR_INDEX -> new ColorIndex();
      case EXCEPTION -> new ExceptionList();
    };
  }

  /** Conversión a mayúsculas previa a la validación (D22). */
  static String normalize(String value) {
    return value == null ? null : value.toUpperCase(Locale.ROOT);
  }

  private static Optional<Violation> invalid(ColorGroup group, String expected) {
    return Optional.of(
        new Violation(
            "INVALID_VALUE_FORMAT",
            "RN-01",
            "value",
            "El valor no corresponde al formato del grupo " + group + ": " + expected + "."));
  }

  private static boolean isEmpty(String value) {
    return value == null || value.isEmpty();
  }

  /** Grupos cuyo valor es obligatorio y sigue un patrón. */
  record FormattedValue(ColorGroup group, String regex, String expected) implements ColorValueRule {
    @Override
    public Optional<Violation> check(String value) {
      String normalized = normalize(value);
      if (isEmpty(normalized) || !Pattern.matches(regex, normalized)) {
        return invalid(group, expected);
      }
      return Optional.empty();
    }
  }

  /** CMYK: cuatro porcentajes de 0 a 100 separados por comas, sin espacios. */
  record Cmyk() implements ColorValueRule {
    private static final String EXPECTED = "cuatro porcentajes de 0 a 100 separados por comas, sin espacios";

    @Override
    public Optional<Violation> check(String value) {
      if (isEmpty(value) || !Pattern.matches("^\\d{1,3},\\d{1,3},\\d{1,3},\\d{1,3}$", value)) {
        return invalid(ColorGroup.CMYK, EXPECTED);
      }
      for (String part : value.split(",")) {
        if (Integer.parseInt(part) > 100) {
          return invalid(ColorGroup.CMYK, EXPECTED);
        }
      }
      return Optional.empty();
    }
  }

  /** Índice de color: texto no vacío de hasta 80 caracteres (D27). */
  record ColorIndex() implements ColorValueRule {
    static final int MAX_LENGTH = 80;

    @Override
    public Optional<Violation> check(String value) {
      if (value == null || value.isBlank() || value.length() > MAX_LENGTH) {
        return invalid(ColorGroup.COLOR_INDEX, "texto no vacío de hasta " + MAX_LENGTH + " caracteres");
      }
      return Optional.empty();
    }
  }

  /** Excepción: valor opcional de una lista cerrada. */
  record ExceptionList() implements ColorValueRule {
    private static final java.util.Set<String> VALUES =
        java.util.Set.of("TRANSPARENTE", "BICOLOR", "TRICOLOR", "MULTICOLOR");

    @Override
    public Optional<Violation> check(String value) {
      String normalized = normalize(value);
      if (isEmpty(normalized) || VALUES.contains(normalized)) {
        return Optional.empty();
      }
      return invalid(ColorGroup.EXCEPTION, "TRANSPARENTE, BICOLOR, TRICOLOR o MULTICOLOR");
    }
  }
}
