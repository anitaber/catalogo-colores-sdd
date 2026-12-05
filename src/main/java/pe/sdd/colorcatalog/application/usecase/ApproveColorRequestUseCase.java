package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;

/** Aprobar una solicitud verificada (FR-007, US2). */
public interface ApproveColorRequestUseCase {

  ApprovalOutcome approve(Actor actor, long requestId);
}
