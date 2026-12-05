package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.model.Role;

/** Consultar solicitudes (FR-015, D6, D19, D30). T066. */
class SearchColorRequestsServiceTest {

  @Test
  void D6_D19_everyCreatorsRequests_newestFirst() {
    var requests = new InMemoryPorts.Requests();
    OffsetDateTime now = OffsetDateTime.now(InMemoryPorts.CLOCK);
    requests.save(ColorRequest.register(1L, new Actor("ana", Role.CREATOR), ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null), false, now));
    requests.save(ColorRequest.register(2L, new Actor("eva", Role.CREATOR), ProposedColor.of("Ocre", ColorGroup.BASIC, "#CC7722", null), false, now.plusMinutes(1)));

    ResultPage<ColorRequest> page =
        new SearchColorRequestsService(requests).search(new RequestFilter(RequestStatus.DRAFTED, null), 0, 20);

    assertThat(page.content()).extracting(ColorRequest::id).containsExactly(2L, 1L);
  }

  @Test
  void D30_noMatches_hasMessage() {
    ResultPage<ColorRequest> page =
        new SearchColorRequestsService(new InMemoryPorts.Requests())
            .search(new RequestFilter(RequestStatus.APPROVED, null), 0, 20);

    assertThat(page.message()).isEqualTo("No hay coincidencias con la búsqueda.");
  }
}
