package pe.sdd.colorcatalog.infrastructure.persistence;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.sdd.colorcatalog.domain.port.ColorCodeGeneratorPort;
import pe.sdd.colorcatalog.domain.port.RequestNumberGeneratorPort;

/**
 * Correlativos sin huecos ni duplicados (research R-06, D18): lee la fila del contador con
 * {@code SELECT … FOR UPDATE} y la incrementa en la transacción de quien llama, que es
 * obligatoria; si esa transacción se revierte, el número no se consume.
 */
@Component
public class SequenceCounterAdapter implements ColorCodeGeneratorPort, RequestNumberGeneratorPort {

  static final String COLOR = "COLOR";
  static final String REQUEST = "REQUEST";

  private final SequenceCounterJpaRepository repository;

  public SequenceCounterAdapter(SequenceCounterJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public String nextCode() {
    return "COL-%06d".formatted(take(COLOR));
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public long nextNumber() {
    return take(REQUEST);
  }

  private long take(String name) {
    return repository
        .findForUpdate(name)
        .orElseThrow(() -> new IllegalStateException("Falta el contador " + name))
        .takeNext();
  }
}
