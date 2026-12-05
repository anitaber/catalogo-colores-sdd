package pe.sdd.colorcatalog.application.usecase;

import java.util.List;
import pe.sdd.colorcatalog.domain.model.HistoryEntry;

/** Historial cronológico de una solicitud (FR-012, FR-016, US3). */
public interface GetRequestHistoryUseCase {

  List<HistoryEntry> history(long requestId);
}
