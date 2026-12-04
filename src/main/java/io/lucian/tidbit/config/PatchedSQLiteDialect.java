package io.lucian.tidbit.config;

import org.hibernate.community.dialect.SQLiteDialect;
import org.hibernate.community.dialect.identity.SQLiteIdentityColumnSupport;
import org.hibernate.dialect.identity.IdentityColumnSupport;

/**
 * Works around a Hibernate 7.4 DDL bug: the identity type ("integer") is skipped when the
 * create-table statement already contains that word (e.g. from another integer column), which
 * leaves the id column untyped, so SQLite stores NULL ids. Hibernate lowercases the statement but
 * not the identity string before comparing, so the uppercase "INTEGER" is always appended.
 */
public class PatchedSQLiteDialect extends SQLiteDialect {

  private static final IdentityColumnSupport IDENTITY_COLUMN_SUPPORT = new SQLiteIdentityColumnSupport() {
    @Override
    public String getIdentityColumnString(int type) {
      return "INTEGER";
    }
  };

  @Override
  public IdentityColumnSupport getIdentityColumnSupport() {
    return IDENTITY_COLUMN_SUPPORT;
  }
}
