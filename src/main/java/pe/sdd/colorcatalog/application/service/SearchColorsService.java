package pe.sdd.colorcatalog.application.service;

import pe.sdd.colorcatalog.application.usecase.SearchColorsUseCase;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;

/** Consulta el catálogo; la página vacía lleva el mensaje de D30. Sin Spring (R-01). */
public class SearchColorsService implements SearchColorsUseCase {

  private final ColorRepositoryPort colors;

  public SearchColorsService(ColorRepositoryPort colors) {
    this.colors = colors;
  }

  @Override
  public ResultPage<Color> search(ColorFilter filter, int page, int size) {
    return colors.search(filter, page, size);
  }
}
