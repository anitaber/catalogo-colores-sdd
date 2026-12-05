package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.RequestNotFoundException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.Role;

/** Editar una solicitud (FR-003, RN-04, D10). T035. */
class EditColorRequestServiceTest {

  private static final Actor ANA = new Actor("ana", Role.CREATOR);

  private InMemoryPorts.Requests requests;
  private EditColorRequestService service;

  @BeforeEach
  void setUp() {
    requests = new InMemoryPorts.Requests();
    requests.save(
        ColorRequest.register(5L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, OffsetDateTime.now(InMemoryPorts.CLOCK)));
    service = new EditColorRequestService(requests, new InMemoryPorts.Colors(), InMemoryPorts.CLOCK);
  }

  @Test
  void edit_changesTheProposalAndSaves() {
    ColorRequest edited = service.edit(ANA, 5L, ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null));

    assertThat(edited.proposal().name().value()).isEqualTo("Coral");
    assertThat(requests.saves).isEqualTo(2);
  }

  @Test
  void D10_US1_CA09_nameOfActiveColor_isRejectedOnEdit() {
    assertThatThrownBy(() -> service.edit(ANA, 5L, ProposedColor.of("ROJO", ColorGroup.BASIC, "#FF0000", null)))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(requests.saves).isEqualTo(1);
  }

  @Test
  void edit_unknownRequest_isNotFound() {
    assertThatThrownBy(() -> service.edit(ANA, 99L, ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null)))
        .isInstanceOf(RequestNotFoundException.class);
  }
}
