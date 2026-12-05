package pe.sdd.colorcatalog.application.idempotency;

/** Respuesta de una operación idempotente: estado HTTP y cuerpo ya serializado (R-05). */
public record IdempotentResponse(int status, String body) {}
