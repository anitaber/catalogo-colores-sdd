package pe.sdd.colorcatalog.domain.model;

/** Usuario que actúa, ya autenticado fuera del sistema (research R-04). */
public record Actor(String userId, Role role) {

  public Actor {
    if (userId == null || userId.isBlank()) {
      throw new IllegalArgumentException("El usuario es obligatorio");
    }
    if (role == null) {
      throw new IllegalArgumentException("El rol es obligatorio");
    }
  }
}
