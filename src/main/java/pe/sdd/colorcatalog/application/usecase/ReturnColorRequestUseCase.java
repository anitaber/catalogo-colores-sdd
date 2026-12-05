package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/**
 * Observar una solicitud verificada (Evaluador, RN-13) o validada (Aprobador, RN-07) (FR-008, US2;
 * CR-001).
 */
public interface ReturnColorRequestUseCase {

  ColorRequest returnWithComment(Actor actor, long requestId, String comment);
}
