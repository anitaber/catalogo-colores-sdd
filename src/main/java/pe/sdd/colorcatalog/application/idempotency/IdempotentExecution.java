package pe.sdd.colorcatalog.application.idempotency;

import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Supplier;
import pe.sdd.colorcatalog.domain.port.IdempotencyPort;
import pe.sdd.colorcatalog.domain.port.IdempotencyRecord;

/**
 * Ejecuta una operación una sola vez por (usuario, operación, Idempotency-Key) y guarda su
 * respuesta en la misma transacción (research R-05). Sin Spring (research R-01).
 */
public class IdempotentExecution {

  private final IdempotencyPort idempotencyPort;

  public IdempotentExecution(IdempotencyPort idempotencyPort) {
    this.idempotencyPort = idempotencyPort;
  }

  /**
   * Devuelve la respuesta guardada si la clave ya se usó con el mismo cuerpo; si no, ejecuta la
   * operación y guarda su respuesta.
   *
   * @throws IdempotencyKeyReusedException si la clave ya se usó con otro cuerpo
   */
  @Transactional
  public IdempotentResponse execute(
      IdempotentRequest request, Supplier<IdempotentResponse> operation) {
    String bodyHash = sha256(request.body());
    Optional<IdempotencyRecord> saved =
        idempotencyPort.find(request.userId(), request.operation(), request.key());
    if (saved.isPresent()) {
      if (!saved.get().bodyHash().equals(bodyHash)) {
        throw new IdempotencyKeyReusedException();
      }
      return new IdempotentResponse(saved.get().responseStatus(), saved.get().responseBody());
    }
    IdempotentResponse response = operation.get();
    idempotencyPort.save(
        new IdempotencyRecord(
            request.userId(),
            request.operation(),
            request.key(),
            bodyHash,
            response.status(),
            response.body()));
    return response;
  }

  private static String sha256(String body) {
    try {
      byte[] digest =
          MessageDigest.getInstance("SHA-256")
              .digest((body == null ? "" : body).getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 no disponible", e);
    }
  }
}
