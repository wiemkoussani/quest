package com.africinvest.erp.service.scraper;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.news_agent.NewsArticle;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.scraper.NewsArticleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Minimal persistence service for the Python-only scraping pipeline.
 *
 * Responsibilities:
 *  - Compute url_hash (normalise URL + SHA-256) to detect duplicates before saving.
 *  - Save new NewsArticle rows to MySQL via NewsArticleRepository.
 *  - Return ArticleResultDTOs from both newly saved and already-existing rows.
 *
 * Intentionally does NOT:
 *  - Write DedupFingerprint rows (deduplication is handled by the Python service).
 *  - Index into Elasticsearch (VectorStore removed from this pipeline).
 */
@Service
@Slf4j
public class ArticlePersistenceService {

    private static final int MAX_SOURCE_LENGTH = 100;

    private final NewsArticleRepository articleRepo;
    private final CompanyRepository companyRepo;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate requiresNewTransactionTemplate;

    public ArticlePersistenceService(NewsArticleRepository articleRepo,
                                     CompanyRepository companyRepo,
                                     ObjectMapper objectMapper,
                                     PlatformTransactionManager transactionManager) {
        this.articleRepo = articleRepo;
        this.companyRepo = companyRepo;
        this.objectMapper = objectMapper;
        this.requiresNewTransactionTemplate = new TransactionTemplate(transactionManager);
        this.requiresNewTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Persists a list of raw articles for a given company.
     * Skips articles whose url_hash already exists in the DB.
     */
    public List<ArticleResultDTO> persistRawArticles(List<ArticleResultDTO> articles, String company) {
        if (articles == null || articles.isEmpty()) return List.of();

        log.info("[ArticlePersistenceService] persisting {} articles for company='{}'", articles.size(), company);
        List<ArticleResultDTO> results = new ArrayList<>();

        // Resolve Company FK once per batch
        Company companyEntity = companyRepo.findByName(company).stream().findFirst().orElse(null);
        if (companyEntity == null) {
            log.debug("[ArticlePersistenceService] no Company entity found for name='{}', company FK will be null", company);
        }

        for (ArticleResultDTO raw : articles) {
            try {
                if (raw.getUrl() == null || raw.getUrl().isBlank()) {
                    log.debug("[ArticlePersistenceService] skipping article with null/blank url title='{}'", raw.getTitle());
                    continue;
                }
                if (raw.getTitle() == null || raw.getTitle().isBlank()) {
                    log.debug("[ArticlePersistenceService] skipping untitled article url={}", raw.getUrl());
                    continue;
                }

                String urlHash = sha256(normalizeUrl(raw.getUrl()));
                String safeSource = normalizeSource(raw.getSource(), raw.getUrl());

                String companyTagsJson = objectMapper.writeValueAsString(List.of(company));

                final Company resolvedCompany = companyEntity;
                ArticleResultDTO persisted = requiresNewTransactionTemplate.execute(status -> {
                    // Skip if already in DB — return the existing row as a result anyway.
                    var existing = articleRepo.findByUrlHash(urlHash);
                    if (existing.isPresent()) {
                        NewsArticle existingEntity = existing.get();
                        if (shouldRefreshPublishedAt(existingEntity, raw.getPublishedAt())) {
                            existingEntity.setPublishedAt(raw.getPublishedAt());
                            existingEntity = articleRepo.save(existingEntity);
                            log.debug("[ArticlePersistenceService] refreshed publishedAt for url={} publishedAt={}",
                                    raw.getUrl(), raw.getPublishedAt());
                        } else {
                            log.debug("[ArticlePersistenceService] already exists, skipping url={}", raw.getUrl());
                        }
                        return toArticleResult(existingEntity);
                    }

                    NewsArticle entity = NewsArticle.builder()
                            .title(raw.getTitle())
                            .url(raw.getUrl())
                            .urlHash(urlHash)
                            .source(safeSource)
                            .publishedAt(raw.getPublishedAt() != null ? raw.getPublishedAt() : LocalDateTime.now())
                            .rawContent(raw.getRawContent())
                            .summary(raw.getSummary())
                            .relevanceScore(raw.getRelevanceScore() != null ? raw.getRelevanceScore() : 0.0f)
                            .companyTags(companyTagsJson)
                            .company(resolvedCompany)
                            .build();

                    entity = articleRepo.save(entity);
                    log.info("[ArticlePersistenceService] saved article id={} url={}", entity.getId(), entity.getUrl());
                    return toArticleResult(entity);
                });

                if (persisted != null) {
                    results.add(persisted);
                }

            } catch (Exception e) {
                log.error("[ArticlePersistenceService] error saving article='{}': {}", raw.getTitle(), e.getMessage());
            }
        }

        log.info("[ArticlePersistenceService] done: saved {}/{} articles for company='{}'",
                results.size(), articles.size(), company);
        return results;
    }

    // ── URL normalisation + SHA-256 ─────────────────────────────────────────

    String normalizeUrl(String rawUrl) {
        try {
            URL u = new URL(rawUrl);
            String host  = u.getHost().replaceFirst("^www\\.", "");
            String path  = u.getPath().replaceAll("/$", "");
            String query = u.getQuery();

            if (query != null) {
                query = Arrays.stream(query.split("&"))
                        .filter(p -> !p.startsWith("utm_") && !p.startsWith("fbclid"))
                        .reduce((a, b) -> a + "&" + b)
                        .orElse(null);
            }

            String normalised = u.getProtocol() + "://" + host + path;
            if (query != null && !query.isBlank()) normalised += "?" + query;
            return normalised;
        } catch (Exception e) {
            return rawUrl;
        }
    }

    String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String normalizeSource(String source, String url) {
        String candidate = source != null ? source.trim() : "";

        if (candidate.isBlank() || looksLikeUrl(candidate) || candidate.length() > MAX_SOURCE_LENGTH) {
            String derived = deriveSourceFromUrl(url);
            if (!derived.isBlank()) {
                candidate = derived;
            }
        }

        if (candidate.isBlank()) {
            candidate = "News";
        }

        if (candidate.length() > MAX_SOURCE_LENGTH) {
            candidate = candidate.substring(0, MAX_SOURCE_LENGTH).trim();
        }

        return candidate;
    }

    private boolean looksLikeUrl(String value) {
        return value.startsWith("http://") || value.startsWith("https://") || value.contains("://");
    }

    private String deriveSourceFromUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "News";
        }

        try {
            URL u = new URL(rawUrl);
            String host = u.getHost();
            if (host != null && !host.isBlank()) {
                host = host.replaceFirst("(?i)^(www|m|news|finance|business|feeds?)\\.+", "");
                String[] segments = host.split("\\.");
                String domain = segments.length >= 2 ? segments[segments.length - 2] : segments[0];
                if (!domain.isBlank()) {
                    return domain.substring(0, 1).toUpperCase() + domain.substring(1).toLowerCase();
                }
            }
        } catch (Exception ignored) {
        }

        return "News";
    }

    // ── Mapping ─────────────────────────────────────────────────────────────

    private ArticleResultDTO toArticleResult(NewsArticle entity) {
        return ArticleResultDTO.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .url(entity.getUrl())
                .source(entity.getSource())
                .publishedAt(entity.getPublishedAt())
                .relevanceScore(entity.getRelevanceScore())
                .sentiment(entity.getSentiment())
                .summary(entity.getSummary())
                .rawContent(entity.getRawContent())
                .companyTags(parseJsonArray(entity.getCompanyTags()))
                .build();
    }

    private List<String> parseJsonArray(String json) {
        try {
            if (json == null || json.isBlank()) return Collections.emptyList();
            return objectMapper.readValue(json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private boolean shouldRefreshPublishedAt(NewsArticle existingEntity, LocalDateTime incomingPublishedAt) {
        if (incomingPublishedAt == null) {
            return false;
        }

        LocalDateTime currentPublishedAt = existingEntity.getPublishedAt();
        if (currentPublishedAt == null) {
            return true;
        }

        LocalDateTime createdAt = existingEntity.getCreatedAt();
        if (createdAt == null) {
            return false;
        }

        return currentPublishedAt.toLocalDate().equals(createdAt.toLocalDate())
                && !currentPublishedAt.toLocalDate().equals(incomingPublishedAt.toLocalDate());
    }
}