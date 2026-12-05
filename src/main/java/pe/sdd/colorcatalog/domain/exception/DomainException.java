package pe.sdd.colorcatalog.domain.exception;

/** Error de negocio con un código estable y la regla de origen (research R-11). */
public abstract class DomainException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String code;
  private final String rule;

  protected DomainException(String code, String rule, String message) {
    super(message);
    this.code = code;
    this.rule = rule;
  }

  public String getCode() {
    return code;
  }

  public String getRule() {
    return rule;
  }
}
