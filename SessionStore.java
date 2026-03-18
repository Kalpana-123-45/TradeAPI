package com.tradeapi.util;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionStore {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public Session getOrCreate(String sessionId) {
        if (sessionId != null && sessions.containsKey(sessionId)) {
            return sessions.get(sessionId);
        }
        return createSession();
    }

    public Session createSession() {
        String id = UUID.randomUUID().toString();
        Session session = new Session(id);
        sessions.put(id, session);
        return session;
    }

    public int getActiveSessionCount() {
        return sessions.size();
    }

    // ── Inner class ────────────────────────────────────────────────────────────
    @Getter
    public static class Session {
        private final String sessionId;
        private final Instant createdAt;
        private Instant lastActive;
        private int requestsMade;
        private final List<Map<String, String>> requestLog = new ArrayList<>();

        public Session(String sessionId) {
            this.sessionId = sessionId;
            this.createdAt = Instant.now();
            this.lastActive = Instant.now();
        }

        public synchronized void recordRequest(String sector) {
            requestsMade++;
            lastActive = Instant.now();
            requestLog.add(Map.of("sector", sector, "timestamp", lastActive.toString()));
        }
    }
}
