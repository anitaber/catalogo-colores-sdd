package pe.sdd.colorcatalog.domain.model;

/** Acciones que deja cada entrada del historial de la solicitud (FR-012, D13). */
public enum HistoryAction {
  REGISTERED,
  EDITED,
  VERIFIED,
  /** El Evaluador validó la solicitud (CR-001). */
  VALIDATED,
  DELETED,
  APPROVED,
  RETURNED,
  REJECTED
}
