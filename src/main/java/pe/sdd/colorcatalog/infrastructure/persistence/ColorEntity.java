package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Registro del catálogo (tabla {@code color}, data-model §5). La columna generada
 * {@code active_name} la calcula MySQL y no se mapea (research R-07).
 */
@Entity
@Table(name = "color")
public class ColorEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "code", nullable = false, length = 20)
  private String code;

  @Column(name = "name", nullable = false, length = 150)
  private String name;

  @Column(name = "name_key", nullable = false, length = 150)
  private String nameKey;

  @Column(name = "group_code", nullable = false, length = 20)
  private String groupCode;

  @Column(name = "value", length = 80)
  private String value;

  @Column(name = "parent_color_id")
  private Long parentColorId;

  @Column(name = "valid_from")
  private LocalDate validFrom;

  @Column(name = "valid_to")
  private LocalDate validTo;

  @Column(name = "status", nullable = false, length = 20)
  private String status;

  @Column(name = "protected_record", nullable = false)
  private boolean protectedRecord;

  @Column(name = "origin_request_id")
  private Long originRequestId;

  protected ColorEntity() {}

  public ColorEntity(
      String code,
      String name,
      String nameKey,
      String groupCode,
      String value,
      Long parentColorId,
      LocalDate validFrom,
      String status,
      Long originRequestId) {
    this.code = code;
    this.name = name;
    this.nameKey = nameKey;
    this.groupCode = groupCode;
    this.value = value;
    this.parentColorId = parentColorId;
    this.validFrom = validFrom;
    this.status = status;
    this.originRequestId = originRequestId;
  }

  public Long getId() {
    return id;
  }

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public String getNameKey() {
    return nameKey;
  }

  public String getGroupCode() {
    return groupCode;
  }

  public String getValue() {
    return value;
  }

  public Long getParentColorId() {
    return parentColorId;
  }

  public LocalDate getValidFrom() {
    return validFrom;
  }

  public LocalDate getValidTo() {
    return validTo;
  }

  public String getStatus() {
    return status;
  }

  public boolean isProtectedRecord() {
    return protectedRecord;
  }

  public Long getOriginRequestId() {
    return originRequestId;
  }
}
