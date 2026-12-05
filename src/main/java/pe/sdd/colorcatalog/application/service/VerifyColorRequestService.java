package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import pe.sdd.colorcatalog.application.usecase.VerifyColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/**
 * Verifica la solicitud: carga el color padre por su código y vuelve a comprobar la denominación
 * (D24). Sin Spring (R-01).
 */
public class VerifyColorRequestService implements VerifyColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final ColorRepositoryPort colors;
  private final Clock clock;

  public VerifyColorRequestService(
      ColorRequestRepositoryPort requests, ColorRepositoryPort colors, Clock clock) {
    this.requests = requests;
    this.colors = colors;
    this.clock = clock;
  }

  @Override
  @Transactional
  public VerificationOutcome verify(Actor actor, long requestId) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    String parentCode = request.proposal().parentCode();
    Optional<Color> parent = parentCode == null ? Optional.empty() : colors.findByCode(parentCode);
    boolean nameInUse = colors.existsActiveName(request.proposal().name().key());
    List<Warning> warnings =
        request.verify(actor, parent, nameInUse, LocalDate.now(clock), OffsetDateTime.now(clock));
    return new VerificationOutcome(requests.save(request), warnings);
  }
}
