package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;

/** Registrar una solicitud de creación de color (FR-001, FR-002). */
public interface RegisterColorRequestUseCase {

  ColorRequest register(Actor actor, ProposedColor proposal);
}
