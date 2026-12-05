package pe.sdd.colorcatalog.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.FinalStateException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;

/**
 * CR-001: validación del Evaluador antes de la aprobación (FR-019, RN-07, RN-08, RN-13; research
 * R-16 y R-19). T086.
 */
class ColorRequestCR001Test {

  private static final OffsetDateTime NOW =
      OffsetDateTime.of(2026, 12, 5, 10, 0, 0, 0, ZoneOffset.ofHours(-5));
  private static final LocalDate TODAY = NOW.toLocalDate();
  private static final Actor ANA = new Actor("ana", Role.CREATOR);
  private static final Actor EVA = new Actor("eva", Role.EVALUATOR);
  private static final Actor LUIS = new Actor("luis", Role.APPROVER);

  private AtomicInteger codesTaken;
  private Supplier<String> codes;

  @BeforeEach
  void setUp() {
    codesTaken = new AtomicInteger();
    codes = () -> "COL-%06d".formatted(codesTaken.incrementAndGet());
  }

  private static ColorRequest drafted() {
    return ColorRequest.register(
        7L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
  }

  private static ColorRequest verified() {
    ColorRequest request = drafted();
    request.verify(ANA, Optional.empty(), false, TODAY, NOW);
    return request;
  }

  private static ColorRequest validated() {
    ColorRequest request = verified();
    request.validate(EVA, NOW);
    return request;
  }

  @Test
  void US2_CA13_validate_leavesValidated_withHistoryEntry() {
    ColorRequest request = verified();

    request.validate(EVA, NOW.plusHours(1));

    assertThat(request.status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(request.approverId()).isNull();
    assertThat(request.decidedAt()).isNull();
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.VALIDATED);
              assertThat(e.userId()).isEqualTo("eva");
              assertThat(e.role()).isEqualTo(Role.EVALUATOR);
              assertThat(e.occurredAt()).isEqualTo(NOW.plusHours(1));
              assertThat(e.fromStatus()).isEqualTo(RequestStatus.VERIFIED);
              assertThat(e.toStatus()).isEqualTo(RequestStatus.VALIDATED);
              assertThat(e.comment()).isNull();
            });
  }

  @Test
  void US2_CA14_evaluatorReturnsVerified_withComment() {
    ColorRequest request = verified();

    request.returnWithComment(EVA, "Revisar el valor del color", NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.RETURNED);
    assertThat(request.approverId()).isEqualTo("eva");
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.RETURNED);
              assertThat(e.role()).isEqualTo(Role.EVALUATOR);
              assertThat(e.fromStatus()).isEqualTo(RequestStatus.VERIFIED);
              assertThat(e.comment()).isEqualTo("Revisar el valor del color");
            });
  }

  @Test
  void US2_CA15_evaluatorRejectsVerified_isFinal() {
    ColorRequest request = verified();

    request.reject(EVA, "No corresponde al catálogo", NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.REJECTED);
    assertThat(request.history().getLast().fromStatus()).isEqualTo(RequestStatus.VERIFIED);
    assertThatThrownBy(() -> request.validate(EVA, NOW)).isInstanceOf(FinalStateException.class);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void US2_CA16_evaluatorComment_isRequired(String comment) {
    ColorRequest request = verified();

    assertThatThrownBy(() -> request.returnWithComment(EVA, comment, NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "COMMENT_REQUIRED")
        .hasFieldOrPropertyWithValue("rule", "RN-08");
    assertThatThrownBy(() -> request.reject(EVA, comment, NOW))
        .hasFieldOrPropertyWithValue("code", "COMMENT_REQUIRED");
    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
  }

  @Test
  void US2_CA16_evaluatorComment_1000Accepted_1001Rejected() {
    ColorRequest tooLong = verified();
    assertThatThrownBy(() -> tooLong.reject(EVA, "x".repeat(1001), NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "COMMENT_TOO_LONG");

    ColorRequest request = verified();
    request.returnWithComment(EVA, "x".repeat(1000), NOW);
    assertThat(request.status()).isEqualTo(RequestStatus.RETURNED);
  }

  @Test
  void US2_CA17_validateDraftedOrValidated_isNotAllowed() {
    assertThatThrownBy(() -> drafted().validate(EVA, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThatThrownBy(() -> validated().validate(EVA, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
  }

  @Test
  void US2_CA17_evaluatorReturnsOrRejectsDrafted_isNotAllowed() {
    ColorRequest request = drafted();

    assertThatThrownBy(() -> request.returnWithComment(EVA, "x", NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThatThrownBy(() -> request.reject(EVA, "x", NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
  }

  @Test
  void US2_CA17_RN07_evaluatorOnValidated_isRoleNotAllowed() {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.returnWithComment(EVA, "x", NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-07");
    assertThatThrownBy(() -> request.reject(EVA, "x", NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-07");
    assertThatThrownBy(() -> request.approve(EVA, codes, false, TODAY, NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-07");
    assertThat(request.status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(codesTaken).hasValue(0);
  }

  @Test
  void US2_CA18_RN13_onlyEvaluator_validates() {
    ColorRequest request = verified();

    assertThatThrownBy(() -> request.validate(ANA, NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-13");
    assertThatThrownBy(() -> request.validate(LUIS, NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-13");
    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
  }

  @Test
  void US2_CA18_RN13_approverOnVerified_cannotReturnOrReject() {
    ColorRequest request = verified();

    assertThatThrownBy(() -> request.returnWithComment(LUIS, "x", NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-13");
    assertThatThrownBy(() -> request.reject(LUIS, "x", NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-13");
  }

  @Test
  void US2_CA08_CA19_approveVerified_isNotAllowed() {
    ColorRequest request = verified();

    assertThatThrownBy(() -> request.approve(LUIS, codes, false, TODAY, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThat(request.status()).isEqualTo(RequestStatus.VERIFIED);
    assertThat(codesTaken).hasValue(0);
  }

  @Test
  void US2_CA20_D17_userWithThreeRoles_validatesAndApprovesOwnRequest() {
    ColorRequest request = verified();

    request.validate(new Actor("ana", Role.EVALUATOR), NOW);
    request.approve(new Actor("ana", Role.APPROVER), codes, false, TODAY, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.APPROVED);
    assertThat(request.history())
        .extracting(HistoryEntry::action)
        .containsExactly(
            HistoryAction.REGISTERED,
            HistoryAction.VERIFIED,
            HistoryAction.VALIDATED,
            HistoryAction.APPROVED);
  }

  @Test
  void D2_validate_doesNotCheckTheName() {
    ColorRequest request = verified();

    // validate no recibe si la denominación está en uso: se comprueba otra vez al aprobar (D2).
    request.validate(EVA, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.VALIDATED);
    assertThatThrownBy(() -> request.approve(LUIS, codes, true, TODAY, NOW))
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
  }
}
