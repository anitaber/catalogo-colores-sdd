package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;

/** Verificar una solicitud (FR-005, FR-006, RN-03, D24). T036. */
class VerifyColorRequestServiceTest {

  private static final Actor ANA = new Actor("ana", Role.CREATOR);

  private InMemoryPorts.Requests requests;
  private InMemoryPorts.Colors colors;
  private VerifyColorRequestService service;

  @BeforeEach
  void setUp() {
    requests = new InMemoryPorts.Requests();
    colors = new InMemoryPorts.Colors();
    service = new VerifyColorRequestService(requests, colors, InMemoryPorts.CLOCK);
  }

  private void given(long id, ProposedColor proposal) {
    requests.save(ColorRequest.register(id, ANA, proposal, false, OffsetDateTime.now(InMemoryPorts.CLOCK)));
  }

  @Test
  void verify_loadsTheParentByCode_andSaves() {
    given(1L, ProposedColor.of("Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004"));

    VerificationOutcome outcome = service.verify(ANA, 1L);

    assertThat(colors.searchedCodes).containsExactly("BAS-004");
    assertThat(outcome.request().status()).isEqualTo(RequestStatus.VERIFIED);
    assertThat(outcome.warnings()).isEmpty();
    assertThat(requests.saves).isEqualTo(2);
  }

  @Test
  void FR006_verify_returnsTheWarnings() {
    given(2L, ProposedColor.of("Rojo tráfico", ColorGroup.RAL, "RAL 3020", null));

    VerificationOutcome outcome = service.verify(ANA, 2L);

    assertThat(outcome.warnings()).extracting(Warning::code).containsExactly("PARENT_RECOMMENDED");
    assertThat(colors.searchedCodes).isEmpty();
  }

  @Test
  void D24_verify_checksTheNameAgain() {
    given(3L, ProposedColor.of("Gris perla", ColorGroup.BASIC, "#EAE0C8", null));
    colors.colors.add(
        new pe.sdd.colorcatalog.domain.model.Color(
            "COL-000001", "Gris perla", ColorGroup.BASIC, "#EAE0C8", null, null, null,
            pe.sdd.colorcatalog.domain.model.RecordStatus.ACTIVE, false, 9L));

    assertThatThrownBy(() -> service.verify(ANA, 3L))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(requests.byId.get(3L).status()).isEqualTo(RequestStatus.DRAFTED);
  }

  @Test
  void RN03_unknownParent_isInvalid() {
    given(4L, ProposedColor.of("Verde raro", ColorGroup.HEXADECIMAL, "#3CB372", "BAS-999"));

    assertThatThrownBy(() -> service.verify(ANA, 4L))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "INVALID_PARENT");
  }
}
