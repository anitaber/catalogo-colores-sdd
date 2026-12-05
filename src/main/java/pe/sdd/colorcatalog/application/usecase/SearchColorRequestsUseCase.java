package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;

/** Consultar solicitudes por estado y creador (FR-015, D6, US3). */
public interface SearchColorRequestsUseCase {

  ResultPage<ColorRequest> search(RequestFilter filter, int page, int size);
}
