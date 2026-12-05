package pe.sdd.colorcatalog.domain.port;

import java.util.Optional;

/** Almacén de los resultados de operaciones idempotentes (research R-05). */
public interface IdempotencyPort {

  Optional<IdempotencyRecord> find(String userId, String operation, String key);

  void save(IdempotencyRecord record);
}
