package pe.sdd.colorcatalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de {@code color_group}. */
public interface ColorGroupJpaRepository extends JpaRepository<ColorGroupEntity, String> {}
