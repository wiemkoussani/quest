package com.africinvest.erp.dto.ai.reporting;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReportEditRequestDto {

    @NotBlank
    private String prompt;

    @NotBlank
    private String currentHtml;
}
