package pe.sdd.colorcatalog.domain.exception;

import pe.sdd.colorcatalog.domain.model.RequestStatus;

/** Acción sobre una solicitud en estado final (RN-10). */
public class FinalStateException extends DomainException {

  private static final long serialVersionUID = 1L;

  public FinalStateException(RequestStatus status) {
    super(
        "FINAL_STATE",
        "RN-10",
        "La solicitud está en estado " + status + " y ya no admite acciones.");
  }
}
