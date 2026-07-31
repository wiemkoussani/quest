package com.africinvest.erp.agentic.model.news;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Public-facing article DTO returned by all agentic tool methods.
 * Sentinel fields (sentiment, themes, keyEntities) are null until LLM enrichment completes.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ArticleResultDTO {

    private Long id;
    private String title;
    private String url;
    private String source;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime publishedAt;
    
    private Float relevanceScore;

    /** Null until LLM enrichment (Phase 2). */
    private Float sentiment;

    private String summary;
    private String rawContent;

    /** Null until LLM enrichment (Phase 2). */
    private List<String> themes;

    /** Null until LLM enrichment (Phase 2). */
    private List<String> keyEntities;

    private List<String> companyTags;
}
