package ca.tarch.test.service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleAny_returns500AndErrorBody() {
        RuntimeException ex = new RuntimeException("test message");
        ResponseEntity<Map<String, String>> r = handler.handleAny(ex);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        assertNotNull(r.getBody());
        assertEquals("RuntimeException", r.getBody().get("error"));
        assertEquals("test message", r.getBody().get("message"));
    }

    @Test
    void handleAny_nullMessage_usesUnknownError() {
        ResponseEntity<Map<String, String>> r = handler.handleAny(new NullPointerException());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        assertNotNull(r.getBody().get("message"));
    }
}
