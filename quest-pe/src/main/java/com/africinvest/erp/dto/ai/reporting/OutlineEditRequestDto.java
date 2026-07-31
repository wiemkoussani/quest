package com.africinvest.erp.dto.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OutlineEditRequestDto {

    @NotBlank
    private String prompt;

    @Valid
    private OutlineDto currentOutline;
}
