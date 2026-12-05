package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.RegisterColorRequestUseCase;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;
import pe.sdd.colorcatalog.domain.port.RequestNumberGeneratorPort;

/** Registra la solicitud con el siguiente número sin huecos (D18). Sin Spring (R-01). */
public class RegisterColorRequestService implements RegisterColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final ColorRepositoryPort colors;
  private final RequestNumberGeneratorPort numbers;
  private final Clock clock;

  public RegisterColorRequestService(
      ColorRequestRepositoryPort requests,
      ColorRepositoryPort colors,
      RequestNumberGeneratorPort numbers,
      Clock clock) {
    this.requests = requests;
    this.colors = colors;
    this.numbers = numbers;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ColorRequest register(Actor actor, ProposedColor proposal) {
    boolean nameInUse = colors.existsActiveName(proposal.name().key());
    ColorRequest request =
        ColorRequest.register(numbers.nextNumber(), actor, proposal, nameInUse, OffsetDateTime.now(clock));
    return requests.save(request);
  }
}
