package com.udaysearchx.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnectionPool — HikariCP singleton data source for MySQL 8.
 * Initialised once at application startup via AppContextListener.
 * All JDBC callers obtain connections via getConnection() and must
 * close() them (try-with-resources) to return them to the pool.
 */
public final class DBConnectionPool {

    private static final Logger log = LoggerFactory.getLogger(DBConnectionPool.class);

    private static HikariDataSource dataSource;

    private DBConnectionPool() {}

    /**
     * Loads configuration from application.properties and initialises
     * the HikariCP pool. Called exactly once from AppContextListener.
     */
    public static synchronized void init() {
        if (dataSource != null && !dataSource.isClosed()) {
            log.warn("DBConnectionPool.init() called more than once — skipping.");
            return;
        }

        Properties props = loadProperties();

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("db.password"));

        config.setMaximumPoolSize(
            Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "20")));
        config.setMinimumIdle(
            Integer.parseInt(props.getProperty("db.pool.minimumIdle", "5")));
        config.setConnectionTimeout(
            Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        config.setIdleTimeout(
            Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
        config.setMaxLifetime(
            Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
        config.setPoolName(props.getProperty("db.pool.poolName", "UdaySearchXPool"));

        // MySQL-specific recommendations
        config.addDataSourceProperty("cachePrepStmts",          "true");
        config.addDataSourceProperty("prepStmtCacheSize",        "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit",    "2048");
        config.addDataSourceProperty("useServerPrepStmts",       "true");
        config.addDataSourceProperty("useLocalSessionState",      "true");
        config.addDataSourceProperty("rewriteBatchedStatements",  "true");
        config.addDataSourceProperty("cacheResultSetMetadata",    "true");
        config.addDataSourceProperty("cacheServerConfiguration",  "true");
        config.addDataSourceProperty("elideSetAutoCommits",       "true");
        config.addDataSourceProperty("maintainTimeStats",         "false");

        dataSource = new HikariDataSource(config);
        log.info("HikariCP pool '{}' initialised — maxPoolSize={}",
                 config.getPoolName(), config.getMaximumPoolSize());
    }

    /**
     * Returns a live Connection from the pool.
     * ALWAYS call inside try-with-resources to guarantee return to pool.
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new IllegalStateException(
                "DBConnectionPool is not initialised. Check AppContextListener.");
        }
        return dataSource.getConnection();
    }

    /**
     * Shuts down the pool gracefully.
     * Called from AppContextListener.contextDestroyed().
     */
    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("HikariCP pool shut down.");
        }
    }

    // ── Private ──────────────────────────────────────────────────

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = DBConnectionPool.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (is == null) {
                throw new IllegalStateException(
                    "application.properties not found on classpath.");
            }
            props.load(is);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load application.properties", e);
        }
        return props;
    }
}
