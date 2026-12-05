package pe.sdd.colorcatalog.domain.model;

/**
 * Filtros del catálogo (FR-013); los vacíos no filtran.
 *
 * @param text busca en el código o la denominación sin distinguir mayúsculas ni tildes (D28)
 */
public record ColorFilter(ColorGroup group, String parentCode, RecordStatus status, String text) {}
