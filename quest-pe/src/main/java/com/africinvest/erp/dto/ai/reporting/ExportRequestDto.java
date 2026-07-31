package com.africinvest.erp.dto.ai.reporting;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExportRequestDto {

    @NotBlank
    private String html;

    private String filename;

    public String effectiveFilename() {
        return (filename != null && !filename.isBlank()) ? filename : "report";
    }
}
