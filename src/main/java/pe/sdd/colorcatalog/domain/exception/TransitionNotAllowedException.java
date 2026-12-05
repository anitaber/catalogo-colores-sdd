package pe.sdd.colorcatalog.domain.exception;

import pe.sdd.colorcatalog.domain.model.RequestStatus;

/** Transición fuera del ciclo de vida (RN-11). */
public class TransitionNotAllowedException extends DomainException {

  private static final long serialVersionUID = 1L;

  public TransitionNotAllowedException(RequestStatus from, RequestStatus to) {
    super(
        "TRANSITION_NOT_ALLOWED",
        "RN-11",
        "No se puede pasar la solicitud de " + from + " a " + to + ".");
  }
}
