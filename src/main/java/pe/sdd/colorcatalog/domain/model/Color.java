package pe.sdd.colorcatalog.domain.model;

import java.time.LocalDate;

/** Registro del catálogo de colores (data-model §2.3). */
public record Color(
    String code,
    String name,
    ColorGroup group,
    String value,
    String parentCode,
    LocalDate validFrom,
    LocalDate validTo,
    RecordStatus status,
    boolean protectedRecord,
    Long originRequestId) {

  /** Vigente: Activo y sin fecha de vigencia hasta, o con una igual o posterior a hoy (D9, D16). */
  public boolean isCurrent(LocalDate today) {
    return status == RecordStatus.ACTIVE && (validTo == null || !validTo.isBefore(today));
  }
}
