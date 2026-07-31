package com.africinvest.erp.dto.ai.reporting;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportEditResponseDto {
    /** "HTML" when the edit was applied; "MESSAGE" when Claude needs clarification. */
    private String kind;
    private String html;
    private String message;
}
