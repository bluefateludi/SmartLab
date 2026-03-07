package com.lab.reservation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.reservation.service.impl.NotificationWsServiceImpl;
import com.lab.reservation.vo.NotificationVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@DisplayName("NotificationWsService unit tests")
class NotificationWsServiceTest {

    @Test
    @DisplayName("push - sends message to all sessions for a user")
    void push_sendsMessageToAllSessionsForUser() throws Exception {
        NotificationWsServiceImpl service = new NotificationWsServiceImpl(new ObjectMapper());
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);

        service.register(1L, session1);
        service.register(1L, session2);

        service.push(1L, new NotificationVO());

        verify(session1).sendMessage(any(TextMessage.class));
        verify(session2).sendMessage(any(TextMessage.class));
    }

    @Test
    @DisplayName("push - removes session after send failure")
    void push_failureRemovesSession() throws Exception {
        NotificationWsServiceImpl service = new NotificationWsServiceImpl(new ObjectMapper());
        WebSocketSession session = mock(WebSocketSession.class);
        doThrow(new IOException("send failed")).when(session).sendMessage(any(TextMessage.class));

        service.register(1L, session);

        service.push(1L, new NotificationVO());
        service.push(1L, new NotificationVO());

        verify(session, times(1)).sendMessage(any(TextMessage.class));
    }
}
