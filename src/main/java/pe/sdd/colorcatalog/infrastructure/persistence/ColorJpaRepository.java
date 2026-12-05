package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de {@code color}. */
public interface ColorJpaRepository extends JpaRepository<ColorEntity, Long> {

  Optional<ColorEntity> findByCode(String code);
}
