package pe.sdd.colorcatalog.infrastructure.rest;

import org.springframework.stereotype.Component;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.ProposedColor;
import pe.sdd.colorcatalog.domain.model.VerificationOutcome;
import pe.sdd.colorcatalog.domain.model.Warning;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorProposal;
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
