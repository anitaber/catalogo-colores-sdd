package pe.sdd.colorcatalog.domain.port;

import java.util.List;
import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;

/** Colores del catálogo. */
public interface ColorRepositoryPort {

  Optional<Color> findByCode(String code);

  /**
   * Consulta el catálogo: por fecha de aprobación descendente y los datos iniciales al final,
   * ordenados por código (D19).
   */
  ResultPage<Color> search(ColorFilter filter, int page, int size);

  /** Hijos de un color, Activos e Inactivos (D20). */
  List<Color> findChildren(String code);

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
