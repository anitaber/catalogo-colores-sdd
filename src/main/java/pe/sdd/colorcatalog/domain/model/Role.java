package pe.sdd.colorcatalog.domain.model;

/** Roles del usuario (glosario: Creador, Evaluador y Aprobador). */
public enum Role {
  /** Creador: registra, corrige, verifica y elimina sus solicitudes. */
  CREATOR,
  /** Evaluador: valida, observa o rechaza las solicitudes verificadas (CR-001, RN-13). */
  EVALUATOR,
  /** Aprobador: aprueba, observa o rechaza las solicitudes validadas (RN-07). */
  APPROVER
}
