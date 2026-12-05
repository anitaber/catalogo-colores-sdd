package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.Role;

/** Consultar una solicitud (D6). T066. */
class GetColorRequestServiceTest {

  @Test
  void D6_anyUser_seesTheRequest() {
    var requests = new InMemoryPorts.Requests();
    requests.save(ColorRequest.register(1L, new Actor("ana", Role.CREATOR), ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null), false, OffsetDateTime.now(InMemoryPorts.CLOCK)));

    assertThat(new GetColorRequestService(requests).get(1L).creatorId()).isEqualTo("ana");
  }

  @Test
  void unknown_throwsRequestNotFound() {
    assertThatThrownBy(() -> new GetColorRequestService(new InMemoryPorts.Requests()).get(9L))
        .isInstanceOf(RequestNotFoundException.class);
  }
}
