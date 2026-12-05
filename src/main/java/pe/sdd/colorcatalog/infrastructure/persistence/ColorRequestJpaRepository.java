package pe.sdd.colorcatalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de {@code color_request}. */
public interface ColorRequestJpaRepository extends JpaRepository<ColorRequestEntity, Long> {}
