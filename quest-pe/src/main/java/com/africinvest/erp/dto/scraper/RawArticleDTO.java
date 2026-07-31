package com.africinvest.erp.dto.scraper;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Intermediate DTO: raw article data from scrapers before enrichment and persistence.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawArticleDTO {

    private String title;
    private String url;
    private String source;
    private LocalDateTime publishedAt;
    private String summary;
    private String rawContent;

    /** Keywords that triggered this scrape. */
    private List<String> keywords;

    /** Populated by the scoring step. */
    private Float relevanceScore;

    /**
     * Number of independent credible sources confirming this event.
     * 0 = unverified single source.
     */
    @Builder.Default
    private int verificationCount = 0;

    /**
     * Theme type: STRATEGY, EARNINGS, RESEARCH, OPINION, MARKET_DATA, OTHER.
     * Populated by ThemesEnum. Used to populate themes column in DB.
     */
    private String signalType;
}
