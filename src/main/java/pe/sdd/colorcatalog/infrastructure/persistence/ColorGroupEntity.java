package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Grupo de color (tabla {@code color_group}, data-model §5). */
@Entity
@Table(name = "color_group")
public class ColorGroupEntity {

  @Id
  @Column(name = "code", length = 20)
  private String code;

  @Column(name = "name", nullable = false, length = 50)
  private String name;

  @Column(name = "value_required", nullable = false)
  private boolean valueRequired;

  @Column(name = "parent_rule", nullable = false, length = 20)
  private String parentRule;

  protected ColorGroupEntity() {}

  public String getCode() {
    return code;
  }

  public String getName() {
    return name;
  }

  public boolean isValueRequired() {
    return valueRequired;
  }

  public String getParentRule() {
    return parentRule;
  }
}
