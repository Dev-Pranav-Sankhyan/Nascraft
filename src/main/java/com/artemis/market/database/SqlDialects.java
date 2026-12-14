package com.artemis.market.database;

import com.artemis.market.database.sqlite.SqliteDialect;

public final class SqlDialects {

    private static volatile SqlDialect current = new SqliteDialect();

    private SqlDialects() {}

    public static SqlDialect current() { return current; }

    public static void set(SqlDialect dialect) { current = dialect; }
}
