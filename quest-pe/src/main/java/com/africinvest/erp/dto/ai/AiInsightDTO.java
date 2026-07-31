package com.africinvest.erp.dto.ai;

import com.africinvest.erp.enumerations.Language;
import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object representing an AI-generated insight.
 * <p>
 * This DTO is used to expose AI analysis results to clients without
 * exposing internal persistence entities.
 * It contains the generated content, its creation timestamp,
 * and the language of the analysis.
 * </p>
 */
@Data
public class AiInsightDTO {

    private Long id;
    private String analysisContent;
    private Date lastAnalysisDate;
    private Language language;

}
