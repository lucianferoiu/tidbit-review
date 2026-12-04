package io.lucian.tidbit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.CodePointLength;
import org.hibernate.validator.constraints.URL;

/** A piece of text communicating an interesting idea, concept or fact. */
@Entity
@Table(name = "tidbit")
public class Tidbit {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @CodePointLength(max = 500)
  @Column(nullable = false, length = 500)
  private String content;

  @CodePointLength(max = 2000)
  @Column(length = 2000)
  private String details;

  /** Optional link to where the tidbit comes from; only http(s), so it is safe to render as a link. */
  @URL
  @Pattern(regexp = "^https?://.*")
  @Size(max = 2048)
  @Column(length = 2048)
  private String source;

  @Column(nullable = false)
  private boolean aiGenerated;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Trust trust;

  @Column(nullable = false)
  private int score;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private Instant updatedAt;

  protected Tidbit() {
    // for JPA
  }

  public Tidbit(String content, Trust trust) {
    this.content = content;
    this.trust = trust;
  }

  public Long getId() {
    return id;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public String getDetails() {
    return details;
  }

  public void setDetails(String details) {
    this.details = details;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public boolean isAiGenerated() {
    return aiGenerated;
  }

  public void setAiGenerated(boolean aiGenerated) {
    this.aiGenerated = aiGenerated;
  }

  public Trust getTrust() {
    return trust;
  }

  public void setTrust(Trust trust) {
    this.trust = trust;
  }

  public int getScore() {
    return score;
  }

  public void setScore(int score) {
    this.score = score;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
