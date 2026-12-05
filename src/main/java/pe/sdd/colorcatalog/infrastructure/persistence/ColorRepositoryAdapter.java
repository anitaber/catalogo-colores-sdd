package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.exception.ActiveNameTakenException;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorName;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.model.ResultPage;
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

  /** D19: fecha de aprobación descendente (MySQL deja los nulos al final) y luego el código. */
  private static final Sort CATALOG_ORDER =
      Sort.by(Sort.Order.desc("validFrom"), Sort.Order.asc("code"));

  @Override
  public ResultPage<Color> search(ColorFilter filter, int page, int size) {
    Long parentId = null;
    if (filter.parentCode() != null) {
      Optional<ColorEntity> parent = repository.findByCode(filter.parentCode());
      if (parent.isEmpty()) {
        return new ResultPage<>(List.of(), page, size, 0);
      }
      parentId = parent.get().getId();
    }
    String text =
        filter.text() == null || filter.text().isBlank()
            ? null
            : "%" + ColorName.of(filter.text()).key() + "%";
    Page<ColorEntity> found =
        repository.search(
            filter.group() == null ? null : filter.group().name(),
            filter.status() == null ? null : filter.status().name(),
            parentId,
            text,
            PageRequest.of(page, size, CATALOG_ORDER));
    return new ResultPage<>(
        found.getContent().stream().map(this::toDomain).toList(), page, size, found.getTotalElements());
  }

  @Override
  public List<Color> findChildren(String code) {
    return repository
        .findByCode(code)
        .map(parent -> repository.findByParentColorIdOrderByCodeAsc(parent.getId()))
        .orElse(List.of())
        .stream()
        .map(this::toDomain)
        .toList();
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
