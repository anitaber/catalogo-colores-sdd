package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;

/** Aprobar una solicitud (FR-007, RN-04, RN-09, D2). T052. */
class ApproveColorRequestServiceTest {

  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor LUIS = new Actor("luis", Role.APPROVER);

  private InMemoryPorts.Requests requests;
  private InMemoryPorts.Colors colors;
  private InMemoryPorts.Codes codes;
  private ApproveColorRequestService service;

  @BeforeEach
  void setUp() {
    requests = new InMemoryPorts.Requests();
    colors = new InMemoryPorts.Colors();
    codes = new InMemoryPorts.Codes();
    service = new ApproveColorRequestService(requests, colors, codes, InMemoryPorts.CLOCK);
  }

  private void validated(long id, String name) {
    OffsetDateTime now = OffsetDateTime.now(InMemoryPorts.CLOCK);
    ColorRequest request =
        ColorRequest.register(id, ANA, ProposedColor.of(name, ColorGroup.BASIC, "#40E0D0", null), false, now);
    request.verify(ANA, Optional.empty(), false, LocalDate.now(InMemoryPorts.CLOCK), now);
    request.validate(new Actor("eva", Role.EVALUATOR), now); // CR-001 (T090)
    requests.save(request);
  }

  @Test
  void approve_takesTheCode_andSavesColorAndRequest() {
    validated(1L, "Turquesa");

    ApprovalOutcome outcome = service.approve(LUIS, 1L);

    assertThat(outcome.request().status()).isEqualTo(RequestStatus.APPROVED);
    assertThat(outcome.color().code()).isEqualTo("COL-000001");
    assertThat(outcome.color().validFrom()).isEqualTo(LocalDate.now(InMemoryPorts.CLOCK));
    assertThat(colors.findByCode("COL-000001")).isPresent();
  }

  @Test
  void US2_CA12_D2_secondApprovalWithSameName_isRejected_andStaysValidated() {
    validated(1L, "Turquesa");
    validated(2L, "  turquesa ");
    service.approve(LUIS, 1L);

    assertThatThrownBy(() -> service.approve(LUIS, 2L))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(requests.byId.get(2L).status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(codes.next).isEqualTo(2);
  }
}
