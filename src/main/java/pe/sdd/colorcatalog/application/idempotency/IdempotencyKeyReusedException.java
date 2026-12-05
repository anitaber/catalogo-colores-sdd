package pe.sdd.colorcatalog.application.idempotency;

import pe.sdd.colorcatalog.domain.exception.DomainException;

/** La misma Idempotency-Key se usó con otra petición (research R-05). */
public class IdempotencyKeyReusedException extends DomainException {

  private static final long serialVersionUID = 1L;

  public IdempotencyKeyReusedException() {
    super(
        "IDEMPOTENCY_KEY_REUSED",
        null,
        "La clave de idempotencia ya se usó con otra petición. Use una clave nueva.");
  }
}
