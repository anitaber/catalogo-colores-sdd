package pe.sdd.colorcatalog.domain.exception;

/** El rol del usuario no permite la acción (RN-06, RN-07). */
public class RoleNotAllowedException extends DomainException {

  private static final long serialVersionUID = 1L;

  public RoleNotAllowedException(String rule, String message) {
    super("ROLE_NOT_ALLOWED", rule, message);
  }
}
