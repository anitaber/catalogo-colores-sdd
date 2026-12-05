package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;

/** Implementa {@link ColorRepositoryPort} sobre la tabla {@code color}. */
@Component
public class ColorRepositoryAdapter implements ColorRepositoryPort {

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
