package com.africinvest.erp.dto.ai.reporting;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class SaveReportRequestDto {

    @NotBlank
    private String title;

    private String subject;

    private String templateId;

    @NotBlank
    private String html;
}
