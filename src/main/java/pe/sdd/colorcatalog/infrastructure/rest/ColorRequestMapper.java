package pe.sdd.colorcatalog.infrastructure.rest;

import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.ApprovalOutcome;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ApprovalResult;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorProposal;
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
