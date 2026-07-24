package com.pagepulse.controller;

import com.pagepulse.dto.AuditData;
import com.pagepulse.dto.AuditRequest;
import com.pagepulse.dto.AuditResponse;
import com.pagepulse.service.AuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @PostMapping("/audit")
    public ResponseEntity<AuditResponse> auditUrl(@Valid @RequestBody AuditRequest request) throws IOException, InterruptedException {
        AuditData data = auditService.auditUrl(request.getUrl());

        AuditResponse response = AuditResponse.builder()
                .success(true)
                .requestId(MDC.get("requestId"))
                .timestamp(Instant.now().toString())
                .data(data)
                .build();

        return ResponseEntity.ok(response);
    }
}
