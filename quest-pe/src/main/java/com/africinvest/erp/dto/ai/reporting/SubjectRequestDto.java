package com.africinvest.erp.dto.ai.reporting;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubjectRequestDto {

    @NotBlank
    private String subject;
}
