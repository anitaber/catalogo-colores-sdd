package pe.sdd.colorcatalog.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pe.sdd.colorcatalog.domain.model.Color;
import pe.sdd.colorcatalog.domain.model.ColorFilter;
import pe.sdd.colorcatalog.domain.model.ColorGroup;
import pe.sdd.colorcatalog.domain.model.ColorName;
import pe.sdd.colorcatalog.domain.model.ColorRequest;
import pe.sdd.colorcatalog.domain.model.RecordStatus;
import pe.sdd.colorcatalog.domain.model.RequestFilter;
import pe.sdd.colorcatalog.domain.model.ResultPage;
import pe.sdd.colorcatalog.domain.port.ColorCodeGeneratorPort;
import pe.sdd.colorcatalog.domain.port.ColorRepositoryPort;
import pe.sdd.colorcatalog.domain.port.ColorRequestRepositoryPort;
import pe.sdd.colorcatalog.domain.port.RequestNumberGeneratorPort;

/** Dobles en memoria de los puertos de salida para las pruebas de casos de uso. */
final class InMemoryPorts {

  static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-05T15:00:00Z"), ZoneId.of("America/Lima"));

  private InMemoryPorts() {}

  static final class Requests implements ColorRequestRepositoryPort {
    final Map<Long, ColorRequest> byId = new HashMap<>();
    int saves;

    @Override
    public ColorRequest save(ColorRequest request) {
      saves++;
      byId.put(request.id(), request);
      return request;
    }

    @Override
    public ResultPage<ColorRequest> search(RequestFilter filter, int page, int size) {
      List<ColorRequest> found =
          byId.values().stream()
              .filter(r -> filter.status() == null || r.status() == filter.status())
              .filter(r -> filter.creatorId() == null || r.creatorId().equals(filter.creatorId()))
              .sorted(Comparator.comparing(ColorRequest::createdAt).reversed())
              .toList();
      return InMemoryPorts.page(found, page, size);
    }

    @Override
    public Optional<ColorRequest> findById(long id) {
      return Optional.ofNullable(byId.get(id));
    }
  }

  static final class Colors implements ColorRepositoryPort {
    final List<Color> colors = new ArrayList<>();
    final List<String> searchedCodes = new ArrayList<>();

    Colors() {
      colors.add(new Color("BAS-003", "Rojo", ColorGroup.BASIC, "#FF0000", null, null, null, RecordStatus.ACTIVE, false, null));
      colors.add(new Color("BAS-004", "Verde", ColorGroup.BASIC, "#008000", null, null, null, RecordStatus.ACTIVE, false, null));
      colors.add(new Color("BAS-009", "Marrón", ColorGroup.BASIC, "#A52A2A", null, null, null, RecordStatus.ACTIVE, false, null));
    }

    @Override
    public Optional<Color> findByCode(String code) {
      searchedCodes.add(code);
      return colors.stream().filter(c -> c.code().equals(code)).findFirst();
    }

    @Override
    public ResultPage<Color> search(ColorFilter filter, int page, int size) {
      String text = filter.text() == null ? null : ColorName.of(filter.text()).key();
      List<Color> found =
          colors.stream()
              .filter(c -> filter.group() == null || c.group() == filter.group())
              .filter(c -> filter.parentCode() == null || filter.parentCode().equals(c.parentCode()))
              .filter(c -> filter.status() == null || c.status() == filter.status())
              .filter(
                  c ->
                      text == null
                          || c.code().toLowerCase().contains(text)
                          || ColorName.of(c.name()).key().contains(text))
              .toList();
      return InMemoryPorts.page(found, page, size);
    }

    @Override
    public List<Color> findChildren(String code) {
      return colors.stream().filter(c -> code.equals(c.parentCode())).toList();
    }

    @Override
    public Color save(Color color) {
      colors.add(color);
      return color;
    }

    @Override
    public boolean existsActiveName(String nameKey) {
      return colors.stream()
          .anyMatch(c -> c.status() == RecordStatus.ACTIVE && ColorName.of(c.name()).key().equals(nameKey));
    }
  }

  static final class Numbers implements RequestNumberGeneratorPort {
    long next = 1;

    @Override
    public long nextNumber() {
      return next++;
    }
  }

  static final class Codes implements ColorCodeGeneratorPort {
    int next = 1;

    @Override
    public String nextCode() {
      return "COL-%06d".formatted(next++);
    }
  }

  static <T> ResultPage<T> page(List<T> all, int page, int size) {
    int from = Math.min(page * size, all.size());
    return new ResultPage<>(all.subList(from, Math.min(from + size, all.size())), page, size, all.size());
  }
}
