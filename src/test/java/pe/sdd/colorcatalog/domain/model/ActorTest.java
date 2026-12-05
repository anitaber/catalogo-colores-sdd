package pe.sdd.colorcatalog.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Usuario que actúa: identificador y rol (research R-04). T012. */
class ActorTest {

  @Test
  void actor_keepsUserAndRole() {
    Actor actor = new Actor("ana", Role.CREATOR);

    assertThat(actor.userId()).isEqualTo("ana");
    assertThat(actor.role()).isEqualTo(Role.CREATOR);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void actor_withoutUser_isRejected(String userId) {
    assertThatThrownBy(() -> new Actor(userId, Role.APPROVER))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void actor_withoutRole_isRejected() {
    assertThatThrownBy(() -> new Actor("ana", null)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void CR001_roles_areCreatorEvaluatorAndApprover() {
    assertThat(Role.values()).containsExactly(Role.CREATOR, Role.EVALUATOR, Role.APPROVER);
  }
}
