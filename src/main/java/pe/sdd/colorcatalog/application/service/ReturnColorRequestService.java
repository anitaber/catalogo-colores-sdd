package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.ReturnColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Observa la solicitud con un comentario (FR-008); el catálogo no cambia. Sin Spring (R-01). */
public class ReturnColorRequestService implements ReturnColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final Clock clock;

  public ReturnColorRequestService(ColorRequestRepositoryPort requests, Clock clock) {
    this.requests = requests;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest returnWithComment(Actor actor, long requestId, String comment) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    request.returnWithComment(actor, comment, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
