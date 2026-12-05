package pe.sdd.colorcatalog.application.service;

import java.util.List;
import pe.sdd.colorcatalog.application.usecase.GetRequestHistoryUseCase;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.HistoryEntry;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/** Historial de una solicitud en orden cronológico (FR-012, FR-016). Sin Spring (R-01). */
public class GetRequestHistoryService implements GetRequestHistoryUseCase {

  private final ColorRequestRepositoryPort requests;

  public GetRequestHistoryService(ColorRequestRepositoryPort requests) {
    this.requests = requests;
  }

  @Override
  public List<HistoryEntry> history(long requestId) {
    return requests
        .findById(requestId)
        .orElseThrow(() -> new RequestNotFoundException(requestId))
        .history();
  }
}
