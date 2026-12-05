package pe.sdd.colorcatalog.domain.port;

import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;

/** Solicitudes de color guardadas; el historial solo recibe entradas nuevas (research R-09). */
public interface ColorRequestRepositoryPort {

  ColorRequest save(ColorRequest request);

  Optional<ColorRequest> findById(long id);

  /** Consulta solicitudes por fecha de registro descendente (D19). */
  ResultPage<ColorRequest> search(RequestFilter filter, int page, int size);
}
