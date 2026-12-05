package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;

/** Aprobar una solicitud validada (FR-007, RN-07, US2; CR-001). */
public interface ApproveColorRequestUseCase {

  ApprovalOutcome approve(Actor actor, long requestId);
}
