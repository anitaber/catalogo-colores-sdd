package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio Spring Data de {@code color}. */
public interface ColorJpaRepository extends JpaRepository<ColorEntity, Long> {

  Optional<ColorEntity> findByCode(String code);

  /** Compara con la columna generada {@code active_name} (collation ai_ci, D14; R-07). */
  @Query(value = "SELECT COUNT(*) FROM color WHERE active_name = :nameKey", nativeQuery = true)
  long countActiveName(@Param("nameKey") String nameKey);

  /** Filtros del catálogo (FR-013); {@code text} ya viene normalizado y con comodines (D28). */
  @Query(
      """
      SELECT c FROM ColorEntity c
      WHERE (:groupCode IS NULL OR c.groupCode = :groupCode)
        AND (:status IS NULL OR c.status = :status)
        AND (:parentId IS NULL OR c.parentColorId = :parentId)
        AND (:text IS NULL OR LOWER(c.code) LIKE :text OR c.nameKey LIKE :text)
      """)
  Page<ColorEntity> search(
      @Param("groupCode") String groupCode,
      @Param("status") String status,
      @Param("parentId") Long parentId,
      @Param("text") String text,
      Pageable pageable);

  List<ColorEntity> findByParentColorIdOrderByCodeAsc(Long parentColorId);
}
