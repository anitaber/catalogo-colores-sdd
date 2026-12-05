package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Observar una solicitud verificada (FR-008, US2). */
public interface ReturnColorRequestUseCase {

  ColorRequest returnWithComment(Actor actor, long requestId, String comment);
}
