package pe.sdd.colorcatalog.application.idempotency;

/** Petición con Idempotency-Key: usuario, operación (método + ruta), clave y cuerpo (R-05). */
public record IdempotentRequest(String userId, String operation, String key, String body) {}
