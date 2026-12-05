package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Eliminar (lógicamente) una solicitud DRAFTED o RETURNED (FR-004). */
public interface DeleteColorRequestUseCase {

  ColorRequest delete(Actor actor, long requestId);
}
