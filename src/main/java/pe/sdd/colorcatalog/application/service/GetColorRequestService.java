package pe.sdd.colorcatalog.application.service;

import pe.sdd.colorcatalog.application.usecase.GetColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Consulta una solicitud (D6). Sin Spring (R-01). */
public class GetColorRequestService implements GetColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;

  public GetColorRequestService(ColorRequestRepositoryPort requests) {
    this.requests = requests;
  }

  @Override
  public ColorRequest get(long requestId) {
    return requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
  }
}
