package com.pagepulse.service;

import com.pagepulse.dto.AuditData;
import com.pagepulse.exception.AuditTimeoutException;
import com.pagepulse.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final HttpClient httpClient;
    private final CacheManager cacheManager;
    private final Semaphore concurrentRequests = new Semaphore(20);

    @Value("${http.client.timeout:5000}")
    private long requestTimeout;

    public AuditData auditUrl(String url) throws IOException, InterruptedException {
        Cache cache = cacheManager.getCache("audits");
        
        if (cache != null) {
            AuditData cachedData = cache.get(url, AuditData.class);
            if (cachedData != null) {
                // Create a copy to avoid mutating the cached object
                AuditData response = copyAuditData(cachedData);
                response.setCached(true);
                return response;
            }
        }

        if (!concurrentRequests.tryAcquire()) {
            throw new RateLimitExceededException("Concurrent requests limit exceeded.");
        }

        try {
            AuditData freshData = performAudit(url);
            if (cache != null) {
                cache.put(url, copyAuditData(freshData));
            }
            return freshData;
        } finally {
            concurrentRequests.release();
        }
    }

    private AuditData performAudit(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .timeout(Duration.ofMillis(requestTimeout))
                .build();

        long startTime = System.currentTimeMillis();
        
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            long responseTime = System.currentTimeMillis() - startTime;

            return parseResponse(url, response, responseTime);
        } catch (HttpTimeoutException e) {
            throw new AuditTimeoutException("Target website took too long to respond.");
        }
    }

    private AuditData parseResponse(String url, HttpResponse<String> response, long responseTime) {
        String contentType = response.headers().firstValue("Content-Type").orElse("unknown");
        int statusCode = response.statusCode();
        
        Map<String, String> headersMap = new HashMap<>();
        response.headers().map().forEach((k, v) -> headersMap.put(k, String.join(", ", v)));
        
        String title = "";
        String pageSize = "0 bytes";
        
        String body = response.body();
        if (body != null) {
            pageSize = formatSize(body.getBytes().length);
            if (contentType.contains("text/html")) {
                Document doc = Jsoup.parse(body);
                title = doc.title();
            }
        }

        boolean https = url.toLowerCase().startsWith("https");

        return AuditData.builder()
                .url(url)
                .statusCode(statusCode)
                .responseTime(responseTime)
                .title(title)
                .contentType(contentType)
                .pageSize(pageSize)
                .https(https)
                .headers(headersMap)
                .cached(false)
                .build();
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        int z = (63 - Long.numberOfLeadingZeros(size)) / 10;
        return String.format("%.1f %sB", (double) size / (1L << (z * 10)), " KMGTPE".charAt(z));
    }

    private AuditData copyAuditData(AuditData source) {
        return AuditData.builder()
                .url(source.getUrl())
                .statusCode(source.getStatusCode())
                .responseTime(source.getResponseTime())
                .title(source.getTitle())
                .contentType(source.getContentType())
                .pageSize(source.getPageSize())
                .https(source.isHttps())
                .headers(new HashMap<>(source.getHeaders()))
                .cached(source.isCached())
                .build();
    }
}
