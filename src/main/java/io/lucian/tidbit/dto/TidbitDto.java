package io.lucian.tidbit.dto;

import io.lucian.tidbit.entity.Tidbit;
import io.lucian.tidbit.entity.Trust;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.hibernate.validator.constraints.CodePointLength;
import org.hibernate.validator.constraints.URL;

/**
 * Tidbit data passed to and from the service layer. As input, only the editable fields are used;
 * id, score and timestamps are ignored.
 */
public record TidbitDto(
    Long id,
    @NotBlank @CodePointLength(max = 500) String content,
    @CodePointLength(max = 2000) String details,
    @URL @Pattern(regexp = "^https?://.*") @Size(max = 2048) String source,
    @NotNull Trust trust,
    boolean aiGenerated,
    int score,
    Instant createdAt,
    Instant updatedAt) {

  public static TidbitDto from(Tidbit tidbit) {
    return new TidbitDto(
        tidbit.getId(),
        tidbit.getContent(),
        tidbit.getDetails(),
        tidbit.getSource(),
        tidbit.getTrust(),
        tidbit.isAiGenerated(),
        tidbit.getScore(),
        tidbit.getCreatedAt(),
        tidbit.getUpdatedAt());
  }
}
