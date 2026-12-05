package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Validar una solicitud VERIFIED (CR-001, FR-019). */
public interface ValidateColorRequestUseCase {

  ColorRequest validate(Actor actor, long requestId);
}
