package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.exception.ActiveNameTakenException;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorName;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;

/**
 * Implementa {@link ColorRepositoryPort} sobre la tabla {@code color}. Traduce la violación del
 * índice único {@code active_name} a {@link ActiveNameTakenException} (research R-07).
 */
@Component
public class ColorRepositoryAdapter implements ColorRepositoryPort {

  /** Índice único de la columna generada {@code active_name} (V1, research R-07). */
  private static final String ACTIVE_NAME_INDEX = "uk_color_active_name";

  private final ColorJpaRepository repository;

  public ColorRepositoryAdapter(ColorJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<Color> findByCode(String code) {
    return repository.findByCode(code).map(this::toDomain);
  }

  @Override
  public boolean existsActiveName(String nameKey) {
    return repository.countActiveName(nameKey) > 0;
  }

  @Override
  public Color save(Color color) {
    Long parentId =
        color.parentCode() == null
            ? null
            : repository.findByCode(color.parentCode()).map(ColorEntity::getId).orElse(null);
    try {
      repository.saveAndFlush(
          new ColorEntity(
              color.code(),
              color.name(),
              ColorName.of(color.name()).key(),
              color.group().name(),
              color.value(),
              parentId,
              color.validFrom(),
              color.status().name(),
              color.originRequestId()));
    } catch (DataIntegrityViolationException e) {
      if (String.valueOf(e.getMostSpecificCause().getMessage()).contains(ACTIVE_NAME_INDEX)) {
        throw new ActiveNameTakenException();
      }
      throw e;
    }
    return color;
  }

  private Color toDomain(ColorEntity e) {
    String parentCode =
        e.getParentColorId() == null
            ? null
            : repository.findById(e.getParentColorId()).map(ColorEntity::getCode).orElse(null);
    return new Color(
        e.getCode(),
        e.getName(),
        ColorGroup.valueOf(e.getGroupCode()),
        e.getValue(),
        parentCode,
        e.getValidFrom(),
        e.getValidTo(),
        RecordStatus.valueOf(e.getStatus()),
        e.isProtectedRecord(),
        e.getOriginRequestId());
  }
}
