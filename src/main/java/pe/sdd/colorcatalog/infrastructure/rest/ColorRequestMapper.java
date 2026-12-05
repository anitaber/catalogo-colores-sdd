package pe.sdd.colorcatalog.infrastructure.rest;

import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorDetail;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.HistoryEntry;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ApprovalResult;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorPage;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorProposal;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorRequestPage;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.RecordStatus;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.RequestStatus;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.VerificationResult;

/** Convierte entre el modelo de dominio y los DTO generados desde {@code api/openapi.yaml}. */
@Component
public class ColorRequestMapper {

  public ProposedColor toDomain(ColorProposal dto) {
    return ProposedColor.of(
        dto.getName(),
        dto.getGroup() == null ? null : ColorGroup.valueOf(dto.getGroup().name()),
        dto.getValue(),
        dto.getParentCode());
  }

  public pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorRequest toDto(ColorRequest request) {
    ProposedColor proposal = request.proposal();
    ColorProposal proposalDto =
        new ColorProposal()
            .name(proposal.name().value())
            .group(
                pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorGroup.valueOf(
                    proposal.group().name()))
            .value(proposal.value())
            .parentCode(proposal.parentCode());
    return new pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorRequest()
        .id(request.id())
        .actionType(
            pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorRequest.ActionTypeEnum.valueOf(
                request.actionType().name()))
        .status(RequestStatus.valueOf(request.status().name()))
        .creatorId(request.creatorId())
        .proposal(proposalDto)
        .createdAt(request.createdAt())
        .verifiedAt(request.verifiedAt())
        .decidedAt(request.decidedAt())
        .approverId(request.approverId())
        .colorCode(request.colorCode());
  }

  public ApprovalResult toDto(ApprovalOutcome outcome) {
    return new ApprovalResult().request(toDto(outcome.request())).color(toDto(outcome.color()));
  }

  public ColorPage toColorPage(ResultPage<Color> page) {
    return new ColorPage()
        .content(page.content().stream().map(this::toDto).toList())
        .page(page.page())
        .size(page.size())
        .totalElements(page.totalElements())
        .totalPages(page.totalPages())
        .message(page.message());
  }

  public ColorRequestPage toRequestPage(ResultPage<ColorRequest> page) {
    return new ColorRequestPage()
        .content(page.content().stream().map(this::toDto).toList())
        .page(page.page())
        .size(page.size())
        .totalElements(page.totalElements())
        .totalPages(page.totalPages())
        .message(page.message());
  }

  public pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorDetail toDto(ColorDetail detail) {
    Color color = detail.color();
    return new pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorDetail()
        .code(color.code())
        .name(color.name())
        .group(
            pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorGroup.valueOf(color.group().name()))
        .value(color.value())
        .parentCode(color.parentCode())
        .validFrom(color.validFrom())
        .validTo(color.validTo())
        .status(RecordStatus.valueOf(color.status().name()))
        .protectedRecord(color.protectedRecord())
        .originRequestId(color.originRequestId())
        .children(detail.children().stream().map(this::toDto).toList());
  }

  public pe.sdd.colorcatalog.infrastructure.rest.api.model.HistoryEntry toDto(HistoryEntry entry) {
    return new pe.sdd.colorcatalog.infrastructure.rest.api.model.HistoryEntry()
        .action(
            pe.sdd.colorcatalog.infrastructure.rest.api.model.HistoryAction.valueOf(entry.action().name()))
        .userId(entry.userId())
        .role(pe.sdd.colorcatalog.infrastructure.rest.api.model.Role.valueOf(entry.role().name()))
        .occurredAt(entry.occurredAt())
        .fromStatus(entry.fromStatus() == null ? null : RequestStatus.valueOf(entry.fromStatus().name()))
        .toStatus(RequestStatus.valueOf(entry.toStatus().name()))
        .comment(entry.comment());
  }

  private pe.sdd.colorcatalog.infrastructure.rest.api.model.Color toDto(Color color) {
    return new pe.sdd.colorcatalog.infrastructure.rest.api.model.Color()
        .code(color.code())
        .name(color.name())
        .group(
            pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorGroup.valueOf(color.group().name()))
        .value(color.value())
        .parentCode(color.parentCode())
        .validFrom(color.validFrom())
        .validTo(color.validTo())
        .status(RecordStatus.valueOf(color.status().name()))
        .protectedRecord(color.protectedRecord())
        .originRequestId(color.originRequestId());
  }

  public VerificationResult toDto(VerificationOutcome outcome) {
    return new VerificationResult()
        .request(toDto(outcome.request()))
        .warnings(outcome.warnings().stream().map(this::toDto).toList());
  }

  private pe.sdd.colorcatalog.infrastructure.rest.api.model.Warning toDto(Warning warning) {
    return new pe.sdd.colorcatalog.infrastructure.rest.api.model.Warning()
        .code(warning.code())
        .message(warning.message());
  }
}
