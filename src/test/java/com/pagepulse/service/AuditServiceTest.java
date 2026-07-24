package com.pagepulse.service;

import com.pagepulse.dto.AuditData;
import com.pagepulse.exception.AuditTimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import org.springframework.test.util.ReflectionTestUtils;
import java.net.http.HttpHeaders;
import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private HttpClient httpClient;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private AuditService auditService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(auditService, "requestTimeout", 5000L);
    }

    @Test
    void testAuditUrlSuccess() throws Exception {
        when(cacheManager.getCache("audits")).thenReturn(null);

        HttpHeaders headers = HttpHeaders.of(Map.of("Content-Type", List.of("text/html")), (s1, s2) -> true);
        when(httpResponse.headers()).thenReturn(headers);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("<html><head><title>Test</title></head><body></body></html>");
        
        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenReturn(httpResponse);

        AuditData data = auditService.auditUrl("https://example.com");

        assertNotNull(data);
        assertEquals(200, data.getStatusCode());
        assertEquals("Test", data.getTitle());
        assertTrue(data.isHttps());
        assertFalse(data.isCached());
    }

    @Test
    void testAuditUrlTimeout() throws Exception {
        when(cacheManager.getCache("audits")).thenReturn(null);
        
        when(httpClient.send(any(HttpRequest.class), eq(HttpResponse.BodyHandlers.ofString())))
                .thenThrow(new HttpTimeoutException("Timeout"));

        assertThrows(AuditTimeoutException.class, () -> {
            auditService.auditUrl("https://example.com");
        });
    }
}
