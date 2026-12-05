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

/** Observar una solicitud (FR-008). T053. */
class ReturnColorRequestServiceTest {

  @Test
  void FR008_return_savesTheComment_andDoesNotChangeTheCatalog() {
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

    ColorRequest returned =
        new ReturnColorRequestService(requests, InMemoryPorts.CLOCK)
            .returnWithComment(new Actor("luis", Role.APPROVER), 1L, "Corregir el valor del color");

    assertThat(returned.status()).isEqualTo(RequestStatus.RETURNED);
    assertThat(requests.byId.get(1L).history().getLast().comment()).isEqualTo("Corregir el valor del color");
    assertThat(colors.colors).hasSize(catalogSize);
  }
}
