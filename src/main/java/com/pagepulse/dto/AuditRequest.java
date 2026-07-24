package com.pagepulse.dto;

import com.pagepulse.validator.ValidUrl;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditRequest {
    @ValidUrl
    private String url;
}
