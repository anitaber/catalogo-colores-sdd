package pe.sdd.colorcatalog.domain.model;

/** Resultado de aprobar: la solicitud APPROVED y el color que entró al catálogo (RN-09). */
public record ApprovalOutcome(ColorRequest request, Color color) {}
