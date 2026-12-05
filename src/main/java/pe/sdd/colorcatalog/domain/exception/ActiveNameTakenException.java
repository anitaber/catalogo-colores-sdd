package pe.sdd.colorcatalog.domain.exception;

/** La denominación ya la usa un color Activo del catálogo (RN-04, D14). */
public class ActiveNameTakenException extends BusinessRuleException {

  public static final Violation VIOLATION =
      new Violation(
          "NAME_ALREADY_EXISTS",
          "RN-04",
          "name",
          "La denominación ya existe en un color Activo del catálogo.");

  public ActiveNameTakenException() {
    super(VIOLATION);
  }
}
