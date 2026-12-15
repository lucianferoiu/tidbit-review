package io.lucian.tidbit;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Aborts before Flyway runs if the tests point at any database other than tidbit_tst
 * (e.g. an environment variable overriding the test properties).
 */
public class TestDatabaseGuard implements ApplicationContextInitializer<ConfigurableApplicationContext> {

  @Override
  public void initialize(ConfigurableApplicationContext context) {
    String url = context.getEnvironment().getProperty("spring.datasource.url", "");
    if (!url.endsWith("/tidbit_tst")) {
      throw new IllegalStateException("Tests must run on the tidbit_tst database, but the datasource URL is: " + url);
    }
  }
}
