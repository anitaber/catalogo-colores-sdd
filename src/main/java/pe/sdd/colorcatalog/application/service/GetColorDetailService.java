package pe.sdd.colorcatalog.application.service;

import pe.sdd.colorcatalog.application.usecase.GetColorDetailUseCase;
import pe.sdd.colorcatalog.domain.exception.ColorNotFoundException;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorDetail;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;

/** Detalle de un color con sus hijos Activos e Inactivos (FR-014, D20). Sin Spring (R-01). */
public class GetColorDetailService implements GetColorDetailUseCase {

  private final ColorRepositoryPort colors;

  public GetColorDetailService(ColorRepositoryPort colors) {
    this.colors = colors;
  }

  @Override
  public ColorDetail get(String code) {
    Color color = colors.findByCode(code).orElseThrow(() -> new ColorNotFoundException(code));
    return new ColorDetail(color, colors.findChildren(code));
  }
}
