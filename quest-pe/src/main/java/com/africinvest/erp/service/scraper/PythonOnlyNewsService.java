package com.africinvest.erp.service.scraper;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.enumerations.news_agent.NewsSource;
import com.africinvest.erp.dto.scraper.RawArticleDTO;
import com.africinvest.erp.service.scraper.rss.RssScraper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Orchestrates RSS collection and Python full-text enrichment for company news.
 */
@Service
@Slf4j
public class PythonOnlyNewsService {

    private final ArticlePersistenceService articlePersistenceService;
    private final FullTextScraperClient fullTextScraperClient;
    private final RssScraper rssScraper;

    public PythonOnlyNewsService(ArticlePersistenceService articlePersistenceService,
                                 FullTextScraperClient fullTextScraperClient,
                                 RssScraper rssScraper) {
        this.articlePersistenceService = articlePersistenceService;
        this.fullTextScraperClient = fullTextScraperClient;
        this.rssScraper = rssScraper;
    }

    private static final int MAX_LOOKBACK_DAYS = 365;

    private boolean isTooOld(String publishedAt) {
            return isTooOld(publishedAt, MAX_LOOKBACK_DAYS);
    }

    private boolean isTooOld(String publishedAt, int maxAgeDays) {
            if (publishedAt == null) return false;  // don't drop articles with no date
            try {
                    int effectiveMaxAgeDays = Math.max(maxAgeDays, 0);
                    LocalDate date = LocalDate.parse(publishedAt.substring(0, 10));
                    return date.isBefore(LocalDate.now().minusDays(effectiveMaxAgeDays));
            } catch (Exception e) {
                    return false;  // parse error → keep the article
            }
    }

    /**
     * True if the article names the company in its title or summary.
     * Strict on purpose: a mention buried only in the body pulls in tangential
     * coverage (e.g. an AI-market roundup that name-drops the company once), which
     * badly hurts precision for heavily-referenced names. Body-only matches are
     * therefore excluded — the tradeoff is losing the rare relevant article whose
     * headline/summary never names the company.
     */
    private boolean mentionsCompany(ArticleResultDTO raw, String company) {
            String needle = company.toLowerCase();
            String title = raw.getTitle() != null ? raw.getTitle().toLowerCase() : "";
            String summary = raw.getSummary() != null ? raw.getSummary().toLowerCase() : "";
            return title.contains(needle) || summary.contains(needle);
    }

    private List<String> buildFeedUrls(String company) {
            return NewsSource.buildCompanyFeedUrls(company);
    }

    /**
     * Scrapes news for the given company using RSS feeds and Python full-text extraction.
     */
    public List<ArticleResultDTO> scrapeCompanyNewsPythonOnly(String company) {
            return scrapeCompanyNewsPythonOnly(company, MAX_LOOKBACK_DAYS);
    }

    public List<ArticleResultDTO> scrapeCompanyNewsPythonOnly(String company, int daysBack) {
        try {
            if (company == null || company.isBlank()) return List.of();

            int effectiveDaysBack = Math.min(Math.max(daysBack, 0), MAX_LOOKBACK_DAYS);

            // Sanitise company name (remove trailing punctuation)
            String cleanCompany = company.replaceAll("[\\p{Punct}\\s]+$", "").trim();
            if (cleanCompany.isBlank()) return List.of();

            // ── Step 1: collect articles from all RSS feeds ──────────────────
            // WHY each feed has its own orTimeout: one slow feed should not
            // block all the others. 15s is enough for any RSS response.
            List<RawArticleDTO> allArticles = new ArrayList<>();
            for (String feedUrl : buildFeedUrls(cleanCompany)) {
                try {
                    // WHY "Bing News" not feedUrl: scrapeUrlAsync uses displayName
                    // to detect Bing entries and extract real publisher URLs/names.
                    String displayName = feedUrl.contains("bing.com") ? "Bing News" : feedUrl;
                    List<RawArticleDTO> articles = rssScraper
                            .scrapeUrlAsync(feedUrl, displayName, List.of(cleanCompany))
                            .orTimeout(15, TimeUnit.SECONDS)
                            .exceptionally(ex -> {
                                log.warn("[PythonOnlyNewsService] feed timed out: {}", feedUrl);
                                return new ArrayList<>();
                            })
                            .join();
                    allArticles.addAll(articles);
                    log.info("[PythonOnlyNewsService] feed={} returned {} articles",
                            feedUrl, articles.size());
                } catch (Exception e) {
                    log.warn("[PythonOnlyNewsService] feed failed url={}: {}",
                            feedUrl, e.getMessage());
                }
            }

            log.info("[PythonOnlyNewsService] total {} articles from all feeds for company='{}'",
                    allArticles.size(), company);

            if (allArticles.isEmpty()) return List.of();

            // ── Step 2: dedup + cluster + scrape via Python pipeline ──────────────────────
            // Python merges RSS + GNews/NewsAPI, deduplicates, clusters with MiniLM,
            // scrapes full text for representative URLs.
            // Returns ALL representative articles — rawContent set if scraped,
            // summary used as rawContent fallback if scraping failed.
            log.info("[PythonOnlyNewsService] calling /scrape/full for company='{}' daysBack={}", company, effectiveDaysBack);

            List<ArticleResultDTO> clustered =
                    fullTextScraperClient.scrapeFullPipeline(company, allArticles, effectiveDaysBack);

            log.info("[PythonOnlyNewsService] /scrape/full returned {} clustered articles for company='{}'",
                    clustered.size(), company);

            // ── Step 3: persist all articles that will be shown in the UI ──────────────
            // Save everything returned to the frontend, including summary-only items.
            // Re-apply the company-mention filter here: Python merges in GNews/NewsAPI
            // articles that never passed through RssScraper's filterByCompanyName.
            List<ArticleResultDTO> toReturn = clustered.stream()
                    .filter(raw -> raw.getUrl() != null
                            && !raw.getUrl().isBlank()
                            && !isTooOld(raw.getPublishedAt() != null ? raw.getPublishedAt().toString() : null, effectiveDaysBack)
                            && mentionsCompany(raw, cleanCompany))
                    .collect(Collectors.toList());

            log.info("[PythonOnlyNewsService] persisting {} UI-visible articles for company='{}'",
                    toReturn.size(), company);

            // ── Step 4: persist and return the saved rows to the frontend ───────────────
            // persistRawArticles builds each DTO from the authoritative DB entity (real id,
            // sentiment, company_tags), so we return that list directly rather than rebuilding
            // a cruder DTO from the pre-persistence scrape data (which would carry a null id
            // and search-keyword-derived tags).
            List<ArticleResultDTO> persisted =
                    articlePersistenceService.persistRawArticles(toReturn, company);

            log.info("[PythonOnlyNewsService] returning {} articles to frontend for company='{}'",
                    persisted.size(), company);

            return persisted;

        } catch (Exception e) {
            log.error("[PythonOnlyNewsService] failed for company='{}'", company, e);
            return List.of();
        }
    }
}