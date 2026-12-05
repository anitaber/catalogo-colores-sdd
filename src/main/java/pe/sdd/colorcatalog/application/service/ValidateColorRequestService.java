package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.ValidateColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/**
 * Valida la solicitud (CR-001, FR-019); la deja lista para el Aprobador. El catálogo no cambia.
 * Sin Spring (R-01).
 */
public class ValidateColorRequestService implements ValidateColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final Clock clock;

  public ValidateColorRequestService(ColorRequestRepositoryPort requests, Clock clock) {
    this.requests = requests;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest validate(Actor actor, long requestId) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    request.validate(actor, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
