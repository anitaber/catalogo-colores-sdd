package pe.sdd.colorcatalog.domain.port;

import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.Color;

/** Colores del catálogo. */
public interface ColorRepositoryPort {

  Optional<Color> findByCode(String code);

  /** Si un color Activo usa la denominación con esta clave normalizada (RN-04, D14). */
  boolean existsActiveName(String nameKey);
}
