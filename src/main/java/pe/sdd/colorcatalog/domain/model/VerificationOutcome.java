package pe.sdd.colorcatalog.domain.model;

import java.util.List;

/** Resultado de verificar: la solicitud y sus advertencias (FR-005, FR-006). */
public record VerificationOutcome(ColorRequest request, List<Warning> warnings) {

  public VerificationOutcome {
    warnings = List.copyOf(warnings);
  }
}
