package com.artemis.market.database;

import com.artemis.market.ArtemisMarket;
import com.artemis.market.config.Config;
import com.artemis.market.database.mysql.MySQL;
import com.artemis.market.database.mysql.MysqlDialect;
import com.artemis.market.database.sqlite.SqliteDatabase;
import com.artemis.market.database.sqlite.SqliteDialect;

public class DatabaseManager {


    private final DatabaseType databaseType;

    private Database database;

    private static DatabaseManager instance;

    public static DatabaseManager get() { return instance == null ? instance = new DatabaseManager() : instance; }

    public DatabaseManager() {

        databaseType = Config.getInstance().getDatabaseType();

        if (databaseType == null)
            throw new IllegalArgumentException("Database type not recognized!");

        switch (databaseType) {

            case SQLITE:
                SqlDialects.set(new SqliteDialect());
                database = new SqliteDatabase(ArtemisMarket.getInstance().getDataFolder()); break;

            case MYSQL:
                SqlDialects.set(new MysqlDialect());
                database = new MySQL(
                        Config.getInstance().getHost(),
                        Config.getInstance().getPort(),
                        Config.getInstance().getDatabase(),
                        Config.getInstance().getUser(),
                        Config.getInstance().getPassword()
                );
                break;

            case REDIS:
                database = new Redis(
                        Config.getInstance().getHost(),
                        Config.getInstance().getPort(),
                        Config.getInstance().getPassword()
                ); break;
        }

        database.connect();
    }

    public Database getDatabase() {
        return database;
    }

}
