package com.udaysearchx.listeners;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SessionListener — Tracks HTTP session creation and destruction.
 * Useful for monitoring concurrent active users and audit purposes.
 */
@WebListener
public class SessionListener implements HttpSessionListener {

    private static final Logger log = LoggerFactory.getLogger(SessionListener.class);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // Set session timeout to 30 minutes
        se.getSession().setMaxInactiveInterval(30 * 60);
        log.debug("Session created: {}", se.getSession().getId());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        log.debug("Session destroyed: {}", se.getSession().getId());
    }
}
