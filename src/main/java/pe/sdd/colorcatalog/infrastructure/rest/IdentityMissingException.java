package pe.sdd.colorcatalog.infrastructure.rest;

/** Faltan las cabeceras X-Usuario o X-Rol, o el rol no es válido (research R-04): 401. */
public class IdentityMissingException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public IdentityMissingException(String message) {
    super(message);
  }
}
