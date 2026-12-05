package pe.sdd.colorcatalog.domain.model;

import java.time.OffsetDateTime;

/**
 * Entrada inmutable del historial de la solicitud (FR-012, D13). {@code fromStatus} va vacío al
 * registrar (D25); {@code comment} solo al observar o rechazar.
 */
public record HistoryEntry(
    HistoryAction action,
    String userId,
    Role role,
    OffsetDateTime occurredAt,
    RequestStatus fromStatus,
    RequestStatus toStatus,
    String comment) {}
