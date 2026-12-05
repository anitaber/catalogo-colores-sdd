package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.NotRequestOwnerException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;

/** Eliminar una solicitud (FR-004, RN-06). T037. */
class DeleteColorRequestServiceTest {

  private static final Actor ANA = new Actor("ana", Role.CREATOR);

  private InMemoryPorts.Requests requests;
  private DeleteColorRequestService service;

  @BeforeEach
  void setUp() {
    requests = new InMemoryPorts.Requests();
    requests.save(
        ColorRequest.register(1L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, OffsetDateTime.now(InMemoryPorts.CLOCK)));
    service = new DeleteColorRequestService(requests, InMemoryPorts.CLOCK);
  }

  @Test
  void FR004_creator_deletesDrafted() {
    assertThat(service.delete(ANA, 1L).status()).isEqualTo(RequestStatus.DELETED);
    assertThat(requests.saves).isEqualTo(2);
  }

  @Test
  void RN06_otherCreator_cannotDelete() {
    assertThatThrownBy(() -> service.delete(new Actor("luis", Role.CREATOR), 1L))
        .isInstanceOf(NotRequestOwnerException.class);
  }

  @Test
  void FR004_onlyDraftedOrReturned_canBeDeleted() {
    new VerifyColorRequestService(requests, new InMemoryPorts.Colors(), InMemoryPorts.CLOCK).verify(ANA, 1L);

    assertThatThrownBy(() -> service.delete(ANA, 1L)).isInstanceOf(TransitionNotAllowedException.class);
  }
}
