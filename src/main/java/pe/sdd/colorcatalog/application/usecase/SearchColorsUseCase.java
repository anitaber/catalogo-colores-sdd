package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;

/** Consultar el catálogo con filtros (FR-013, US3). */
public interface SearchColorsUseCase {

  ResultPage<Color> search(ColorFilter filter, int page, int size);
}
