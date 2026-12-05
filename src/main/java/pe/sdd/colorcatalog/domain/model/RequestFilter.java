package pe.sdd.colorcatalog.domain.model;

/** Filtros de las solicitudes (FR-015); los vacíos no filtran. Todos ven todas (D6). */
public record RequestFilter(RequestStatus status, String creatorId) {}
