package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Rechazar una solicitud verificada (FR-009, US2). */
public interface RejectColorRequestUseCase {

  ColorRequest reject(Actor actor, long requestId, String comment);
}
