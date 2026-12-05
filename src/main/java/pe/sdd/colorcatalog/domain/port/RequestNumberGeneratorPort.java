package pe.sdd.colorcatalog.domain.port;

/** Número de la solicitud: único, correlativo y sin huecos (D18; research R-06). */
public interface RequestNumberGeneratorPort {

  /** Siguiente número (1, 2, 3…); si la transacción falla, el número no se consume. */
  long nextNumber();
}
