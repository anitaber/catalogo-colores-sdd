package pe.sdd.colorcatalog.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.NotRequestOwnerException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.Violation;

/** Agregado ColorRequest: registrar, editar, verificar y eliminar (US1). T033. */
class ColorRequestUS1Test {

  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final LocalDate TODAY = NOW.toLocalDate();
  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor LUIS = new Actor("luis", Role.CREATOR);
  private static final Color GREEN =
      new Color("BAS-004", "Verde", ColorGroup.BASIC, "#008000", null, null, null, RecordStatus.ACTIVE, false, null);

  private static ProposedColor proposal(String name, ColorGroup group, String value, String parent) {
    return ProposedColor.of(name, group, value, parent);
  }

  private static ColorRequest registered(ProposedColor proposal) {
    return ColorRequest.register(7L, ANA, proposal, false, NOW);
  }

  @Test
  void US1_CA01_register_createsDraftedWithRegisteredEntry() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));

    assertThat(request.id()).isEqualTo(7L);
    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
    assertThat(request.actionType()).isEqualTo(ActionType.CREATION);
    assertThat(request.creatorId()).isEqualTo("ana");
    assertThat(request.createdAt()).isEqualTo(NOW);
    assertThat(request.proposal().name().value()).isEqualTo("Turquesa");
    assertThat(request.history())
        .singleElement()
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.REGISTERED);
              assertThat(e.fromStatus()).isNull();
              assertThat(e.toStatus()).isEqualTo(RequestStatus.DRAFTED);
              assertThat(e.userId()).isEqualTo("ana");
              assertThat(e.role()).isEqualTo(Role.CREATOR);
            });
  }

  @Test
  void D24_groupIsRequiredToRegister() {
    assertThatThrownBy(() -> proposal("Turquesa", null, "#40E0D0", null))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "REQUIRED_FIELD");
  }

  @Test
  void US1_CA14_onlyCreatorRegisters() {
    Actor approver = new Actor("eva", Role.APPROVER);

    assertThatThrownBy(
            () -> ColorRequest.register(1L, approver, proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-06");
  }

  @Test
  void US1_CA09_nameUsedByActiveColor_isRejectedOnRegister() {
    assertThatThrownBy(
            () -> ColorRequest.register(1L, ANA, proposal("rojo", ColorGroup.BASIC, "#FF0001", null), true, NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS")
        .hasFieldOrPropertyWithValue("rule", "RN-04");
  }

  @Test
  void FR003_D11_edit_inDrafted_leavesEditedEntry() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));

    request.edit(ANA, proposal("Turquesa claro", ColorGroup.BASIC, "#40E0D1", null), false, NOW.plusMinutes(1));

    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
    assertThat(request.proposal().name().value()).isEqualTo("Turquesa claro");
    assertThat(request.history()).extracting(HistoryEntry::action)
        .containsExactly(HistoryAction.REGISTERED, HistoryAction.EDITED);
    assertThat(request.history().getLast().fromStatus()).isEqualTo(RequestStatus.DRAFTED);
  }

  @Test
  void US1_CA09_nameUsedByActiveColor_isRejectedOnEdit() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));

    assertThatThrownBy(() -> request.edit(ANA, proposal("Rojo", ColorGroup.BASIC, "#FF0000", null), true, NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(request.proposal().name().value()).isEqualTo("Turquesa");
  }

  @Test
  void US1_CA02_verify_validHexadecimalWithCurrentParent_isVerified() {
    ColorRequest request = registered(proposal("Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004"));

    List<Warning> warnings = request.verify(ANA, Optional.of(GREEN), false, TODAY, NOW.plusMinutes(2));

    assertThat(warnings).isEmpty();
    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
    assertThat(request.verifiedAt()).isEqualTo(NOW.plusMinutes(2));
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.VERIFIED);
              assertThat(e.fromStatus()).isEqualTo(RequestStatus.DRAFTED);
              assertThat(e.toStatus()).isEqualTo(RequestStatus.VERIFIED);
            });
  }

  @Test
  void FR005_verify_reportsAllViolations_andStaysDrafted() {
    ColorRequest request = registered(proposal("Rojo", ColorGroup.BASIC, "FF0000", "BAS-004"));

    assertThatThrownBy(() -> request.verify(ANA, Optional.of(GREEN), true, TODAY, NOW))
        .isInstanceOfSatisfying(
            BusinessRuleException.class,
            ex ->
                assertThat(ex.getViolations())
                    .extracting(Violation::code)
                    .containsExactlyInAnyOrder("INVALID_VALUE_FORMAT", "PARENT_NOT_ALLOWED", "NAME_ALREADY_EXISTS"));
    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
    assertThat(request.history()).hasSize(1);
  }

  @Test
  void US1_CA06_verify_withoutOptionalParent_returnsWarning() {
    ColorRequest request = registered(proposal("Rojo tráfico", ColorGroup.RAL, "RAL 3020", null));

    List<Warning> warnings = request.verify(ANA, Optional.empty(), false, TODAY, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
    assertThat(warnings).extracting(Warning::code).containsExactly("PARENT_RECOMMENDED");
  }

  @Test
  void US1_CA13_exceptionBicolor_isVerified() {
    ColorRequest request = registered(proposal("Bicolor rojo y blanco", ColorGroup.EXCEPTION, "bicolor", null));

    request.verify(ANA, Optional.empty(), false, TODAY, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
    assertThat(request.proposal().value()).isEqualTo("BICOLOR");
  }

  @Test
  void US1_CA11_delete_inDrafted_leavesDeleted() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));

    request.delete(ANA, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.DELETED);
    assertThat(request.history().getLast().action()).isEqualTo(HistoryAction.DELETED);
  }

  @Test
  void US1_CA10_otherCreator_cannotEditVerifyOrDelete() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));
    ProposedColor other = proposal("Coral", ColorGroup.BASIC, "#FF7F50", null);

    assertThatThrownBy(() -> request.edit(LUIS, other, false, NOW)).isInstanceOf(NotRequestOwnerException.class);
    assertThatThrownBy(() -> request.verify(LUIS, Optional.empty(), false, TODAY, NOW))
        .isInstanceOf(NotRequestOwnerException.class);
    assertThatThrownBy(() -> request.delete(LUIS, NOW)).isInstanceOf(NotRequestOwnerException.class);
    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
  }

  @Test
  void US1_CA12_verifiedRequest_cannotBeEditedOrDeleted() {
    ColorRequest request = registered(proposal("Turquesa", ColorGroup.BASIC, "#40E0D0", null));
    request.verify(ANA, Optional.empty(), false, TODAY, NOW);

    assertThatThrownBy(() -> request.edit(ANA, proposal("Coral", ColorGroup.BASIC, "#FF7F50", null), false, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThatThrownBy(() -> request.delete(ANA, NOW)).isInstanceOf(TransitionNotAllowedException.class);
  }
}
