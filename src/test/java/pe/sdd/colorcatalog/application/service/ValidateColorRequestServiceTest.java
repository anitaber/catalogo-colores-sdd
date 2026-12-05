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
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;

/** Validar una solicitud (CR-001, FR-019). T089. */
class ValidateColorRequestServiceTest {

  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor EVA = new Actor("eva", Role.EVALUATOR);

  @Test
  void FR019_validate_savesTheRequest_asValidated() {
    var requests = new InMemoryPorts.Requests();
    OffsetDateTime now = OffsetDateTime.now(InMemoryPorts.CLOCK);
    ColorRequest request =
        ColorRequest.register(1L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, now);
    request.verify(ANA, Optional.empty(), false, LocalDate.now(InMemoryPorts.CLOCK), now);
    requests.save(request);

    ColorRequest validated =
        new ValidateColorRequestService(requests, InMemoryPorts.CLOCK).validate(EVA, 1L);

    assertThat(validated.status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(requests.byId.get(1L).status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(requests.byId.get(1L).history().getLast().action()).isEqualTo(HistoryAction.VALIDATED);
  }

  @Test
  void unknownRequest_isNotFound() {
    var service = new ValidateColorRequestService(new InMemoryPorts.Requests(), InMemoryPorts.CLOCK);

    assertThatThrownBy(() -> service.validate(EVA, 99L)).isInstanceOf(RequestNotFoundException.class);
  }
}
