package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entrada del historial (tabla {@code request_history}). Solo se inserta: todas las columnas son
 * {@code updatable = false} (research R-09).
 */
@Entity
@Table(name = "request_history")
public class RequestHistoryEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "request_id", nullable = false, updatable = false)
  private Long requestId;

  @Column(name = "action", nullable = false, updatable = false, length = 20)
  private String action;

  @Column(name = "user_id", nullable = false, updatable = false, length = 100)
  private String userId;

  @Column(name = "role", nullable = false, updatable = false, length = 20)
  private String role;

  @Column(name = "occurred_at", nullable = false, updatable = false)
  private LocalDateTime occurredAt;

  @Column(name = "from_status", updatable = false, length = 20)
  private String fromStatus;

  @Column(name = "to_status", nullable = false, updatable = false, length = 20)
  private String toStatus;

  @Column(name = "comment", updatable = false, length = 1000)
  private String comment;

  protected RequestHistoryEntity() {}

  public RequestHistoryEntity(
      Long requestId,
      String action,
      String userId,
      String role,
      LocalDateTime occurredAt,
      String fromStatus,
      String toStatus,
      String comment) {
    this.requestId = requestId;
    this.action = action;
    this.userId = userId;
    this.role = role;
    this.occurredAt = occurredAt;
    this.fromStatus = fromStatus;
    this.toStatus = toStatus;
    this.comment = comment;
  }

  public Long getId() {
    return id;
  }

  public Long getRequestId() {
    return requestId;
  }

  public String getAction() {
    return action;
  }

  public String getUserId() {
    return userId;
  }

  public String getRole() {
    return role;
  }

  public LocalDateTime getOccurredAt() {
    return occurredAt;
  }

  public String getFromStatus() {
    return fromStatus;
  }

  public String getToStatus() {
    return toStatus;
  }

  public String getComment() {
    return comment;
  }
}
