package io.lucian.tidbit.svc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.lucian.tidbit.entity.Tidbit;
import io.lucian.tidbit.entity.Trust;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TidbitService.class)
class TidbitServiceTest {

  @Autowired
  private TidbitService service;

  @Autowired
  private TestEntityManager em;

  @Test
  void createsTidbitWithZeroScore() {
    Tidbit created = service.create("Bananas are berries.", "Botanically speaking.",
        "https://example.com/bananas", Trust.PRIMARY, false);
    em.flush();
    em.clear();

    Tidbit found = service.findById(created.getId()).orElseThrow();
    assertThat(found.getContent()).isEqualTo("Bananas are berries.");
    assertThat(found.getDetails()).isEqualTo("Botanically speaking.");
    assertThat(found.getSource()).isEqualTo("https://example.com/bananas");
    assertThat(found.getTrust()).isEqualTo(Trust.PRIMARY);
    assertThat(found.isAiGenerated()).isFalse();
    assertThat(found.getScore()).isZero();
  }

  @Test
  void createRejectsInvalidInput() {
    assertThrows(ConstraintViolationException.class,
        () -> service.create(" ", null, null, Trust.OTHER, false));
  }

  @Test
  void findByIdReturnsEmptyForUnknownId() {
    assertThat(service.findById(-1L)).isEmpty();
  }

  @Test
  void updatesAllEditableFields() {
    Long id = service.create("Old content.", null, null, Trust.OTHER, false).getId();

    service.update(id, "New content.", "New details.", "https://example.com/new",
        Trust.AI_GENERATED, true);
    em.flush();
    em.clear();

    Tidbit updated = service.findById(id).orElseThrow();
    assertThat(updated.getContent()).isEqualTo("New content.");
    assertThat(updated.getDetails()).isEqualTo("New details.");
    assertThat(updated.getSource()).isEqualTo("https://example.com/new");
    assertThat(updated.getTrust()).isEqualTo(Trust.AI_GENERATED);
    assertThat(updated.isAiGenerated()).isTrue();
  }

  @Test
  void updateThrowsForUnknownId() {
    assertThrows(TidbitNotFoundException.class,
        () -> service.update(-1L, "Content.", null, null, Trust.OTHER, false));
  }

  @Test
  void deletesTidbit() {
    Long id = service.create("Short-lived fact.", null, null, Trust.FOLKLORE, false).getId();

    service.delete(id);
    em.flush();
    em.clear();

    assertThat(service.findById(id)).isEmpty();
  }
}
