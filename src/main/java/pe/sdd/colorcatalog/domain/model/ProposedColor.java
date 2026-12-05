package pe.sdd.colorcatalog.domain.model;

import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.rule.ColorValueRule;

/**
 * Color propuesto en la solicitud (RN-05): denominación, grupo obligatorio (D24), valor en
 * mayúsculas (D22) y código del color padre. Al crear no se informan fechas de vigencia (D5).
 */
public record ProposedColor(ColorName name, ColorGroup group, String value, String parentCode) {

  public ProposedColor {
    if (name == null) {
      throw new BusinessRuleException(
          new Violation("REQUIRED_FIELD", "FR-001", "name", "La denominación es obligatoria."));
    }
    if (group == null) {
      throw new BusinessRuleException(
          new Violation("REQUIRED_FIELD", "FR-001", "group", "El grupo de color es obligatorio."));
    }
    value = emptyToNull(ColorValueRule.normalize(value));
    parentCode = emptyToNull(parentCode == null ? null : parentCode.strip());
  }

  public static ProposedColor of(String name, ColorGroup group, String value, String parentCode) {
    return new ProposedColor(ColorName.of(name), group, value, parentCode);
  }

  private static String emptyToNull(String text) {
    return text == null || text.isEmpty() ? null : text;
  }
}
