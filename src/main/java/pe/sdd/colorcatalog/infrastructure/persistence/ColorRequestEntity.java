package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Solicitud de color (tabla {@code color_request}, data-model §5). El {@code id} es el número de
 * la solicitud y lo asigna {@link SequenceCounterAdapter}, sin huecos (D18).
 */
@Entity
@Table(name = "color_request")
public class ColorRequestEntity {

  @Id private Long id;

  @Column(name = "action_type", nullable = false, length = 20)
  private String actionType;

  @Column(name = "status", nullable = false, length = 20)
  private String status;

  @Column(name = "creator_id", nullable = false, length = 100)
  private String creatorId;

  @Column(name = "name", nullable = false, length = 150)
  private String name;

  @Column(name = "group_code", nullable = false, length = 20)
  private String groupCode;

  @Column(name = "value", length = 80)
  private String value;

  @Column(name = "parent_code", length = 20)
  private String parentCode;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  @Column(name = "verified_at")
  private LocalDateTime verifiedAt;

  @Column(name = "decided_at")
  private LocalDateTime decidedAt;

  @Column(name = "approver_id", length = 100)
  private String approverId;

  @Column(name = "color_code", length = 20)
  private String colorCode;

  protected ColorRequestEntity() {}

  public ColorRequestEntity(Long id) {
    this.id = id;
  }

  public Long getId() {
    return id;
  }

  public String getActionType() {
    return actionType;
  }

  public void setActionType(String actionType) {
    this.actionType = actionType;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(String creatorId) {
    this.creatorId = creatorId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getGroupCode() {
    return groupCode;
  }

  public void setGroupCode(String groupCode) {
    this.groupCode = groupCode;
  }

  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }

  public String getParentCode() {
    return parentCode;
  }

  public void setParentCode(String parentCode) {
    this.parentCode = parentCode;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getVerifiedAt() {
    return verifiedAt;
  }

  public void setVerifiedAt(LocalDateTime verifiedAt) {
    this.verifiedAt = verifiedAt;
  }

  public LocalDateTime getDecidedAt() {
    return decidedAt;
  }

  public void setDecidedAt(LocalDateTime decidedAt) {
    this.decidedAt = decidedAt;
  }

  public String getApproverId() {
    return approverId;
  }

  public void setApproverId(String approverId) {
    this.approverId = approverId;
  }

  public String getColorCode() {
    return colorCode;
  }

  public void setColorCode(String colorCode) {
    this.colorCode = colorCode;
  }
}
