package pe.sdd.colorcatalog.infrastructure.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj del sistema en la zona {@code app.time-zone} (research R-08). Los casos de uso toman de
 * aquí la fecha y hora actuales y se las pasan al dominio como parámetro.
 */
@Configuration
public class TimeConfig {

  @Bean
  public Clock clock(@Value("${app.time-zone}") String timeZone) {
    return Clock.system(ZoneId.of(timeZone));
  }
}
