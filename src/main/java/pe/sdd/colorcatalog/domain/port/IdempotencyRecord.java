package pe.sdd.colorcatalog.domain.port;

/**
 * Resultado guardado de una operación con Idempotency-Key (research R-05): por usuario,
 * operación y clave, la huella SHA-256 del cuerpo y la respuesta.
 */
public record IdempotencyRecord(
    String userId,
    String operation,
    String key,
    String bodyHash,
    int responseStatus,
    String responseBody) {}
