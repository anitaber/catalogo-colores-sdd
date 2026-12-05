package pe.sdd.colorcatalog.domain.model;

import java.util.EnumSet;
import java.util.Set;
import pe.sdd.colorcatalog.domain.exception.FinalStateException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;

/** Estados de la solicitud y su ciclo de vida (spec, RN-10 y RN-11; data-model §3; CR-001, R-16). */
public enum RequestStatus {
  /** ELABORADO. */
  DRAFTED,
  /** VERIFICADO. */
  VERIFIED,
  /** VALIDADO: el Evaluador la validó (CR-001, FR-019). */
  VALIDATED,
  /** OBSERVADO. */
  RETURNED,
  /** APROBADO. */
  APPROVED,
  /** RECHAZADO. */
  REJECTED,
  /** ELIMINADO. */
  DELETED;

  /** Estados a los que se puede pasar desde este. */
  public Set<RequestStatus> allowedTargets() {
    return switch (this) {
      case DRAFTED -> EnumSet.of(DRAFTED, VERIFIED, DELETED);
      case VERIFIED -> EnumSet.of(VALIDATED, RETURNED, REJECTED);
      case VALIDATED -> EnumSet.of(APPROVED, RETURNED, REJECTED);
      case RETURNED -> EnumSet.of(DRAFTED, DELETED);
      case APPROVED, REJECTED, DELETED -> EnumSet.noneOf(RequestStatus.class);
    };
  }

  /** APROBADO, RECHAZADO y ELIMINADO no admiten acciones (RN-10). */
  public boolean isFinal() {
    return this == APPROVED || this == REJECTED || this == DELETED;
  }

  public boolean canTransitionTo(RequestStatus target) {
    return allowedTargets().contains(target);
  }

  /**
   * Comprueba la transición.
   *
   * @throws FinalStateException si este estado es final (RN-10)
   * @throws TransitionNotAllowedException si la transición no está en el ciclo de vida (RN-11)
   */
  public void checkTransitionTo(RequestStatus target) {
    if (isFinal()) {
      throw new FinalStateException(this);
    }
    if (!canTransitionTo(target)) {
      throw new TransitionNotAllowedException(this, target);
    }
  }
}
