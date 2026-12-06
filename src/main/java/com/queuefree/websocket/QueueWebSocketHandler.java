package com.queuefree.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.queuefree.dto.response.TokenResponse;
import com.queuefree.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class QueueWebSocketHandler extends TextWebSocketHandler {

    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    @Value("${queue.token-push-interval-ms:30000}")
    private long pushIntervalMs;

    // bookingId → {session, scheduledFuture}
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String bookingId = extractBookingId(session);
        if (bookingId == null) {
            closeQuietly(session, CloseStatus.BAD_DATA);
            return;
        }

        sessions.put(bookingId, session);

        // Push immediately on connect, then every 30s
        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(
                () -> pushUpdate(bookingId, session),
                0,
                pushIntervalMs,
                TimeUnit.MILLISECONDS
        );
        tasks.put(bookingId, task);
        log.info("WS connected for booking: {}", bookingId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String bookingId = extractBookingId(session);
        if (bookingId != null) {
            sessions.remove(bookingId);
            ScheduledFuture<?> task = tasks.remove(bookingId);
            if (task != null) task.cancel(false);
        }
        log.info("WS closed for booking: {} status: {}", bookingId, status);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Client can send "ping" to keep alive; nothing else expected
    }

    private void pushUpdate(String bookingId, WebSocketSession session) {
        if (!session.isOpen()) return;
        try {
            TokenResponse status = tokenService.getLiveStatus(UUID.fromString(bookingId));
            String json = objectMapper.writeValueAsString(status);
            session.sendMessage(new TextMessage(json));
        } catch (Exception e) {
            log.warn("Failed to push update for booking {}: {}", bookingId, e.getMessage());
        }
    }

    private String extractBookingId(WebSocketSession session) {
        // URI pattern: /ws/queue/{bookingId}
        String path = session.getUri() != null ? session.getUri().getPath() : null;
        if (path == null) return null;
        String[] parts = path.split("/");
        return parts.length > 0 ? parts[parts.length - 1] : null;
    }

    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        try { session.close(status); } catch (IOException ignored) {}
    }
}
