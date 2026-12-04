package io.lucian.tidbit.svc;

import io.lucian.tidbit.entity.Tidbit;
import io.lucian.tidbit.entity.Trust;
import io.lucian.tidbit.repo.TidbitRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TidbitService {

  private final TidbitRepository repository;

  public TidbitService(TidbitRepository repository) {
    this.repository = repository;
  }

  public Tidbit create(String content, String details, String source, Trust trust, boolean aiGenerated) {
    Tidbit tidbit = new Tidbit(content, trust);
    tidbit.setDetails(details);
    tidbit.setSource(source);
    tidbit.setAiGenerated(aiGenerated);
    return repository.save(tidbit);
  }

  @Transactional(readOnly = true)
  public Optional<Tidbit> findById(Long id) {
    return repository.findById(id);
  }

  public Tidbit update(Long id, String content, String details, String source, Trust trust, boolean aiGenerated) {
    Tidbit tidbit = repository.findById(id).orElseThrow(() -> new TidbitNotFoundException(id));
    tidbit.setContent(content);
    tidbit.setDetails(details);
    tidbit.setSource(source);
    tidbit.setTrust(trust);
    tidbit.setAiGenerated(aiGenerated);
    return tidbit;
  }

  public void delete(Long id) {
    repository.deleteById(id);
  }
}
