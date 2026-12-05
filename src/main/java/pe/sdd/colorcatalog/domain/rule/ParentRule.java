package pe.sdd.colorcatalog.domain.rule;

import java.time.LocalDate;
import java.util.Optional;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.Warning;

/**
 * Color padre: si el grupo lo admite o lo exige (RN-02), quién puede ser padre (RN-03: un BASICO
 * vigente, D9, D16) y la advertencia cuando falta un padre opcional (FR-006).
 */
public final class ParentRule {

  private ParentRule() {}

  /**
   * @param parent el color del catálogo con {@code parentCode}, vacío si no existe
   */
  public static Optional<Violation> violation(
      ColorGroup group, String parentCode, Optional<Color> parent, LocalDate today) {
    switch (group.parentRequirement()) {
      case NOT_ALLOWED -> {
        if (parentCode != null) {
          return Optional.of(
              new Violation(
                  "PARENT_NOT_ALLOWED",
                  "RN-02",
                  "parentCode",
                  "El grupo " + group + " no admite color padre."));
        }
        return Optional.empty();
      }
      case REQUIRED -> {
        if (parentCode == null) {
          return Optional.of(
              new Violation(
                  "PARENT_REQUIRED",
                  "RN-02",
                  "parentCode",
                  "El grupo " + group + " exige un color padre BASICO."));
        }
      }
      case OPTIONAL -> {
        if (parentCode == null) {
          return Optional.empty();
        }
      }
    }
    boolean valid =
        parent.filter(p -> p.group() == ColorGroup.BASIC && p.isCurrent(today)).isPresent();
    if (!valid) {
      return Optional.of(
          new Violation(
              "INVALID_PARENT",
              "RN-03",
              "parentCode",
              "Solo un color BASICO vigente puede ser color padre; «" + parentCode + "» no lo es."));
    }
    return Optional.empty();
  }

  public static Optional<Warning> warning(ColorGroup group, String parentCode) {
    if (group.parentRequirement() == pe.sdd.colorcatalog.domain.model.ParentRequirement.OPTIONAL
        && parentCode == null) {
      return Optional.of(
          new Warning("PARENT_RECOMMENDED", "Se recomienda asociar el color a un color BASICO."));
    }
    return Optional.empty();
  }
}
