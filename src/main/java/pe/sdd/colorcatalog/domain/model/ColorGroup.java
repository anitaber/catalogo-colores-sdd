package pe.sdd.colorcatalog.domain.model;

/** Grupos de color con su exigencia de valor (RN-01) y de color padre (RN-02). */
public enum ColorGroup {
  BASIC(true, ParentRequirement.NOT_ALLOWED),
  HEXADECIMAL(true, ParentRequirement.REQUIRED),
  RAL(true, ParentRequirement.OPTIONAL),
  PANTONE(true, ParentRequirement.OPTIONAL),
  VITA(true, ParentRequirement.OPTIONAL),
  CMYK(true, ParentRequirement.OPTIONAL),
  COLOR_INDEX(true, ParentRequirement.OPTIONAL),
  EXCEPTION(false, ParentRequirement.NOT_ALLOWED);

  private final boolean valueRequired;
  private final ParentRequirement parentRequirement;

  ColorGroup(boolean valueRequired, ParentRequirement parentRequirement) {
    this.valueRequired = valueRequired;
    this.parentRequirement = parentRequirement;
  }

  public boolean valueRequired() {
    return valueRequired;
  }

  public ParentRequirement parentRequirement() {
    return parentRequirement;
  }
}
