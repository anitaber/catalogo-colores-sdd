package pe.sdd.colorcatalog.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.sdd.colorcatalog.application.idempotency.IdempotentExecution;
import pe.sdd.colorcatalog.domain.port.IdempotencyPort;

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
}
