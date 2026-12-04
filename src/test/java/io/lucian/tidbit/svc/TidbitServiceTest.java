package io.lucian.tidbit.svc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.lucian.tidbit.TestcontainersConfiguration;
import io.lucian.tidbit.dto.TidbitDto;
import io.lucian.tidbit.entity.Trust;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(ValidationAutoConfiguration.class)
@Import({TestcontainersConfiguration.class, TidbitService.class})
class TidbitServiceTest {

  @Autowired
  private TidbitService service;

  @Autowired
  private TestEntityManager em;

  @Test
  void createsTidbit() {
    TidbitDto created = service.create(input("Bananas are berries.", "Botanically speaking.",
        "https://example.com/bananas", Trust.PRIMARY, false));
    em.flush();
    em.clear();

    TidbitDto found = service.findById(created.id()).orElseThrow();
    assertThat(found.content()).isEqualTo("Bananas are berries.");
    assertThat(found.details()).isEqualTo("Botanically speaking.");
    assertThat(found.source()).isEqualTo("https://example.com/bananas");
    assertThat(found.trust()).isEqualTo(Trust.PRIMARY);
    assertThat(found.aiGenerated()).isFalse();
    assertThat(found.score()).isZero();
    assertThat(found.createdAt()).isNotNull();
    assertThat(found.updatedAt()).isNotNull();
  }

  @Test
  void createIgnoresIdScoreAndTimestampsFromInput() {
    TidbitDto input = new TidbitDto(999L, "Some fact.", null, null, Trust.OTHER, false, 42, null, null);

    TidbitDto created = service.create(input);

    assertThat(created.id()).isNotEqualTo(999L);
    assertThat(created.score()).isZero();
  }

  @Test
  void createRejectsInvalidInput() {
    assertThrows(ConstraintViolationException.class,
        () -> service.create(input(" ", null, null, Trust.OTHER, false)));
  }

  @Test
  void findByIdReturnsEmptyForUnknownId() {
    assertThat(service.findById(-1L)).isEmpty();
  }

  @Test
  void updatesAllEditableFields() {
    Long id = service.create(input("Old content.", null, null, Trust.OTHER, false)).id();

    service.update(id, input("New content.", "New details.", "https://example.com/new",
        Trust.AI_GENERATED, true));
    em.flush();
    em.clear();

    TidbitDto updated = service.findById(id).orElseThrow();
    assertThat(updated.content()).isEqualTo("New content.");
    assertThat(updated.details()).isEqualTo("New details.");
    assertThat(updated.source()).isEqualTo("https://example.com/new");
    assertThat(updated.trust()).isEqualTo(Trust.AI_GENERATED);
    assertThat(updated.aiGenerated()).isTrue();
  }

  @Test
  void updateRejectsInvalidInput() {
    Long id = service.create(input("Some fact.", null, null, Trust.OTHER, false)).id();

    assertThrows(ConstraintViolationException.class,
        () -> service.update(id, input("Some fact.", null, "javascript:alert(1)", Trust.OTHER, false)));
  }

  @Test
  void updateThrowsForUnknownId() {
    assertThrows(TidbitNotFoundException.class,
        () -> service.update(-1L, input("Content.", null, null, Trust.OTHER, false)));
  }

  @Test
  void deletesTidbit() {
    Long id = service.create(input("Short-lived fact.", null, null, Trust.FOLKLORE, false)).id();

    service.delete(id);
    em.flush();
    em.clear();

    assertThat(service.findById(id)).isEmpty();
  }

  private static TidbitDto input(String content, String details, String source, Trust trust,
      boolean aiGenerated) {
    return new TidbitDto(null, content, details, source, trust, aiGenerated, 0, null, null);
  }
}
