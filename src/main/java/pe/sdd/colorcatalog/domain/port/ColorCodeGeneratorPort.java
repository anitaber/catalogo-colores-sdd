package pe.sdd.colorcatalog.domain.port;

/** Código correlativo del color aprobado: COL- y 6 dígitos (RN-09, D8; research R-06). */
public interface ColorCodeGeneratorPort {

  /** Siguiente código ({@code COL-000001}…), sin huecos ni duplicados. */
  String nextCode();
}
