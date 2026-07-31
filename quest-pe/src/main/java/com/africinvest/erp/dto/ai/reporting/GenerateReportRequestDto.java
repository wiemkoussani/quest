package com.africinvest.erp.dto.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class GenerateReportRequestDto {
    
    private OutlineDto outline;
    private String templateId;
    private String reportTitle;
    private String subject;
}
