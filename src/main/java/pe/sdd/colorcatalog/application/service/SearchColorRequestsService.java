package pe.sdd.colorcatalog.application.service;

import pe.sdd.colorcatalog.application.usecase.SearchColorRequestsUseCase;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/**
 * Consulta solicitudes; todos ven las de todos en solo lectura (D6) y la página vacía lleva el
 * mensaje de D30. Sin Spring (R-01).
 */
public class SearchColorRequestsService implements SearchColorRequestsUseCase {

  private final ColorRequestRepositoryPort requests;

  public SearchColorRequestsService(ColorRequestRepositoryPort requests) {
    this.requests = requests;
  }

  @Override
  public ResultPage<ColorRequest> search(RequestFilter filter, int page, int size) {
    return requests.search(filter, page, size);
  }
}
