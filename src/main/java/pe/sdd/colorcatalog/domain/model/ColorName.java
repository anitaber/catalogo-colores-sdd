package pe.sdd.colorcatalog.domain.model;

import java.text.Normalizer;
import java.util.Locale;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.Violation;

/**
 * Denominación del color: se guarda tal como la escribe el Creador (D21), de 1 a 150 caracteres
 * (FR-001, D15), y se compara por su clave normalizada: sin mayúsculas, tildes ni espacios
 * sobrantes (RN-04, D14).
 */
public record ColorName(String value) {

  public static final int MAX_LENGTH = 150;

  public ColorName {
    if (value == null || value.isBlank()) {
      throw required("La denominación es obligatoria.");
    }
    if (value.length() > MAX_LENGTH) {
      throw required("La denominación admite hasta " + MAX_LENGTH + " caracteres.");
    }
  }

  public static ColorName of(String value) {
    return new ColorName(value);
  }

  /** Clave para comparar denominaciones (D14). */
  public String key() {
    String collapsed = value.strip().replaceAll("\\s+", " ");
    String withoutAccents =
        Normalizer.normalize(collapsed, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    return withoutAccents.toLowerCase(Locale.ROOT);
  }

  private static BusinessRuleException required(String message) {
    return new BusinessRuleException(new Violation("REQUIRED_FIELD", "FR-001", "name", message));
  }
}
