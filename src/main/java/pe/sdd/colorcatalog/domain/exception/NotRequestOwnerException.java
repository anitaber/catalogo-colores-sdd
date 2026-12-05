package pe.sdd.colorcatalog.domain.exception;

/** Solo el creador de la solicitud puede actuar sobre ella (RN-06). */
public class NotRequestOwnerException extends DomainException {

  private static final long serialVersionUID = 1L;

  public NotRequestOwnerException() {
    super("NOT_REQUEST_OWNER", "RN-06", "Solo el creador de la solicitud puede realizar esta acción.");
  }
}
