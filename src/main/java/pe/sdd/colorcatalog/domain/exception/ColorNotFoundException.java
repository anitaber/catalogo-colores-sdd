package pe.sdd.colorcatalog.domain.exception;

/** El color no existe en el catálogo. */
public class ColorNotFoundException extends DomainException {

  private static final long serialVersionUID = 1L;

  public ColorNotFoundException(String code) {
    super("COLOR_NOT_FOUND", null, "No existe el color " + code + " en el catálogo.");
  }
}
