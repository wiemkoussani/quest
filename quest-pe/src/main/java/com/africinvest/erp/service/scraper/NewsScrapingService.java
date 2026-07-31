package com.africinvest.erp.service.scraper;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.domain.news_agent.NewsArticle;
import com.africinvest.erp.repository.scraper.NewsArticleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NewsScrapingService {

    private final PythonOnlyNewsService pythonOnlyNewsService;
    private final NewsArticleRepository articleRepo;

    public NewsScrapingService(PythonOnlyNewsService pythonOnlyNewsService, NewsArticleRepository articleRepo) {
        this.pythonOnlyNewsService = pythonOnlyNewsService;
        this.articleRepo = articleRepo;
    }

    public List<ArticleResultDTO> getCompanyNews(String company, List<String> keywords, Integer daysBack) {
        return getCompanyNews(company, keywords, daysBack, false);
    }

    public List<ArticleResultDTO> getCompanyNews(String company, List<String> keywords, Integer daysBack, boolean refresh) {
        int effectiveDaysBack = (daysBack != null && daysBack >= 0) ? Math.min(daysBack, 365) : 365;
        if (company == null || company.isBlank()) {
            return List.of();
        }

        if (!refresh) {
            List<ArticleResultDTO> cachedArticles = getRecentCompanyNews(company, effectiveDaysBack);
            if (!cachedArticles.isEmpty()) {
                log.info("[NewsScrapingService] getCompanyNews company='{}' daysBack={} refresh={} source=db count={}",
                        company, effectiveDaysBack, refresh, cachedArticles.size());
                return cachedArticles;
            }
        }

        log.info("[NewsScrapingService] getCompanyNews company='{}' daysBack={} refresh={} strategy=python-only",
                company, effectiveDaysBack, refresh);

        List<ArticleResultDTO> existingArticles = getRecentCompanyNews(company, effectiveDaysBack);

        List<ArticleResultDTO> newArticles = pythonOnlyNewsService.scrapeCompanyNewsPythonOnly(company, effectiveDaysBack);

        Set<String> seenUrls = existingArticles.stream()
                .map(a -> normalizeUrl(a.getUrl()))
                .collect(Collectors.toSet());
        List<ArticleResultDTO> refreshedArticles = new ArrayList<>(existingArticles);
        for (ArticleResultDTO a : newArticles) {
            String dedupKey = normalizeUrl(a.getUrl());
            if (dedupKey != null && seenUrls.add(dedupKey)) {
                refreshedArticles.add(a);
            }
        }
        refreshedArticles.sort(Comparator.comparing(
            ArticleResultDTO::getPublishedAt,
            Comparator.nullsLast(Comparator.reverseOrder())));
        log.info("[NewsScrapingService] getCompanyNews returned {} articles for company='{}' after refresh (existing={} new={})",
            refreshedArticles.size(), company, existingArticles.size(), newArticles.size());
        return refreshedArticles;
    }

    public List<ArticleResultDTO> getRecentCompanyNews(String company, Integer daysBack) {
        int days = (daysBack != null && daysBack > 0) ? daysBack : 1;
        LocalDateTime since = LocalDateTime.now().minusDays(days);

        log.info("[NewsScrapingService] getRecentCompanyNews company='{}' since={} (DB only)", company, since);

        return articleRepo.findByCompanyName(company).stream()
                .filter(a -> a.getPublishedAt() != null && a.getPublishedAt().isAfter(since))
                .sorted(Comparator.comparing(NewsArticle::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toArticleResult)
                .collect(Collectors.toList());
    }

    /**
     * Scrapes fresh articles for a company, persists them, and returns ONLY the net-new ones
     * (not previously in DB). Used by the proactive agent so the pipeline never sees stale articles.
     */
    public List<ArticleResultDTO> scrapeAndGetNewArticles(String company, int daysBack) {
        if (company == null || company.isBlank()) return List.of();

        List<ArticleResultDTO> existing = getRecentCompanyNews(company, daysBack);
        Set<String> seenUrls = existing.stream()
                .map(a -> normalizeUrl(a.getUrl()))
                .collect(Collectors.toSet());

        List<ArticleResultDTO> scraped = pythonOnlyNewsService.scrapeCompanyNewsPythonOnly(company, daysBack);

        List<ArticleResultDTO> netNew = new ArrayList<>();
        for (ArticleResultDTO a : scraped) {
            String key = normalizeUrl(a.getUrl());
            if (key != null && seenUrls.add(key)) {
                netNew.add(a);
            }
        }

        log.info("[NewsScrapingService] scrapeAndGetNewArticles company='{}' scraped={} netNew={}",
                company, scraped.size(), netNew.size());
        return netNew;
    }

    /**
     * Articles persisted after {@code since} — includes articles a previous failed
     * monitoring run scraped into the DB but never analyzed.
     */
    public List<ArticleResultDTO> getArticlesCreatedSince(String company, LocalDateTime since) {
        if (company == null || company.isBlank() || since == null) return List.of();
        List<ArticleResultDTO> articles = articleRepo.findArticlesSince(company, since).stream()
                .map(this::toArticleResult)
                .collect(Collectors.toList());
        log.info("[NewsScrapingService] getArticlesCreatedSince company='{}' since={} count={}",
                company, since, articles.size());
        return articles;
    }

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

    private String normalizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) return "";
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

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return List.of(json.replaceAll("[\\[\\\"]", "").replaceAll("\\]", "").split(","))
                    .stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return List.of();
        }
    }
}
