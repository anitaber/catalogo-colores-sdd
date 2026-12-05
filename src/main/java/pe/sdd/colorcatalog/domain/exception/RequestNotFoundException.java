package pe.sdd.colorcatalog.domain.exception;

/** La solicitud no existe. */
public class RequestNotFoundException extends DomainException {

  private static final long serialVersionUID = 1L;

  public RequestNotFoundException(long id) {
    super("REQUEST_NOT_FOUND", null, "No existe la solicitud " + id + ".");
  }
}
