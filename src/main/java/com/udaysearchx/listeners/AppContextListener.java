package com.udaysearchx.listeners;

import com.udaysearchx.config.DBConnectionPool;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AppContextListener — Bootstraps and tears down application-wide resources.
 *
 * Lifecycle:
 *   contextInitialized → init DB connection pool
 *   contextDestroyed   → shutdown DB connection pool
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("═══════════════════════════════════════");
        log.info("  UDAY SearchX — Application Starting  ");
        log.info("═══════════════════════════════════════");

        try {
            DBConnectionPool.init();
            log.info("✔ Database connection pool ready.");
        } catch (Exception e) {
            log.error("✘ Failed to initialise database pool — application may be unstable.", e);
            // Propagate so Tomcat refuses to deploy a broken app
            throw new RuntimeException("Startup failed: DB pool init error", e);
        }

        log.info("✔ UDAY SearchX started successfully.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("UDAY SearchX — Shutting down...");
        DBConnectionPool.shutdown();
        log.info("✔ Shutdown complete.");
    }
}
