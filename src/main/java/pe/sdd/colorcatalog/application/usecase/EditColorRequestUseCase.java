package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;

/** Editar una solicitud DRAFTED o RETURNED (FR-003). */
public interface EditColorRequestUseCase {

  ColorRequest edit(Actor actor, long requestId, ProposedColor proposal);
}
