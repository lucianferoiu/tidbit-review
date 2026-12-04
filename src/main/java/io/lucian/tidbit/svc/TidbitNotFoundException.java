package io.lucian.tidbit.svc;

public class TidbitNotFoundException extends RuntimeException {

  public TidbitNotFoundException(Long id) {
    super("Tidbit not found: " + id);
  }
}
