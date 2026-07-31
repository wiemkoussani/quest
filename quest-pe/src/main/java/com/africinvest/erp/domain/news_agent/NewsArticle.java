package com.africinvest.erp.domain.news_agent;

import com.africinvest.erp.domain.company.Company;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Persisted news article. One row per unique article (deduplication enforced via url_hash).
 */
@Entity
@Table(
    name = "news_articles",
    indexes = {
        @Index(name = "idx_source",           columnList = "source"),
        @Index(name = "idx_published",        columnList = "published_at"),
        @Index(name = "idx_relevance",        columnList = "relevance_score")
    }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500, nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String url;

    /** SHA-256 of the normalised URL — primary dedup key. */
    @Column(name = "url_hash", length = 64, nullable = false, unique = true)
    private String urlHash;

    @Column(length = 100, nullable = false)
    private String source;

    @Column(name = "published_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime publishedAt;

    @Column(name = "raw_content", columnDefinition = "LONGTEXT")
    private String rawContent;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "relevance_score", nullable = false)
    @Builder.Default
    private Float relevanceScore = 0.0f;

    /** To be Filled by LLM enrichment pipeline */
    private Float sentiment;

    /** JSON array: ["theme1","theme2"] — to be filled by LLM enrichment. */
    @Column(columnDefinition = "JSON")
    private String themes;

    /** JSON array of entity objects — filled by LLM enrichment. */
    @Column(name = "key_entities", columnDefinition = "JSON")
    private String keyEntities;

    /** JSON array of company names this article was tagged with. */
    @Column(name = "company_tags", columnDefinition = "JSON")
    private String companyTags;

    /** JSON array of alternative URLs that covered the same story. */

    /**
     * ManyToOne relationship to the Company this article belongs to.
     * Nullable — existing articles scraped before this column existed have no FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = true)
    private Company company;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


    @PrePersist
    protected void onCreate() {
        createdAt  = LocalDateTime.now();
    }

}
