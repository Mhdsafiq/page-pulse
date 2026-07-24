package com.pagepulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditData {
    private String url;
    private int statusCode;
    private long responseTime;
    private String title;
    private String contentType;
    private String pageSize;
    private boolean https;
    private Map<String, String> headers;
    private boolean cached;
}
