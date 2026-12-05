package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.ColorDetail;

/** Detalle de un color con sus hijos (FR-014, US3). */
public interface GetColorDetailUseCase {

  ColorDetail get(String code);
}
