package com.africinvest.erp.dto.ai.reporting;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class GenerateReportResponseDto {
    
    private String html;
    private String templateId;
    private String reportTitle;
    private Long reportId;
}
