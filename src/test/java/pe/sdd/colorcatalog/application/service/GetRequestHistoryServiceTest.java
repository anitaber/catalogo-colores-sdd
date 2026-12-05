package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.HistoryAction;
import pe.sdd.colorcatalog.domain.model.HistoryEntry;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.Role;

/** Historial de una solicitud en orden cronológico (FR-016). T066. */
class GetRequestHistoryServiceTest {

  @Test
  void FR016_history_inChronologicalOrder() {
    var requests = new InMemoryPorts.Requests();
    Actor ana = new Actor("ana", Role.CREATOR);
    OffsetDateTime now = OffsetDateTime.now(InMemoryPorts.CLOCK);
    ColorRequest request = ColorRequest.register(1L, ana, ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null), false, now);
    request.verify(ana, Optional.empty(), false, LocalDate.now(InMemoryPorts.CLOCK), now.plusMinutes(1));
    requests.save(request);

    assertThat(new GetRequestHistoryService(requests).history(1L))
        .extracting(HistoryEntry::action)
        .containsExactly(HistoryAction.REGISTERED, HistoryAction.VERIFIED);
  }

  @Test
  void unknown_throwsRequestNotFound() {
    assertThatThrownBy(() -> new GetRequestHistoryService(new InMemoryPorts.Requests()).history(9L))
        .isInstanceOf(RequestNotFoundException.class);
  }
}
