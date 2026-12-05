package pe.sdd.colorcatalog.domain.port;

import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.ColorRequest;

/** Solicitudes de color guardadas; el historial solo recibe entradas nuevas (research R-09). */
public interface ColorRequestRepositoryPort {

  ColorRequest save(ColorRequest request);

  Optional<ColorRequest> findById(long id);
}
