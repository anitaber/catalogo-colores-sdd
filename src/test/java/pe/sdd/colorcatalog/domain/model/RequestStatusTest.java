package pe.sdd.colorcatalog.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import pe.sdd.colorcatalog.domain.exception.FinalStateException;
import pe.sdd.colorcatalog.domain.exception.TransitionNotAllowedException;

/** Ciclo de vida de la solicitud (spec, RN-10 y RN-11). T011; CR-001: T083. */
class RequestStatusTest {

  private static final Map<RequestStatus, Set<RequestStatus>> ALLOWED =
      Map.of(
          RequestStatus.DRAFTED,
              EnumSet.of(RequestStatus.DRAFTED, RequestStatus.VERIFIED, RequestStatus.DELETED),
          // CR-001 (R-16): VERIFIED ya no pasa a APPROVED; primero la valida el Evaluador.
          RequestStatus.VERIFIED,
              EnumSet.of(RequestStatus.VALIDATED, RequestStatus.RETURNED, RequestStatus.REJECTED),
          RequestStatus.VALIDATED,
              EnumSet.of(RequestStatus.APPROVED, RequestStatus.RETURNED, RequestStatus.REJECTED),
          RequestStatus.RETURNED, EnumSet.of(RequestStatus.DRAFTED, RequestStatus.DELETED));

  static Stream<Arguments> allowedTransitions() {
    return ALLOWED.entrySet().stream()
        .flatMap(e -> e.getValue().stream().map(to -> Arguments.of(e.getKey(), to)));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @MethodSource("allowedTransitions")
  void RN11_lifecycleTransitions_areAllowed(RequestStatus from, RequestStatus to) {
    assertThat(from.canTransitionTo(to)).isTrue();
    assertThatCode(() -> from.checkTransitionTo(to)).doesNotThrowAnyException();
  }

  @Test
  void RN11_anyOtherTransition_isRejected() {
    for (RequestStatus from : ALLOWED.keySet()) {
      for (RequestStatus to : RequestStatus.values()) {
        if (ALLOWED.get(from).contains(to)) {
          continue;
        }
        assertThat(from.canTransitionTo(to)).as("%s -> %s", from, to).isFalse();
        assertThatThrownBy(() -> from.checkTransitionTo(to))
            .as("%s -> %s", from, to)
            .isInstanceOf(TransitionNotAllowedException.class)
            .hasFieldOrPropertyWithValue("code", "TRANSITION_NOT_ALLOWED")
            .hasFieldOrPropertyWithValue("rule", "RN-11");
      }
    }
  }

  @Test
  void CR001_verifiedToApproved_isRejected() {
    assertThat(RequestStatus.VERIFIED.canTransitionTo(RequestStatus.APPROVED)).isFalse();
    assertThatThrownBy(() -> RequestStatus.VERIFIED.checkTransitionTo(RequestStatus.APPROVED))
        .isInstanceOf(TransitionNotAllowedException.class);
  }

  @ParameterizedTest
  @EnumSource(names = {"APPROVED", "REJECTED", "DELETED"})
  void RN10_finalStates_admitNoAction(RequestStatus finalStatus) {
    assertThat(finalStatus.isFinal()).isTrue();
    for (RequestStatus to : RequestStatus.values()) {
      assertThat(finalStatus.canTransitionTo(to)).isFalse();
      assertThatThrownBy(() -> finalStatus.checkTransitionTo(to))
          .isInstanceOf(FinalStateException.class)
          .hasFieldOrPropertyWithValue("code", "FINAL_STATE")
          .hasFieldOrPropertyWithValue("rule", "RN-10");
    }
  }

  @ParameterizedTest
  @EnumSource(names = {"DRAFTED", "VERIFIED", "VALIDATED", "RETURNED"})
  void RN10_openStates_areNotFinal(RequestStatus status) {
    assertThat(status.isFinal()).isFalse();
  }
}
