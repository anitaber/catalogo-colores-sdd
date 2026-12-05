package pe.sdd.colorcatalog.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import pe.sdd.colorcatalog.domain.exception.ActiveNameTakenException;
import pe.sdd.colorcatalog.domain.exception.BusinessRuleException;
import pe.sdd.colorcatalog.domain.exception.NotRequestOwnerException;
import pe.sdd.colorcatalog.domain.exception.RoleNotAllowedException;
import pe.sdd.colorcatalog.domain.exception.Violation;
import pe.sdd.colorcatalog.domain.rule.ColorValueRule;
import pe.sdd.colorcatalog.domain.rule.ParentRule;

/**
 * Solicitud de color (agregado raíz, data-model §2.1). Cada operación comprueba el rol, la
 * pertenencia (RN-06) y la transición (RN-10, RN-11) y deja una entrada en el historial (D13).
 * La fecha y hora llegan como parámetro (research R-08).
 */
public final class ColorRequest {

  private static final int MAX_COMMENT = 1000;

  private final long id;
  private final ActionType actionType;
  private final String creatorId;
  private final OffsetDateTime createdAt;
  private final List<HistoryEntry> history;
  private RequestStatus status;
  private ProposedColor proposal;
  private OffsetDateTime verifiedAt;
  private OffsetDateTime decidedAt;
  private String approverId;
  private String colorCode;

  private ColorRequest(
      long id,
      ActionType actionType,
      RequestStatus status,
      String creatorId,
      ProposedColor proposal,
      OffsetDateTime createdAt,
      OffsetDateTime verifiedAt,
      OffsetDateTime decidedAt,
      String approverId,
      String colorCode,
      List<HistoryEntry> history) {
    this.id = id;
    this.actionType = actionType;
    this.status = status;
    this.creatorId = creatorId;
    this.proposal = proposal;
    this.createdAt = createdAt;
    this.verifiedAt = verifiedAt;
    this.decidedAt = decidedAt;
    this.approverId = approverId;
    this.colorCode = colorCode;
    this.history = new ArrayList<>(history);
  }

  /**
   * Registra una solicitud en DRAFTED (FR-001, US1-CA01). Solo un Creador registra (US1-CA14) y la
   * denominación no puede estar en uso por un color Activo (RN-04).
   *
   * @param number número de la solicitud, sin huecos (D18)
   * @param nameInUse si un color Activo ya usa la denominación normalizada (D14)
   */
  public static ColorRequest register(
      long number, Actor actor, ProposedColor proposal, boolean nameInUse, OffsetDateTime now) {
    if (actor.role() != Role.CREATOR) {
      throw new RoleNotAllowedException("RN-06", "Solo un Creador puede registrar solicitudes.");
    }
    checkNameNotInUse(nameInUse);
    ColorRequest request =
        new ColorRequest(
            number, ActionType.CREATION, RequestStatus.DRAFTED, actor.userId(), proposal, now,
            null, null, null, null, List.of());
    request.record(HistoryAction.REGISTERED, actor, now, null, RequestStatus.DRAFTED, null);
    return request;
  }

  /** Reconstruye una solicitud guardada. */
  public static ColorRequest restore(
      long id,
      ActionType actionType,
      RequestStatus status,
      String creatorId,
      ProposedColor proposal,
      OffsetDateTime createdAt,
      OffsetDateTime verifiedAt,
      OffsetDateTime decidedAt,
      String approverId,
      String colorCode,
      List<HistoryEntry> history) {
    return new ColorRequest(
        id, actionType, status, creatorId, proposal, createdAt, verifiedAt, decidedAt, approverId,
        colorCode, history);
  }

  /** Edita la propuesta en DRAFTED o RETURNED; queda en DRAFTED (FR-003, D11, D12). */
  public void edit(Actor actor, ProposedColor newProposal, boolean nameInUse, OffsetDateTime now) {
    checkOwner(actor);
    status.checkTransitionTo(RequestStatus.DRAFTED);
    checkNameNotInUse(nameInUse);
    RequestStatus from = status;
    proposal = newProposal;
    status = RequestStatus.DRAFTED;
    record(HistoryAction.EDITED, actor, now, from, status, null);
  }

  /**
   * Verifica la solicitud: comprueba RN-01 a RN-04 y acumula todos los incumplimientos (FR-005).
   * Si hay alguno, la solicitud sigue en DRAFTED.
   *
   * @param parent el color del catálogo indicado como padre, vacío si no existe o no se indicó
   * @return las advertencias que no impiden verificar (FR-006)
   */
  public List<Warning> verify(
      Actor actor, Optional<Color> parent, boolean nameInUse, LocalDate today, OffsetDateTime now) {
    checkOwner(actor);
    status.checkTransitionTo(RequestStatus.VERIFIED);
    List<Violation> violations = new ArrayList<>();
    ColorValueRule.forGroup(proposal.group()).check(proposal.value()).ifPresent(violations::add);
    ParentRule.violation(proposal.group(), proposal.parentCode(), parent, today)
        .ifPresent(violations::add);
    if (nameInUse) {
      violations.add(ActiveNameTakenException.VIOLATION);
    }
    if (!violations.isEmpty()) {
      throw new BusinessRuleException(violations);
    }
    status = RequestStatus.VERIFIED;
    verifiedAt = now;
    record(HistoryAction.VERIFIED, actor, now, RequestStatus.DRAFTED, status, null);
    return ParentRule.warning(proposal.group(), proposal.parentCode()).stream().toList();
  }

  /** Elimina (lógicamente) una solicitud DRAFTED o RETURNED (FR-004). */
  public void delete(Actor actor, OffsetDateTime now) {
    checkOwner(actor);
    status.checkTransitionTo(RequestStatus.DELETED);
    RequestStatus from = status;
    status = RequestStatus.DELETED;
    record(HistoryAction.DELETED, actor, now, from, status, null);
  }

  /**
   * Valida la solicitud VERIFIED: queda VALIDATED, lista para el Aprobador (CR-001, FR-019). Solo
   * valida un Evaluador (RN-13); si es también el Creador, puede validar la suya (D17). No
   * comprueba la denominación: se comprueba al aprobar (D2). No cambia quién decidió ni cuándo:
   * quién validó queda en el historial (research R-17).
   */
  public void validate(Actor actor, OffsetDateTime now) {
    status.checkTransitionTo(RequestStatus.VALIDATED);
    checkRole(actor, Role.EVALUATOR);
    status = RequestStatus.VALIDATED;
    record(HistoryAction.VALIDATED, actor, now, RequestStatus.VERIFIED, status, null);
  }

  /**
   * Aprueba la solicitud VALIDATED: el color entra al catálogo Activo, con el código recibido,
   * vigencia desde hoy y la solicitud de origen (FR-007, RN-09). Solo decide un Aprobador (RN-07);
   * si es también el Creador, puede aprobar la suya (D17). Vuelve a comprobar la denominación (D2),
   * pero no el color padre (D1). El código se pide solo si todo lo anterior se cumple, para no
   * dejar huecos (D18). Primero la transición (409) y después el rol (403), como en R-19.
   *
   * @param codes entrega el siguiente código {@code COL-}
   */
  public Color approve(
      Actor actor, Supplier<String> codes, boolean nameInUse, LocalDate today, OffsetDateTime now) {
    status.checkTransitionTo(RequestStatus.APPROVED);
    checkRole(actor, Role.APPROVER);
    checkNameNotInUse(nameInUse);
    colorCode = codes.get();
    approverId = actor.userId();
    decidedAt = now;
    status = RequestStatus.APPROVED;
    record(HistoryAction.APPROVED, actor, now, RequestStatus.VALIDATED, status, null);
    return new Color(
        colorCode,
        proposal.name().value(),
        proposal.group(),
        proposal.value(),
        proposal.parentCode(),
        today,
        null,
        RecordStatus.ACTIVE,
        false,
        id);
  }

  /**
   * Observa la solicitud: vuelve al Creador con un comentario (FR-008, RN-08). Sobre una VERIFIED
   * observa el Evaluador (RN-13); sobre una VALIDATED, el Aprobador (RN-07) (CR-001, R-16).
   */
  public void returnWithComment(Actor actor, String comment, OffsetDateTime now) {
    decide(actor, comment, now, RequestStatus.RETURNED, HistoryAction.RETURNED);
  }

  /**
   * Rechaza la solicitud con un comentario; es un estado final (FR-009, RN-08, RN-10). Sobre una
   * VERIFIED rechaza el Evaluador (RN-13); sobre una VALIDATED, el Aprobador (RN-07) (CR-001).
   */
  public void reject(Actor actor, String comment, OffsetDateTime now) {
    decide(actor, comment, now, RequestStatus.REJECTED, HistoryAction.REJECTED);
  }

  private void decide(
      Actor actor, String comment, OffsetDateTime now, RequestStatus target, HistoryAction action) {
    status.checkTransitionTo(target);
    checkRole(actor, status == RequestStatus.VERIFIED ? Role.EVALUATOR : Role.APPROVER);
    checkComment(comment);
    RequestStatus from = status;
    approverId = actor.userId();
    decidedAt = now;
    status = target;
    record(action, actor, now, from, target, comment);
  }

  /**
   * Exige el rol que decide en el estado actual: el Evaluador sobre VERIFIED (RN-13) y el
   * Aprobador sobre VALIDATED (RN-07) (CR-001, research R-19).
   */
  private static void checkRole(Actor actor, Role required) {
    if (actor.role() == required) {
      return;
    }
    if (required == Role.EVALUATOR) {
      throw new RoleNotAllowedException(
          "RN-13", "Solo un Evaluador puede validar, observar o rechazar una solicitud verificada.");
    }
    throw new RoleNotAllowedException(
        "RN-07", "Solo un Aprobador puede aprobar, observar o rechazar una solicitud validada.");
  }

  /** De 1 a 1000 caracteres contando todo lo escrito; vacío o solo espacios no vale (RN-08, D26). */
  private static void checkComment(String comment) {
    if (comment == null || comment.isBlank()) {
      throw new BusinessRuleException(
          new Violation("COMMENT_REQUIRED", "RN-08", "comment", "El comentario es obligatorio."));
    }
    if (comment.length() > MAX_COMMENT) {
      throw new BusinessRuleException(
          new Violation(
              "COMMENT_TOO_LONG",
              "RN-08",
              "comment",
              "El comentario no puede superar los " + MAX_COMMENT + " caracteres."));
    }
  }

  private void checkOwner(Actor actor) {
    if (!creatorId.equals(actor.userId())) {
      throw new NotRequestOwnerException();
    }
  }

  private static void checkNameNotInUse(boolean nameInUse) {
    if (nameInUse) {
      throw new ActiveNameTakenException();
    }
  }

  private void record(
      HistoryAction action,
      Actor actor,
      OffsetDateTime now,
      RequestStatus from,
      RequestStatus to,
      String comment) {
    history.add(new HistoryEntry(action, actor.userId(), actor.role(), now, from, to, comment));
  }

  public long id() {
    return id;
  }

  public ActionType actionType() {
    return actionType;
  }

  public RequestStatus status() {
    return status;
  }

  public String creatorId() {
    return creatorId;
  }

  public ProposedColor proposal() {
    return proposal;
  }

  public OffsetDateTime createdAt() {
    return createdAt;
  }

  public OffsetDateTime verifiedAt() {
    return verifiedAt;
  }

  public OffsetDateTime decidedAt() {
    return decidedAt;
  }

  public String approverId() {
    return approverId;
  }

  public String colorCode() {
    return colorCode;
  }

  /** Historial, en orden; solo se agregan entradas (FR-012). */
  public List<HistoryEntry> history() {
    return List.copyOf(history);
  }
}
