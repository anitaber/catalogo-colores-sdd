package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;

/** Verificar una solicitud DRAFTED (FR-005, FR-006). */
public interface VerifyColorRequestUseCase {

  VerificationOutcome verify(Actor actor, long requestId);
}
