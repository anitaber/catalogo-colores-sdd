package pe.sdd.colorcatalog.domain.model;

import java.util.List;

/** Detalle de un color con sus hijos Activos e Inactivos (FR-014, D20). */
public record ColorDetail(Color color, List<Color> children) {

  public ColorDetail {
    children = List.copyOf(children);
  }
}
