package pe.sdd.colorcatalog.application.usecase;

import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Consultar una solicitud (D6, US3). */
public interface GetColorRequestUseCase {

  ColorRequest get(long requestId);
}
