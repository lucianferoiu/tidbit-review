package io.lucian.tidbit.svc;

import io.lucian.tidbit.dto.TidbitDto;
import io.lucian.tidbit.entity.Tidbit;
import io.lucian.tidbit.repo.TidbitRepository;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional
public class TidbitService {

  private final TidbitRepository repository;

  public TidbitService(TidbitRepository repository) {
    this.repository = repository;
  }

  public TidbitDto create(@Valid TidbitDto data) {
    Tidbit tidbit = new Tidbit(data.content(), data.trust());
    copyEditableFields(data, tidbit);
    return TidbitDto.from(repository.save(tidbit));
  }

  @Transactional(readOnly = true)
  public Optional<TidbitDto> findById(Long id) {
    return repository.findById(id).map(TidbitDto::from);
  }

  public TidbitDto update(Long id, @Valid TidbitDto data) {
    Tidbit tidbit = repository.findById(id).orElseThrow(() -> new TidbitNotFoundException(id));
    copyEditableFields(data, tidbit);
    return TidbitDto.from(tidbit);
  }

  /** Does nothing if the tidbit does not exist. */
  public void delete(Long id) {
    repository.deleteById(id);
  }

  private static void copyEditableFields(TidbitDto data, Tidbit tidbit) {
    tidbit.setContent(data.content());
    tidbit.setDetails(data.details());
    tidbit.setSource(data.source());
    tidbit.setTrust(data.trust());
    tidbit.setAiGenerated(data.aiGenerated());
  }
}
