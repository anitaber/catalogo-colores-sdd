package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Lectura bloqueante del contador: {@code SELECT … FOR UPDATE} (research R-06). */
public interface SequenceCounterJpaRepository extends Repository<SequenceCounterEntity, String> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select c from SequenceCounterEntity c where c.name = :name")
  Optional<SequenceCounterEntity> findForUpdate(@Param("name") String name);
}
