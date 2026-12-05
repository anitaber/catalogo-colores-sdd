package pe.sdd.colorcatalog.application.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.sdd.colorcatalog.domain.port.IdempotencyPort;
import pe.sdd.colorcatalog.domain.port.IdempotencyRecord;

/** Acciones repetidas con la misma Idempotency-Key (research R-05). T016. */
class IdempotentExecutionTest {

  private static final String REGISTER = "POST /api/v1/color-requests";

  private InMemoryIdempotencyPort port;
  private IdempotentExecution execution;
  private AtomicInteger runs;

  @BeforeEach
  void setUp() {
    port = new InMemoryIdempotencyPort();
    execution = new IdempotentExecution(port);
    runs = new AtomicInteger();
  }

  private IdempotentResponse operation() {
    int run = runs.incrementAndGet();
    return new IdempotentResponse(201, "{\"id\":" + run + "}");
  }

  @Test
  void sameKeyAndSameBody_returnsSavedResponse_withoutRepeatingTheOperation() {
    var request = new IdempotentRequest("ana", REGISTER, "k-1", "{\"name\":\"Turquesa\"}");

    IdempotentResponse first = execution.execute(request, this::operation);
    IdempotentResponse second = execution.execute(request, this::operation);

    assertThat(runs).hasValue(1);
    assertThat(second).isEqualTo(first);
    assertThat(port.records).hasSize(1);
  }

  @Test
  void sameKeyAndOtherBody_isRejectedAsReused() {
    execution.execute(
        new IdempotentRequest("ana", REGISTER, "k-1", "{\"name\":\"Turquesa\"}"), this::operation);

    assertThatThrownBy(
            () ->
                execution.execute(
                    new IdempotentRequest("ana", REGISTER, "k-1", "{\"name\":\"Coral\"}"),
                    this::operation))
        .isInstanceOf(IdempotencyKeyReusedException.class)
        .hasFieldOrPropertyWithValue("code", "IDEMPOTENCY_KEY_REUSED");
    assertThat(runs).hasValue(1);
  }

  @Test
  void key_isScopedByUserAndOperation() {
    String body = "{}";
    execution.execute(new IdempotentRequest("ana", REGISTER, "k-1", body), this::operation);
    execution.execute(new IdempotentRequest("luis", REGISTER, "k-1", body), this::operation);
    execution.execute(
        new IdempotentRequest("ana", "POST /api/v1/color-requests/1/verification", "k-1", body),
        this::operation);

    assertThat(runs).hasValue(3);
    assertThat(port.records).hasSize(3);
  }

  @Test
  void savedRecord_keepsBodyHashStatusAndResponse() {
    execution.execute(new IdempotentRequest("ana", REGISTER, "k-1", "{}"), this::operation);

    IdempotencyRecord saved = port.records.getFirst();
    assertThat(saved.bodyHash()).hasSize(64);
    assertThat(saved.responseStatus()).isEqualTo(201);
    assertThat(saved.responseBody()).isEqualTo("{\"id\":1}");
  }

  @Test
  void failedOperation_savesNothing() {
    var request = new IdempotentRequest("ana", REGISTER, "k-1", "{}");

    assertThatThrownBy(
            () ->
                execution.execute(
                    request,
                    () -> {
                      throw new IllegalStateException("falla");
                    }))
        .isInstanceOf(IllegalStateException.class);
    assertThat(port.records).isEmpty();
  }

  /** Doble en memoria del puerto de salida. */
  static final class InMemoryIdempotencyPort implements IdempotencyPort {
    final List<IdempotencyRecord> records = new ArrayList<>();

    @Override
    public Optional<IdempotencyRecord> find(String userId, String operation, String key) {
      return records.stream()
          .filter(
              r ->
                  r.userId().equals(userId)
                      && r.operation().equals(operation)
                      && r.key().equals(key))
          .findFirst();
    }

    @Override
    public void save(IdempotencyRecord record) {
      records.add(record);
    }
  }
}
