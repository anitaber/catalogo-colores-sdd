package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.List;
import org.springframework.data.repository.Repository;

/**
 * Historial de solo inserción (research R-09): el repositorio solo expone guardar y leer; no
 * ofrece operaciones para modificar ni borrar entradas.
 */
public interface RequestHistoryJpaRepository extends Repository<RequestHistoryEntity, Long> {

  RequestHistoryEntity save(RequestHistoryEntity entry);

  List<RequestHistoryEntity> findByRequestIdOrderByIdAsc(Long requestId);

  long countByRequestId(Long requestId);
}
