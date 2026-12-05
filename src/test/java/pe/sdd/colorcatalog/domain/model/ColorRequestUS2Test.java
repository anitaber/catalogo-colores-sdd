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
 * Agregado ColorRequest: aprobar, observar, rechazar y corregir (US2). T051.
 *
 * <p>CR-001 (T087): el Aprobador decide sobre solicitudes VALIDATED (RN-07 modificada), así que
 * los casos del Aprobador parten de {@link #validated()} (escenarios «modificado por CR-001»).
 */
class ColorRequestUS2Test {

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

  private static ColorRequest verified() {
    ColorRequest request =
        ColorRequest.register(
            3L, ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D0", null), false, NOW);
    request.verify(ANA, Optional.empty(), false, TODAY, NOW);
    return request;
  }

  /** Verificada por la Creadora y validada por la Evaluadora (CR-001). */
  private static ColorRequest validated() {
    ColorRequest request = verified();
    request.validate(EVA, NOW);
    return request;
  }

  private static ColorRequest returned() {
    ColorRequest request = validated();
    request.returnWithComment(LUIS, "Corregir el valor del color", NOW);
    return request;
  }

  @Test
  void US2_CA01_RN09_approve_createsActiveColorWithCodeAndValidity() {
    ColorRequest request = validated();

    Color color = request.approve(LUIS, codes, false, TODAY, NOW.plusHours(1));

    assertThat(request.status()).isEqualTo(RequestStatus.APPROVED);
    assertThat(request.approverId()).isEqualTo("luis");
    assertThat(request.decidedAt()).isEqualTo(NOW.plusHours(1));
    assertThat(request.colorCode()).isEqualTo("COL-000001");
    assertThat(color.code()).isEqualTo("COL-000001");
    assertThat(color.name()).isEqualTo("Turquesa");
    assertThat(color.group()).isEqualTo(ColorGroup.BASIC);
    assertThat(color.value()).isEqualTo("#40E0D0");
    assertThat(color.status()).isEqualTo(RecordStatus.ACTIVE);
    assertThat(color.validFrom()).isEqualTo(TODAY);
    assertThat(color.validTo()).isNull();
    assertThat(color.protectedRecord()).isFalse();
    assertThat(color.originRequestId()).isEqualTo(3L);
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.APPROVED);
              assertThat(e.fromStatus()).isEqualTo(RequestStatus.VALIDATED);
              assertThat(e.toStatus()).isEqualTo(RequestStatus.APPROVED);
              assertThat(e.comment()).isNull();
            });
  }

  @Test
  void US2_CA09_RN07_onlyApprover_decides() {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.approve(ANA, codes, false, TODAY, NOW))
        .isInstanceOf(RoleNotAllowedException.class)
        .hasFieldOrPropertyWithValue("rule", "RN-07");
    assertThatThrownBy(() -> request.returnWithComment(ANA, "x", NOW)).isInstanceOf(RoleNotAllowedException.class);
    assertThatThrownBy(() -> request.reject(ANA, "x", NOW)).isInstanceOf(RoleNotAllowedException.class);
    assertThat(codesTaken).hasValue(0);
  }

  @Test
  void US2_CA08_approveDrafted_isNotAllowed() {
    ColorRequest drafted =
        ColorRequest.register(4L, ANA, ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null), false, NOW);

    assertThatThrownBy(() -> drafted.approve(LUIS, codes, false, TODAY, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
    assertThat(codesTaken).hasValue(0);
  }

  @Test
  void US2_CA12_D2_nameAlreadyActive_isRejected_andStaysValidated() {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.approve(LUIS, codes, true, TODAY, NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "NAME_ALREADY_EXISTS");
    assertThat(request.status()).isEqualTo(RequestStatus.VALIDATED);
    assertThat(codesTaken).hasValue(0);
  }

  @Test
  void D1_approve_doesNotCheckTheParentAgain() {
    ColorRequest request =
        ColorRequest.register(
            5L, ANA, ProposedColor.of("Verde mar", ColorGroup.HEXADECIMAL, "#3CB371", "BAS-004"), false, NOW);
    Color green = new Color("BAS-004", "Verde", ColorGroup.BASIC, "#008000", null, null, null, RecordStatus.ACTIVE, false, null);
    request.verify(ANA, Optional.of(green), false, TODAY, NOW);
    request.validate(EVA, NOW);

    // La aprobación no recibe el color padre: no lo vuelve a comprobar (D1).
    Color color = request.approve(LUIS, codes, false, TODAY.plusDays(30), NOW.plusDays(30));

    assertThat(color.parentCode()).isEqualTo("BAS-004");
  }

  @Test
  void D17_userWithBothRoles_approvesOwnRequest() {
    ColorRequest request = validated();

    request.approve(new Actor("ana", Role.APPROVER), codes, false, TODAY, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.APPROVED);
  }

  @Test
  void US2_CA02_return_withComment_leavesReturned_andCommentInHistory() {
    ColorRequest request = returned();

    assertThat(request.status()).isEqualTo(RequestStatus.RETURNED);
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.RETURNED);
              assertThat(e.comment()).isEqualTo("Corregir el valor del color");
              assertThat(e.role()).isEqualTo(Role.APPROVER);
            });
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void US2_CA03_D26_commentIsRequired(String comment) {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.returnWithComment(LUIS, comment, NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "COMMENT_REQUIRED")
        .hasFieldOrPropertyWithValue("rule", "RN-08");
    assertThatThrownBy(() -> request.reject(LUIS, comment, NOW))
        .hasFieldOrPropertyWithValue("code", "COMMENT_REQUIRED");
    assertThat(request.status()).isEqualTo(RequestStatus.VALIDATED);
  }

  @Test
  void US2_CA04_comment1000_isAccepted() {
    ColorRequest request = validated();

    request.returnWithComment(LUIS, "x".repeat(1000), NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.RETURNED);
  }

  @Test
  void US2_CA04_RN08_comment1001_isRejected() {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.returnWithComment(LUIS, "x".repeat(1001), NOW))
        .isInstanceOf(BusinessRuleException.class)
        .hasFieldOrPropertyWithValue("code", "COMMENT_TOO_LONG");
  }

  @Test
  void D26_spacesAroundTheComment_count() {
    ColorRequest request = validated();

    assertThatThrownBy(() -> request.reject(LUIS, " " + "x".repeat(999) + " ", NOW))
        .hasFieldOrPropertyWithValue("code", "COMMENT_TOO_LONG");
  }

  @Test
  void US2_CA05_reject_isFinal() {
    ColorRequest request = validated();

    request.reject(LUIS, "No corresponde al catálogo", NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.REJECTED);
    assertThat(request.history().getLast().action()).isEqualTo(HistoryAction.REJECTED);
    assertThatThrownBy(() -> request.approve(LUIS, codes, false, TODAY, NOW)).isInstanceOf(FinalStateException.class);
    assertThatThrownBy(() -> request.edit(ANA, ProposedColor.of("Coral", ColorGroup.BASIC, "#FF7F50", null), false, NOW))
        .isInstanceOf(FinalStateException.class);
  }

  @Test
  void US2_CA06_D12_D13_editReturned_leavesDrafted_withOneEditedEntry() {
    ColorRequest request = returned();
    int before = request.history().size();

    request.edit(ANA, ProposedColor.of("Turquesa", ColorGroup.BASIC, "#40E0D1", null), false, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.DRAFTED);
    assertThat(request.proposal().value()).isEqualTo("#40E0D1");
    assertThat(request.history()).hasSize(before + 1);
    assertThat(request.history().getLast())
        .satisfies(
            e -> {
              assertThat(e.action()).isEqualTo(HistoryAction.EDITED);
              assertThat(e.fromStatus()).isEqualTo(RequestStatus.RETURNED);
              assertThat(e.toStatus()).isEqualTo(RequestStatus.DRAFTED);
            });
    assertThatThrownBy(() -> request.approve(LUIS, codes, false, TODAY, NOW))
        .isInstanceOf(TransitionNotAllowedException.class);
  }

  @Test
  void US2_CA07_deleteReturned_leavesDeleted() {
    ColorRequest request = returned();

    request.delete(ANA, NOW);

    assertThat(request.status()).isEqualTo(RequestStatus.DELETED);
  }
}
