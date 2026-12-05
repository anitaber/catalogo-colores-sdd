package pe.sdd.colorcatalog.domain.model;

import java.util.List;

/**
 * Una página de resultados de una consulta (FR-013, FR-015). Si no hay resultados, lleva el
 * mensaje de D30.
 *
 * @param page número de página, desde 0
 */
public record ResultPage<T>(List<T> content, int page, int size, long totalElements) {

  public static final String NO_MATCHES = "No hay coincidencias con la búsqueda.";

  public ResultPage {
    content = List.copyOf(content);
  }

  public int totalPages() {
    return (int) ((totalElements + size - 1) / size);
  }

  /** «No hay coincidencias con la búsqueda.» cuando la página está vacía (D30); si no, nulo. */
  public String message() {
    return content.isEmpty() ? NO_MATCHES : null;
  }
}
