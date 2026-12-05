package pe.sdd.colorcatalog.domain.exception;

/** Un incumplimiento de una regla de negocio, con el campo afectado (FR-005). */
public record Violation(String code, String rule, String field, String message) {}
