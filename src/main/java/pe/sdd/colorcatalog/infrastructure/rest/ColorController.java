package pe.sdd.colorcatalog.infrastructure.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pe.sdd.colorcatalog.application.usecase.GetColorDetailUseCase;
import pe.sdd.colorcatalog.application.usecase.SearchColorsUseCase;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.infrastructure.rest.api.ColorsApi;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorDetail;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorGroup;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.ColorPage;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.RecordStatus;
import pe.sdd.colorcatalog.infrastructure.rest.api.model.Role;

/** Consultas del catálogo: implementa la interfaz generada desde {@code api/openapi.yaml}. */
@RestController
public class ColorController implements ColorsApi {

  private final SearchColorsUseCase search;
  private final GetColorDetailUseCase detail;
  private final ActorResolver actorResolver;
  private final ColorRequestMapper mapper;

  public ColorController(
      SearchColorsUseCase search,
      GetColorDetailUseCase detail,
      ActorResolver actorResolver,
      ColorRequestMapper mapper) {
    this.search = search;
    this.detail = detail;
    this.actorResolver = actorResolver;
    this.mapper = mapper;
  }

  @Override
  public ResponseEntity<ColorPage> searchColors(
      String xUsuario,
      Role xRol,
      ColorGroup group,
      String parentCode,
      RecordStatus status,
      String text,
      Integer page,
      Integer size) {
    actorResolver.resolve(xUsuario, xRol);
    ColorFilter filter =
        new ColorFilter(
            group == null ? null : pe.sdd.colorcatalog.domain.model.ColorGroup.valueOf(group.name()),
            blankToNull(parentCode),
            status == null ? null : pe.sdd.colorcatalog.domain.model.RecordStatus.valueOf(status.name()),
            blankToNull(text));
    return ResponseEntity.ok(mapper.toColorPage(search.search(filter, page, size)));
  }

  @Override
  public ResponseEntity<ColorDetail> getColorDetail(String code, String xUsuario, Role xRol) {
    actorResolver.resolve(xUsuario, xRol);
    return ResponseEntity.ok(mapper.toDto(detail.get(code)));
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.strip();
  }
}
