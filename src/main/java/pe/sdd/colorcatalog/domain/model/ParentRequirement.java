package pe.sdd.colorcatalog.domain.model;

/** Exigencia de color padre de un grupo de color (RN-02). */
public enum ParentRequirement {
  /** No admite color padre. */
  NOT_ALLOWED,
  /** Exige un color padre. */
  REQUIRED,
  /** Lo admite de forma opcional, con advertencia si falta (FR-006). */
  OPTIONAL
}
