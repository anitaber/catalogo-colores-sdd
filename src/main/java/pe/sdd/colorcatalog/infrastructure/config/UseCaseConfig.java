package pe.sdd.colorcatalog.infrastructure.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.sdd.colorcatalog.application.idempotency.IdempotentExecution;
import pe.sdd.colorcatalog.application.service.ApproveColorRequestService;
import pe.sdd.colorcatalog.application.service.DeleteColorRequestService;
import pe.sdd.colorcatalog.application.service.RejectColorRequestService;
import pe.sdd.colorcatalog.application.service.ReturnColorRequestService;
import pe.sdd.colorcatalog.application.service.SearchColorRequestsService;
import pe.sdd.colorcatalog.application.service.SearchColorsService;
import pe.sdd.colorcatalog.application.service.EditColorRequestService;
import pe.sdd.colorcatalog.application.service.GetColorDetailService;
import pe.sdd.colorcatalog.application.service.GetColorRequestService;
import pe.sdd.colorcatalog.application.service.GetRequestHistoryService;
import pe.sdd.colorcatalog.application.service.RegisterColorRequestService;
import pe.sdd.colorcatalog.application.service.ValidateColorRequestService;
import pe.sdd.colorcatalog.application.service.VerifyColorRequestService;
import pe.sdd.colorcatalog.domain.port.ColorCodeGeneratorPort;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;
import pe.sdd.colorcatalog.domain.port.IdempotencyPort;
import pe.sdd.colorcatalog.domain.port.RequestNumberGeneratorPort;

/**
 * Crea los beans de la capa {@code application}, que no depende de Spring (research R-01). Los
 * casos de uso de cada historia se agregan aquí (T049, T063, T075).
 */
@Configuration
public class UseCaseConfig {

  @Bean
  public IdempotentExecution idempotentExecution(IdempotencyPort idempotencyPort) {
    return new IdempotentExecution(idempotencyPort);
  }

  // --- US1: registrar, editar, verificar y eliminar (T049) ---

  @Bean
  public RegisterColorRequestService registerColorRequestService(
      ColorRequestRepositoryPort requests,
      ColorRepositoryPort colors,
      RequestNumberGeneratorPort numbers,
      Clock clock) {
    return new RegisterColorRequestService(requests, colors, numbers, clock);
  }

  @Bean
  public EditColorRequestService editColorRequestService(
      ColorRequestRepositoryPort requests, ColorRepositoryPort colors, Clock clock) {
    return new EditColorRequestService(requests, colors, clock);
  }

  @Bean
  public VerifyColorRequestService verifyColorRequestService(
      ColorRequestRepositoryPort requests, ColorRepositoryPort colors, Clock clock) {
    return new VerifyColorRequestService(requests, colors, clock);
  }

  /** CR-001 (FR-019). */
  @Bean
  public ValidateColorRequestService validateColorRequestService(
      ColorRequestRepositoryPort requests, Clock clock) {
    return new ValidateColorRequestService(requests, clock);
  }

  @Bean
  public DeleteColorRequestService deleteColorRequestService(
      ColorRequestRepositoryPort requests, Clock clock) {
    return new DeleteColorRequestService(requests, clock);
  }

  // --- US2: aprobar, observar y rechazar (T063) ---

  @Bean
  public ApproveColorRequestService approveColorRequestService(
      ColorRequestRepositoryPort requests,
      ColorRepositoryPort colors,
      ColorCodeGeneratorPort codes,
      Clock clock) {
    return new ApproveColorRequestService(requests, colors, codes, clock);
  }

  @Bean
  public ReturnColorRequestService returnColorRequestService(
      ColorRequestRepositoryPort requests, Clock clock) {
    return new ReturnColorRequestService(requests, clock);
  }

  @Bean
  public RejectColorRequestService rejectColorRequestService(
      ColorRequestRepositoryPort requests, Clock clock) {
    return new RejectColorRequestService(requests, clock);
  }

  // --- US3: consultas (T075) ---

  @Bean
  public SearchColorsService searchColorsService(ColorRepositoryPort colors) {
    return new SearchColorsService(colors);
  }

  @Bean
  public GetColorDetailService getColorDetailService(ColorRepositoryPort colors) {
    return new GetColorDetailService(colors);
  }

  @Bean
  public SearchColorRequestsService searchColorRequestsService(ColorRequestRepositoryPort requests) {
    return new SearchColorRequestsService(requests);
  }

  @Bean
  public GetColorRequestService getColorRequestService(ColorRequestRepositoryPort requests) {
    return new GetColorRequestService(requests);
  }

  @Bean
  public GetRequestHistoryService getRequestHistoryService(ColorRequestRepositoryPort requests) {
    return new GetRequestHistoryService(requests);
  }
}
