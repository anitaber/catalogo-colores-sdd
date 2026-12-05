package pe.sdd.colorcatalog.infrastructure.persistence;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.ActionType;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorName;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.HistoryAction;
import pe.sdd.colorcatalog.domain.model.HistoryEntry;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;

/**
 * Implementa {@link ColorRequestRepositoryPort} sobre {@code color_request} y
 * {@code request_history}. Del historial solo inserta las entradas nuevas (research R-09). Las
 * fechas se guardan en la zona {@code app.time-zone} (research R-08).
 */
@Component
public class ColorRequestRepositoryAdapter implements ColorRequestRepositoryPort {

  private final ColorRequestJpaRepository requests;
  private final RequestHistoryJpaRepository history;
  private final ZoneId zone;

  public ColorRequestRepositoryAdapter(
      ColorRequestJpaRepository requests, RequestHistoryJpaRepository history, Clock clock) {
    this.requests = requests;
    this.history = history;
    this.zone = clock.getZone();
  }

  @Override
  public ColorRequest save(ColorRequest request) {
    ColorRequestEntity entity =
        requests.findById(request.id()).orElseGet(() -> new ColorRequestEntity(request.id()));
    entity.setActionType(request.actionType().name());
    entity.setStatus(request.status().name());
    entity.setCreatorId(request.creatorId());
    entity.setName(request.proposal().name().value());
    entity.setGroupCode(request.proposal().group().name());
    entity.setValue(request.proposal().value());
    entity.setParentCode(request.proposal().parentCode());
    entity.setCreatedAt(toLocal(request.createdAt()));
    entity.setVerifiedAt(toLocal(request.verifiedAt()));
    entity.setDecidedAt(toLocal(request.decidedAt()));
    entity.setApproverId(request.approverId());
    entity.setColorCode(request.colorCode());
    requests.save(entity);

    List<HistoryEntry> entries = request.history();
    long saved = history.countByRequestId(request.id());
    for (HistoryEntry e : entries.subList((int) saved, entries.size())) {
      history.save(
          new RequestHistoryEntity(
              request.id(),
              e.action().name(),
              e.userId(),
              e.role().name(),
              toLocal(e.occurredAt()),
              e.fromStatus() == null ? null : e.fromStatus().name(),
              e.toStatus().name(),
              e.comment()));
    }
    return request;
  }

  /** D19: fecha de registro descendente; a igual fecha, el número más alto primero. */
  private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

  @Override
  public ResultPage<ColorRequest> search(RequestFilter filter, int page, int size) {
    Page<ColorRequestEntity> found =
        requests.search(
            filter.status() == null ? null : filter.status().name(),
            filter.creatorId(),
            PageRequest.of(page, size, NEWEST_FIRST));
    return new ResultPage<>(
        found.getContent().stream().map(this::toDomain).toList(), page, size, found.getTotalElements());
  }

  @Override
  public Optional<ColorRequest> findById(long id) {
    return requests.findById(id).map(this::toDomain);
  }

  private ColorRequest toDomain(ColorRequestEntity e) {
    List<HistoryEntry> entries =
        history.findByRequestIdOrderByIdAsc(e.getId()).stream()
            .map(
                h ->
                    new HistoryEntry(
                        HistoryAction.valueOf(h.getAction()),
                        h.getUserId(),
                        Role.valueOf(h.getRole()),
                        toOffset(h.getOccurredAt()),
                        h.getFromStatus() == null ? null : RequestStatus.valueOf(h.getFromStatus()),
                        RequestStatus.valueOf(h.getToStatus()),
                        h.getComment()))
            .toList();
    ProposedColor proposal =
        new ProposedColor(
            ColorName.of(e.getName()),
            ColorGroup.valueOf(e.getGroupCode()),
            e.getValue(),
            e.getParentCode());
    return ColorRequest.restore(
        e.getId(),
        ActionType.valueOf(e.getActionType()),
        RequestStatus.valueOf(e.getStatus()),
        e.getCreatorId(),
        proposal,
        toOffset(e.getCreatedAt()),
        toOffset(e.getVerifiedAt()),
        toOffset(e.getDecidedAt()),
        e.getApproverId(),
        e.getColorCode(),
        entries);
  }

  private LocalDateTime toLocal(OffsetDateTime dateTime) {
    return dateTime == null ? null : dateTime.atZoneSameInstant(zone).toLocalDateTime();
  }

  private OffsetDateTime toOffset(LocalDateTime dateTime) {
    return dateTime == null ? null : dateTime.atZone(zone).toOffsetDateTime();
  }
}
