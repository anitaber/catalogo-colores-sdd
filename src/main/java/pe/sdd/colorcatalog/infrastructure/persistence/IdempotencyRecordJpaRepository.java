package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data de {@code idempotency_record}. */
public interface IdempotencyRecordJpaRepository
    extends JpaRepository<IdempotencyRecordEntity, Long> {

  Optional<IdempotencyRecordEntity> findByUserIdAndOperationAndIdemKey(
      String userId, String operation, String idemKey);
}
