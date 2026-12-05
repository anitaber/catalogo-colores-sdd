package pe.sdd.colorcatalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.RequestStatus;
import pe.sdd.colorcatalog.domain.model.Role;

/** Registrar una solicitud (FR-001, FR-002, RN-04, D18). T034. */
class RegisterColorRequestServiceTest {

  private InMemoryPorts.Requests requests;
  private InMemoryPorts.Numbers numbers;
  private RegisterColorRequestService service;

  @BeforeEach
  void setUp() {
    requests = new InMemoryPorts.Requests();
    numbers = new InMemoryPorts.Numbers();
    service = new RegisterColorRequestService(requests, new InMemoryPorts.Colors(), numbers, InMemoryPorts.CLOCK);
  }

  @Test
  void US1_CA01_register_savesDraftedWithNextNumberAndConfiguredTime() {
    ColorRequest request =
        service.register(new Actor("ana", Role.CREATOR), ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null));

    assertThat(request.id()).isEqualTo(1L);
    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
    assertThat(request.createdAt()).isEqualTo(OffsetDateTime.now(InMemoryPorts.CLOCK));
    assertThat(requests.byId).containsKey(1L);
  }

  @Test
  void US1_CA09_D14_nameOfActiveColor_normalized_isRejected() {
    assertThatThrownBy(
            () -> service.register(new Actor("ana", Role.CREATOR), ProposedColor.of("  marron ", ColorGroup.BASIC, "#A52A2B", null)))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(requests.saves).isZero();
  }

  @Test
  void US1_CA14_approverOnly_cannotRegister() {
    assertThatThrownBy(
            () -> service.register(new Actor("eva", Role.APPROVER), ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null)))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("code", "ROLE_NOT_ALLOWED");
    assertThat(requests.saves).isZero();
  }
}
