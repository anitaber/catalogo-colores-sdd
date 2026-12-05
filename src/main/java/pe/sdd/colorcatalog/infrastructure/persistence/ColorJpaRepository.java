package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio Spring Data de {@code color}. */
public interface ColorJpaRepository extends JpaRepository<ColorEntity, Long> {

  Optional<ColorEntity> findByCode(String code);

  /** Compara con la columna generada {@code active_name} (collation ai_ci, D14; R-07). */
  @Query(value = "SELECT COUNT(*) FROM color WHERE active_name = :nameKey", nativeQuery = true)
  long countActiveName(@Param("nameKey") String nameKey);
}
