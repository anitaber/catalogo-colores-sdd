package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.DeleteColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Elimina lógicamente la solicitud (FR-004). Sin Spring (R-01). */
public class DeleteColorRequestService implements DeleteColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final Clock clock;

  public DeleteColorRequestService(ColorRequestRepositoryPort requests, Clock clock) {
    this.requests = requests;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest delete(Actor actor, long requestId) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    request.delete(actor, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
