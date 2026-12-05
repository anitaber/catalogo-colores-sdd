package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.EditColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Edita la solicitud y vuelve a comprobar la denominación (D10). Sin Spring (R-01). */
public class EditColorRequestService implements EditColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final ColorRepositoryPort colors;
  private final Clock clock;

  public EditColorRequestService(
      ColorRequestRepositoryPort requests, ColorRepositoryPort colors, Clock clock) {
    this.requests = requests;
    this.colors = colors;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest edit(Actor actor, long requestId, ProposedColor proposal) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    boolean nameInUse = colors.existsActiveName(proposal.name().key());
    request.edit(actor, proposal, nameInUse, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
