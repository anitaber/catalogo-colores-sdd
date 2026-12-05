package pe.sdd.colorcatalog.infrastructure.rest;

import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.Actor;
import pe.sdd.colorcatalog.domain.model.Role;

/**
 * Convierte las cabeceras {@code X-Usuario} y {@code X-Rol} en el {@link Actor} que recibe cada
 * caso de uso (research R-04). La autenticación ocurre fuera del sistema.
 */
@Component
public class ActorResolver {

  public static final String USER_HEADER = "X-Usuario";
  public static final String ROLE_HEADER = "X-Rol";

  /**
   * @throws IdentityMissingException si falta el usuario o el rol
   */
  public Actor resolve(String userHeader, pe.sdd.colorcatalog.infrastructure.rest.api.model.Role roleHeader) {
    if (userHeader == null || userHeader.isBlank()) {
      throw new IdentityMissingException("Falta el usuario en la cabecera " + USER_HEADER + ".");
    }
    if (roleHeader == null) {
      throw new IdentityMissingException("Falta el rol en la cabecera " + ROLE_HEADER + ".");
    }
    return new Actor(userHeader.strip(), Role.valueOf(roleHeader.name()));
  }
}
