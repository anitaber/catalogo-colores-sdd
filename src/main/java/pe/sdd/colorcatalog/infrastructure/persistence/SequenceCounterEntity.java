package pe.sdd.colorcatalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Contador sin huecos (tabla {@code sequence_counter}): filas COLOR y REQUEST (R-06, D18). */
@Entity
@Table(name = "sequence_counter")
public class SequenceCounterEntity {

  @Id
  @Column(name = "name", length = 20)
  private String name;

  @Column(name = "next_value", nullable = false)
  private long nextValue;

  protected SequenceCounterEntity() {}

  public String getName() {
    return name;
  }

  /** Devuelve el valor actual y deja el siguiente. */
  public long takeNext() {
    return nextValue++;
  }
}
