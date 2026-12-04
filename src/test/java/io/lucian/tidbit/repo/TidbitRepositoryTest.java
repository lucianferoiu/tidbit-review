package io.lucian.tidbit.repo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.lucian.tidbit.TestcontainersConfiguration;
import io.lucian.tidbit.entity.Tidbit;
import io.lucian.tidbit.entity.Trust;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TidbitRepositoryTest {

  @Autowired
  private TidbitRepository repository;

  @Autowired
  private TestEntityManager em;

  @Test
  void savesAndLoadsAllFields() {
    Tidbit tidbit = new Tidbit("Honey never spoils.", Trust.SECONDARY);
    tidbit.setDetails("Edible honey was found in Egyptian tombs.");
    tidbit.setSource("https://example.com/honey");
    tidbit.setAiGenerated(true);
    tidbit.setScore(7);

    Long id = repository.saveAndFlush(tidbit).getId();
    em.clear();
    Tidbit loaded = repository.findById(id).orElseThrow();

    assertThat(loaded.getContent()).isEqualTo("Honey never spoils.");
    assertThat(loaded.getDetails()).isEqualTo("Edible honey was found in Egyptian tombs.");
    assertThat(loaded.getSource()).isEqualTo("https://example.com/honey");
    assertThat(loaded.isAiGenerated()).isTrue();
    assertThat(loaded.getTrust()).isEqualTo(Trust.SECONDARY);
    assertThat(loaded.getScore()).isEqualTo(7);
  }

  @Test
  void setsDefaultsAndTimestamps() {
    Tidbit saved = repository.saveAndFlush(new Tidbit("Octopuses have three hearts.", Trust.PRIMARY));

    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getDetails()).isNull();
    assertThat(saved.getSource()).isNull();
    assertThat(saved.isAiGenerated()).isFalse();
    assertThat(saved.getScore()).isZero();
    assertThat(saved.getCreatedAt()).isNotNull();
    assertThat(saved.getUpdatedAt()).isNotNull();
  }

  @Test
  void acceptsContentOf500Emojis() {
    String content = "😀".repeat(500);

    Tidbit saved = repository.saveAndFlush(new Tidbit(content, Trust.OTHER));

    assertThat(saved.getContent()).isEqualTo(content);
  }

  @Test
  void acceptsDetailsOf2000Characters() {
    Tidbit tidbit = new Tidbit("Some fact.", Trust.OTHER);
    tidbit.setDetails("a".repeat(2000));

    assertThat(repository.saveAndFlush(tidbit).getDetails()).hasSize(2000);
  }

  @Test
  void rejectsBlankContent() {
    assertInvalid(new Tidbit("   ", Trust.OTHER));
  }

  @Test
  void rejectsMissingTrust() {
    assertInvalid(new Tidbit("Some fact.", null));
  }

  @Test
  void rejectsContentOver500Characters() {
    assertInvalid(new Tidbit("a".repeat(501), Trust.OTHER));
  }

  @Test
  void rejectsDetailsOver2000Characters() {
    Tidbit tidbit = new Tidbit("Some fact.", Trust.OTHER);
    tidbit.setDetails("a".repeat(2001));
    assertInvalid(tidbit);
  }

  @Test
  void rejectsMalformedSource() {
    Tidbit tidbit = new Tidbit("Some fact.", Trust.OTHER);
    tidbit.setSource("not a url");
    assertInvalid(tidbit);
  }

  @Test
  void rejectsNonHttpSource() {
    Tidbit tidbit = new Tidbit("Some fact.", Trust.OTHER);
    tidbit.setSource("javascript:alert(1)");
    assertInvalid(tidbit);
  }

  @Test
  void databaseRejectsUnknownTrust() {
    // native SQL skips Bean Validation, so only the migration's CHECK constraint can reject it
    var insert = em.getEntityManager().createNativeQuery("""
        INSERT INTO tidbit (content, ai_generated, trust, score, created_at, updated_at)
        VALUES ('Some fact.', false, 'BOGUS', 0, now(), now())
        """);

    var error = assertThrows(org.hibernate.exception.ConstraintViolationException.class, insert::executeUpdate);
    assertThat(error.getConstraintName()).isEqualTo("tidbit_trust_check");
  }

  private void assertInvalid(Tidbit tidbit) {
    assertThrows(ConstraintViolationException.class, () -> repository.saveAndFlush(tidbit));
  }
}
