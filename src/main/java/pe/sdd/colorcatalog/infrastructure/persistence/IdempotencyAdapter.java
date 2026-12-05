package pe.sdd.colorcatalog.infrastructure.persistence;

import java.util.Optional;
import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.port.IdempotencyPort;
import pe.sdd.colorcatalog.domain.port.IdempotencyRecord;

/** Implementa {@link IdempotencyPort} sobre {@code idempotency_record} (research R-05). */
@Component
public class IdempotencyAdapter implements IdempotencyPort {

  private final IdempotencyRecordJpaRepository repository;

  public IdempotencyAdapter(IdempotencyRecordJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  public Optional<IdempotencyRecord> find(String userId, String operation, String key) {
    return repository
        .findByUserIdAndOperationAndIdemKey(userId, operation, key)
        .map(
            e ->
                new IdempotencyRecord(
                    e.getUserId(),
                    e.getOperation(),
                    e.getIdemKey(),
                    e.getBodyHash(),
                    e.getResponseStatus(),
                    e.getResponseBody()));
  }

  @Override
  public void save(IdempotencyRecord record) {
    repository.save(
        new IdempotencyRecordEntity(
            record.userId(),
            record.operation(),
            record.key(),
            record.bodyHash(),
            record.responseStatus(),
            record.responseBody()));
  }
}
