package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Respuesta guardada por Idempotency-Key (tabla {@code idempotency_record}, research R-05). */
@Entity
@Table(name = "idempotency_record")
public class IdempotencyRecordEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false, length = 100)
  private String userId;

  @Column(name = "operation", nullable = false, length = 200)
  private String operation;

  @Column(name = "idem_key", nullable = false, length = 100)
  private String idemKey;

  @Column(name = "body_hash", nullable = false, columnDefinition = "char(64)")
  private String bodyHash;

  @Column(name = "response_status", nullable = false)
  private int responseStatus;

  @Column(name = "response_body", columnDefinition = "json")
  private String responseBody;

  protected IdempotencyRecordEntity() {}

  public IdempotencyRecordEntity(
      String userId,
      String operation,
      String idemKey,
      String bodyHash,
      int responseStatus,
      String responseBody) {
    this.userId = userId;
    this.operation = operation;
    this.idemKey = idemKey;
    this.bodyHash = bodyHash;
    this.responseStatus = responseStatus;
    this.responseBody = responseBody;
  }

  public String getUserId() {
    return userId;
  }

  public String getOperation() {
    return operation;
  }

  public String getIdemKey() {
    return idemKey;
  }

  public String getBodyHash() {
    return bodyHash;
  }

  public int getResponseStatus() {
    return responseStatus;
  }

  public String getResponseBody() {
    return responseBody;
  }
}
