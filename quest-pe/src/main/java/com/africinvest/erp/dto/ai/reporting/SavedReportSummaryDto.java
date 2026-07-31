package com.africinvest.erp.dto.ai.reporting;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class SavedReportSummaryDto {

    private Long id;
    private String title;
    private String subject;
    private String templateId;
    // Serialize as an ISO string (overrides the global write-dates-as-timestamps=true) so the
    // frontend can parse it with new Date(...).
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime updatedAt;
}
