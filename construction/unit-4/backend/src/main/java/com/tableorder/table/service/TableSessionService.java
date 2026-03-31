package com.tableorder.table.service;

import com.tableorder.table.model.SessionStatus;
import com.tableorder.table.model.TableSession;
import com.tableorder.table.repository.TableSessionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class TableSessionService {

    private final TableSessionRepository sessionRepository;

    public TableSessionService(TableSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public TableSession createSession(String storeId, Integer tableNumber) {
        String now = Instant.now().toString();
        TableSession session = new TableSession();
        session.setSessionId("session-" + UUID.randomUUID().toString().substring(0, 8));
        session.setStoreId(storeId);
        session.setTableNumber(tableNumber);
        session.setStartTime(now);
        session.setStatus(SessionStatus.ACTIVE.name());
        session.setCreatedAt(now);
        sessionRepository.save(session);
        return session;
    }

    public void completeSession(String sessionId) {
        Optional<TableSession> sessionOpt = sessionRepository.findBySessionId(sessionId);
        if (sessionOpt.isEmpty()) {
            throw new IllegalArgumentException("세션을 찾을 수 없습니다: " + sessionId);
        }
        TableSession session = sessionOpt.get();
        session.setEndTime(Instant.now().toString());
        session.setStatus(SessionStatus.COMPLETED.name());
        sessionRepository.update(session);
    }

    public Optional<TableSession> getActiveSession(String sessionId) {
        return sessionRepository.findBySessionId(sessionId)
                .filter(s -> SessionStatus.ACTIVE.name().equals(s.getStatus()));
    }
}
