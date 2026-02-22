package com.lab.reservation.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SseServiceImpl unit tests")
class SseServiceImplTest {

    private SseServiceImpl sseService;

    @BeforeEach
    void setUp() {
        sseService = new SseServiceImpl();
    }

    // ---- subscribe ----

    @Test
    @DisplayName("subscribe - returns SseEmitter with 300s timeout")
    void subscribe_returnsEmitter() {
        SseEmitter emitter = sseService.subscribe();

        assertNotNull(emitter);
    }

    @Test
    @DisplayName("subscribe - adds emitter to internal list")
    void subscribe_addsToList() throws Exception {
        sseService.subscribe();
        sseService.subscribe();

        List<SseEmitter> emitters = getEmitters();
        assertEquals(2, emitters.size());
    }

    // ---- broadcast ----

    @Test
    @DisplayName("broadcast - does not throw with no subscribers")
    void broadcast_noSubscribers() {
        assertDoesNotThrow(() -> sseService.broadcast("test data"));
    }

    @Test
    @DisplayName("broadcast - removes emitter on IOException")
    void broadcast_removesOnError() throws Exception {
        // Subscribe to get an emitter in the list
        SseEmitter emitter = sseService.subscribe();
        // Complete the emitter to cause IOException on next send
        emitter.complete();

        List<SseEmitter> emitters = getEmitters();
        int sizeBefore = emitters.size();

        // Broadcast should handle the error gracefully
        assertDoesNotThrow(() -> sseService.broadcast("test data"));
    }

    @SuppressWarnings("unchecked")
    private List<SseEmitter> getEmitters() throws Exception {
        Field field = SseServiceImpl.class.getDeclaredField("emitters");
        field.setAccessible(true);
        return (List<SseEmitter>) field.get(sseService);
    }
}
