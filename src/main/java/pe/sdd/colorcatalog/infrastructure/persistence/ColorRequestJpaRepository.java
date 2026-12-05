package pe.sdd.colorcatalog.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio Spring Data de {@code color_request}. */
public interface ColorRequestJpaRepository extends JpaRepository<ColorRequestEntity, Long> {

  /** Filtros de las solicitudes (FR-015); los nulos no filtran. */
  @Query(
      """
      SELECT r FROM ColorRequestEntity r
      WHERE (:status IS NULL OR r.status = :status)
        AND (:creatorId IS NULL OR r.creatorId = :creatorId)
      """)
  Page<ColorRequestEntity> search(
      @Param("status") String status, @Param("creatorId") String creatorId, Pageable pageable);
}
