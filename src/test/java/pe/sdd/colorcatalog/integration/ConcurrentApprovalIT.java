package pe.sdd.colorcatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

/** Aprobaciones simultáneas contra MySQL (research R-06 y R-07). T057. */
class ConcurrentApprovalIT extends AbstractIntegrationTest {

  /** Lanza las dos aprobaciones a la vez y devuelve sus respuestas. */
  private List<MockHttpServletResponse> approveAtOnce(long first, long second) throws Exception {
    CountDownLatch start = new CountDownLatch(1);
    try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
      List<Callable<MockHttpServletResponse>> calls =
          List.of(first, second).stream()
              .<Callable<MockHttpServletResponse>>map(
                  id ->
                      () -> {
                        start.await();
                        return approve("luis", id).andReturn().getResponse();
                      })
              .toList();
      List<Future<MockHttpServletResponse>> futures = calls.stream().map(pool::submit).toList();
      start.countDown();
      return List.of(futures.get(0).get(), futures.get(1).get());
    }
  }

  @Test
  void R07_sameNameAtOnce_leavesOneActiveColor() throws Exception {
    String name = uniqueName("Turquesa");
    long first = validatedId("ana", proposal(name, "BASIC", "#40E0D0", null));
    long second = validatedId("eva", proposal(name, "BASIC", "#40E0D1", null));

    List<MockHttpServletResponse> responses = approveAtOnce(first, second);

    assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 422);
    MockHttpServletResponse rejected = responses.stream().filter(r -> r.getStatus() == 422).findFirst().orElseThrow();
    assertThat((String) JsonPath.read(rejected.getContentAsString(), "$.code")).isEqualTo("NAME_ALREADY_EXISTS");
    assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM color WHERE name = ? AND status = 'ACTIVE'", Long.class, name))
        .isEqualTo(1L);
    assertThat(List.of(statusOf(first), statusOf(second))).containsExactlyInAnyOrder("APPROVED", "VALIDATED");
  }

  @Test
  void R06_twoApprovalsAtOnce_getDistinctConsecutiveCodes() throws Exception {
    long first = validatedId("ana", proposal(uniqueName("Coral"), "BASIC", "#FF7F50", null));
    long second = validatedId("ana", proposal(uniqueName("Salmón"), "BASIC", "#FA8072", null));

    List<MockHttpServletResponse> responses = approveAtOnce(first, second);

    assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsOnly(200);
    List<Integer> numbers =
        responses.stream()
            .map(r -> { try { return JsonPath.<String>read(r.getContentAsString(), "$.color.code"); } catch (Exception e) { throw new IllegalStateException(e); } })
            .map(code -> Integer.parseInt(code.substring(4)))
            .sorted()
            .toList();
    assertThat(numbers.get(1)).isEqualTo(numbers.get(0) + 1);
  }
}
