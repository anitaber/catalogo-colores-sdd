package pe.sdd.colorcatalog.domain.port;

import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.Color;

/** Colores del catálogo. */
public interface ColorRepositoryPort {

  Optional<Color> findByCode(String code);

  /** Si un color Activo usa la denominación con esta clave normalizada (RN-04, D14). */
  boolean existsActiveName(String nameKey);

  /**
   * Guarda un color nuevo del catálogo.
   *
   * @throws pe.sdd.colorcatalog.domain.exception.ActiveNameTakenException si otro color Activo
   *     tomó la denominación al mismo tiempo (índice único, research R-07)
   */
  Color save(Color color);
}
