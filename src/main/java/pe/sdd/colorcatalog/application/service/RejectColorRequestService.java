package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.RejectColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Rechaza la solicitud con un comentario (FR-009); el catálogo no cambia. Sin Spring (R-01). */
public class RejectColorRequestService implements RejectColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final Clock clock;

  public RejectColorRequestService(ColorRequestRepositoryPort requests, Clock clock) {
    this.requests = requests;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest reject(Actor actor, long requestId, String comment) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    request.reject(actor, comment, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
