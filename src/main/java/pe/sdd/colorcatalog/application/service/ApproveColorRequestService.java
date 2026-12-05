package pe.sdd.colorcatalog.application.service;

import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import pe.sdd.colorcatalog.application.usecase.ApproveColorRequestUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.port.ColorCodeGeneratorPort;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/**
 * Aprueba la solicitud: vuelve a comprobar la denominación (D2), pide el código y guarda el color
 * y la solicitud en la misma transacción (RN-09). Si otra aprobación simultánea tomó la
 * denominación, el puerto lanza {@code ActiveNameTakenException} y se deshace todo, código
 * incluido (R-06, R-07). Sin Spring (R-01).
 */
public class ApproveColorRequestService implements ApproveColorRequestUseCase {

  private final ColorRequestRepositoryPort requests;
  private final ColorRepositoryPort colors;
  private final ColorCodeGeneratorPort codes;
  private final Clock clock;

  public ApproveColorRequestService(
      ColorRequestRepositoryPort requests,
      ColorRepositoryPort colors,
      ColorCodeGeneratorPort codes,
      Clock clock) {
    this.requests = requests;
    this.colors = colors;
    this.codes = codes;
    this.clock = clock;
  }

  @Override
  @Transactional
  public ApprovalOutcome approve(Actor actor, long requestId) {
    ColorRequest request =
        requests.findById(requestId).orElseThrow(() -> new RequestNotFoundException(requestId));
    boolean nameInUse = colors.existsActiveName(request.proposal().name().key());
    Color color =
        request.approve(actor, codes::nextCode, nameInUse, LocalDate.now(clock), OffsetDateTime.now(clock));
    Color saved = colors.save(color);
    return new ApprovalOutcome(requests.save(request), saved);
  }
}
