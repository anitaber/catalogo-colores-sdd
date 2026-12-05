package pe.sdd.colorcatalog.domain.exception;

import java.util.List;

/** Una o más reglas de negocio incumplidas (RN-01 a RN-04, RN-08). */
public class BusinessRuleException extends DomainException {

  private static final long serialVersionUID = 1L;

  private final transient List<Violation> violations;

  public BusinessRuleException(List<Violation> violations) {
    super(
        violations.getFirst().code(),
        violations.getFirst().rule(),
        violations.size() == 1
            ? violations.getFirst().message()
            : "La solicitud incumple " + violations.size() + " reglas de negocio.");
    this.violations = List.copyOf(violations);
  }

  public BusinessRuleException(Violation violation) {
    this(List.of(violation));
  }

  public List<Violation> getViolations() {
    return violations;
  }
}
