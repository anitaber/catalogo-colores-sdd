package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;

/** Rechazar una solicitud (FR-009). T053. */
class RejectColorRequestServiceTest {

  @Test
  void FR009_reject_savesTheComment_andDoesNotChangeTheCatalog() {
    var requests = new InMemoryPorts.Requests();
    var colors = new InMemoryPorts.Colors();
    int catalogSize = colors.colors.size();
    Actor ana = new Actor("ana", Role.CREATOR);
    OffsetDateTime now = OffsetDateTime.now(InMemoryPorts.CLOCK);
    ColorRequest request =
        ColorRequest.register(1L, ana, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, now);
    request.verify(ana, Optional.empty(), false, LocalDate.now(InMemoryPorts.CLOCK), now);
    request.validate(new Actor("eva", Role.EVALUATOR), now); // CR-001 (T090)
    requests.save(request);

    ColorRequest rejected =
        new RejectColorRequestService(requests, InMemoryPorts.CLOCK)
            .reject(new Actor("luis", Role.APPROVER), 1L, "No corresponde al catálogo");

    assertThat(rejected.status()).isEqualTo(RequestStatus.REJECTED);
    assertThat(requests.byId.get(1L).history().getLast().comment()).isEqualTo("No corresponde al catálogo");
    assertThat(colors.colors).hasSize(catalogSize);
  }
}
