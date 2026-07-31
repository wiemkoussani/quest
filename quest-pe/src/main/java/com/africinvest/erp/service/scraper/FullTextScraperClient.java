package com.africinvest.erp.service.scraper;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.dto.scraper.RawArticleDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class FullTextScraperClient {

    private static final int MIN_WORDS = 100;

    /** Ordered list of datetime formatters to try when parsing a raw date string. */
    private static final DateTimeFormatter[] PARSERS = {
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
    };

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public FullTextScraperClient(@Value("${scraper.python.base-url}") String pythonScraperBaseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(300_000);

        this.restClient = RestClient.builder()
                .baseUrl(pythonScraperBaseUrl)
                .requestFactory(factory)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Calls Python /scrape/full — the complete pipeline in one call.
     * Python handles: merge + cluster + scrape.
     * Java just sends RSS metadata and receives enriched articles.
     *
     * Input:  RawArticleDTO — raw RSS articles collected before enrichment.
     * Output: ArticleResultDTO — the enriched result returned by Python, which
     *         flows on to persistence and the frontend.
     */
    public List<ArticleResultDTO> scrapeFullPipeline(
            String company,
            List<RawArticleDTO> rssArticles,
            int daysBack) {

        if (company == null || company.isBlank() || rssArticles == null || rssArticles.isEmpty()) return List.of();

        try {
            // Build RSS article payload for Python
            List<Map<String, String>> articlesPayload = rssArticles.stream()
                .filter(a -> a.getUrl() != null && !a.getUrl().isBlank())
                .map(a -> {
                Map<String, String> item = new HashMap<>();
                item.put("url",          a.getUrl());
                item.put("title",        a.getTitle()      != null ? a.getTitle()      : "");
                item.put("summary",      a.getSummary()    != null ? a.getSummary()    : "");
                item.put("source",       a.getSource()     != null ? a.getSource()     : "");
                item.put("published_at", a.getPublishedAt() != null
                    ? a.getPublishedAt().toString() : "");
                return item;
                })
                .toList();

            Map<String, Object> body = new HashMap<>();
            body.put("company",   company);
            body.put("articles",  articlesPayload);
            body.put("days_back", daysBack);

            log.info("[FullTextScraperClient] calling /scrape/full company='{}' rss={} daysBack={}",
                company, articlesPayload.size(), daysBack);

            String response = restClient.post()
                .uri("/scrape/full")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            // ── Build content map from succeeded ─────────────────────────────
            // Key: original_url (what was clustered), value: full text content
            Map<String, String> contentByUrl = new HashMap<>();
            JsonNode succeeded = root.get("succeeded");
            if (succeeded != null && succeeded.isArray()) {
                for (JsonNode item : succeeded) {
                    String originalUrl = item.path("original_url").asText(null);
                    String resolvedUrl = item.path("url").asText(null);
                    String content     = item.path("content").asText(null);
                    int    wordCount   = item.path("word_count").asInt(0);
                    String key = (originalUrl != null && !originalUrl.isBlank())
                        ? originalUrl : resolvedUrl;
                    if (key != null && content != null && !content.isBlank() && wordCount >= MIN_WORDS) {
                        contentByUrl.put(key, content);
                    }
                }
            }

            // ── Build ArticleResultDTO list from the Python response ──────────
            // The current Python API returns the final scraped articles in `succeeded`.
            // Older revisions used `all_clustered`, so we accept both for rollback safety.
            List<ArticleResultDTO> result = new ArrayList<>();
            JsonNode scrapedArticles = root.get("succeeded");
            if (scrapedArticles == null || !scrapedArticles.isArray()) {
                scrapedArticles = root.get("all_clustered");
            }
            if (scrapedArticles != null && scrapedArticles.isArray()) {
                for (JsonNode item : scrapedArticles) {
                    String url = item.path("original_url").asText(null);
                    if (url == null || url.isBlank()) {
                        url = item.path("url").asText(null);
                    }
                    String title = item.path("title").asText(null);
                    String summary = item.path("summary").asText(null);
                    String source = item.path("source").asText(null);

                    String publishedAt = item.path("date").asText(null);
                    if (publishedAt == null || publishedAt.isBlank()) {
                        publishedAt = item.path("published_at").asText(null);
                    }
                    if (url == null || url.isBlank()) continue;

                    LocalDateTime pubDate = parseDateTime(publishedAt);

                    // Use full text if Python scraped it, otherwise fall back to summary → content → title.
                    String contentField = item.path("content").asText(null);
                    String rawContent = contentByUrl.getOrDefault(url,
                        (summary != null && !summary.isBlank()) ? summary :
                        (contentField != null && !contentField.isBlank()) ? contentField : title);

                    result.add(ArticleResultDTO.builder()
                        .url(url)
                        .title(title)
                        .summary(summary)
                        .source(source != null ? source : "News")
                        .publishedAt(pubDate)  // null kept as-is; PythonOnlyNewsService treats null as "keep"
                        .rawContent(rawContent)
                        .build());
                }
            }

            int afterClustering = root.path("after_clustering").asInt(result.size());
            log.info("[FullTextScraperClient] /scrape/full: {} clustered, {} fully scraped (from RSS={} sent)",
                afterClustering, contentByUrl.size(), articlesPayload.size());
            return result;

        } catch (Exception e) {
            log.warn("[FullTextScraperClient] /scrape/full failed for company='{}': {} — returning empty result",
                company, e.getMessage());
            return List.of();
        }
        }

    /**
     * Tries to parse a raw date string using multiple common formats.
     * Returns null if the string is blank or no formatter matches.
     */
    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String s = raw.trim();

        // Try LocalDateTime formats in order.
        for (DateTimeFormatter fmt : PARSERS) {
            try {
                return LocalDateTime.parse(s, fmt);
            } catch (Exception ignored) {}
        }

        // Try RFC-1123 (e.g. "Wed, 29 May 2024 14:30:00 +0000") — produces a ZonedDateTime.
        try {
            return ZonedDateTime.parse(s, DateTimeFormatter.RFC_1123_DATE_TIME).toLocalDateTime();
        } catch (Exception ignored) {}

        // Last resort: date-only (e.g. "2026-05-19" or prefix of a longer string).
        try {
            return LocalDate.parse(s.length() >= 10 ? s.substring(0, 10) : s).atStartOfDay();
        } catch (Exception ignored) {}

        return null;
    }
}