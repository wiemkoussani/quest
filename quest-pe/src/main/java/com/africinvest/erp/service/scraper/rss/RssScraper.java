package com.africinvest.erp.service.scraper.rss;

import com.africinvest.erp.dto.scraper.RawArticleDTO;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class RssScraper {

    private static final Logger log = LoggerFactory.getLogger(RssScraper.class);
    private static final int CONNECT_TIMEOUT_MS = 4_000;  // TCP handshake
    private static final int READ_TIMEOUT_MS    = 10_000; // data transfer (slow CDN feeds need this)
    /** CompletableFuture hard wall for async RSS fetches; Python extraction may take longer. */
    private static final int ASYNC_TIMEOUT_MS   = 120_000;

    private static final String[] USER_AGENTS = {
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_4_1) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:125.0) Gecko/20100101 Firefox/125.0",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 14.4; rv:125.0) Gecko/20100101 Firefox/125.0"
    };

    private final Random random = new Random();

    // ── Public API ──────────────────────────────────────────────────────────

    /**
     * Async RSS fetch for a fully-resolved URL (e.g. Google News search, Yahoo Finance ticker).
     * Useful when the URL cannot be statically declared in the NewsSource enum (company-specific queries).
     */
    public CompletableFuture<List<RawArticleDTO>> scrapeUrlAsync(String feedUrl, String displayName, List<String> keywords) {
        return CompletableFuture
            .supplyAsync(() -> scrapeRawUrl(feedUrl, displayName, keywords))
            .orTimeout(ASYNC_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .exceptionally(ex -> {
                log.warn("[RSS] timeout/error source={} message={}", displayName, ex.getMessage());
                return Collections.emptyList();
            });
    }

    private List<RawArticleDTO> scrapeRawUrl(String feedUrl, String displayName, List<String> keywords) {
        try {
            log.debug("[RSS] fetching dynamic url={} displayName={}", feedUrl, displayName);
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) new java.net.URL(feedUrl).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            setBrowserHeaders(connection, feedUrl);

            int responseCode = connection.getResponseCode();
            if (responseCode == 403) {
                log.warn("[RSS] 403 Forbidden source={} — CDN block; consider marking source disabled", displayName);
                return Collections.emptyList();
            }
            if (responseCode == 429) {
                log.warn("[RSS] rate-limited (429) source={}", displayName);
                return Collections.emptyList();
            }

            SyndFeedInput input = configureRomeSyndFeedInput();
            SyndFeed feed = input.build(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));

            List<RawArticleDTO> articles = new ArrayList<>();
            for (SyndEntry entry : feed.getEntries()) {
                if (entry.getTitle() == null || entry.getLink() == null) continue;
                String realLink = extractRealLinkFromEntry(entry, displayName);
                String actualSource = extractSourceName(entry, displayName, realLink);
                // Full-text enrichment happens later in the Java/Python pipeline.
                String rawContent = extractRawContent(entry);
                String summary = entry.getDescription() != null ? stripHtml(entry.getDescription().getValue()) : "";
                articles.add(RawArticleDTO.builder()
                    .title(stripTitle(entry.getTitle().trim()))
                    .url(realLink.trim())
                    .source(actualSource)
                    .publishedAt(resolvePublishedAt(entry))
                    .summary(summary)
                    .rawContent(rawContent)
                    .keywords(keywords)
                    .build());
            }
            // Google News is already queried with the company name — skip filter.
            // All other RSS sources return broad feeds and need company-name filtering.
            if (!displayName.equalsIgnoreCase("Google News")) {
                articles = filterByCompanyName(articles, keywords);
            }
            log.info("[RSS] scraped source={} count={}", displayName, articles.size());
            return articles;
        } catch (Exception e) {
            log.error("[RSS] error source={} message={}", displayName, e.getMessage());
            return Collections.emptyList();
        }
    }

    private LocalDateTime resolvePublishedAt(SyndEntry entry) {
        if (entry.getPublishedDate() != null) {
            return entry.getPublishedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }

        if (entry.getUpdatedDate() != null) {
            return entry.getUpdatedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }

        return LocalDateTime.now();
    }

    /**
     * Removes articles where neither title nor description contains the company name.
     * Company name is keywords.get(0), set by the caller before invoking scrapers.
     * Prevents broad RSS feeds (BBC, NYT, PE Wire, etc.) from flooding results with
     * articles unrelated to the target company.
     */
    private List<RawArticleDTO> filterByCompanyName(List<RawArticleDTO> articles, List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) return articles;
        String company = keywords.get(0).toLowerCase();
        return articles.stream()
            .filter(a -> {
                String title = a.getTitle() != null ? a.getTitle().toLowerCase() : "";
                String desc  = a.getSummary() != null ? a.getSummary().toLowerCase() : "";
                return title.contains(company) || desc.contains(company);
            })
            .toList();
    }

    /**
     * Sets browser-like HTTP headers to reduce 403 Cloudflare/CDN blocks.
     * Includes User-Agent rotation, Accept-Language, and a plausible Referer.
     */
    private void setBrowserHeaders(java.net.HttpURLConnection connection, String feedUrl) {
        connection.setRequestProperty("User-Agent", USER_AGENTS[random.nextInt(USER_AGENTS.length)]);
        connection.setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml, application/atom+xml, */*;q=0.8");
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
        // Do NOT set Accept-Encoding: the server would send gzip-compressed bytes which
        // InputStreamReader cannot parse as XML (causes "Content is not allowed in prolog").
        connection.setRequestProperty("Connection", "keep-alive");
        connection.setRequestProperty("Cache-Control", "no-cache");
        connection.setRequestProperty("Referer", "https://www.google.com/");
        connection.setInstanceFollowRedirects(true);
    }

    /**
     * Extract the actual source/publisher name from RSS entry metadata.
     * Multiple strategies in priority order:
     *   1. entry.getSource().getTitle() — explicit source metadata in feed
     *   2. Title suffix parsing — appends " - Publisher Name" to titles
     *   3. Description HTML parsing — embeds <a>Publisher</a> in description
     *   4. Description text patterns — "from Publisher" or "by Publisher" in description
     *   5. Fallback to feed display name
     */
    private String extractSourceName(SyndEntry entry, String feedSourceName, String realArticleUrl) {
        // Strategy 1: explicit source metadata in feed
        if (entry.getSource() != null && entry.getSource().getTitle() != null) {
            String sourceTitle = entry.getSource().getTitle().trim();
            if (!sourceTitle.isEmpty() && !sourceTitle.equalsIgnoreCase("Google News") && !sourceTitle.equalsIgnoreCase("Bing News")) {
                return sourceTitle;
            }
        }

        // Strategy 2: title suffix "Article Title - Korea Herald"
        String title = entry.getTitle();
        if (title != null && title.contains(" - ")) {
            String[] parts = title.split(" - ");
            if (parts.length >= 2) {
                String candidate = parts[parts.length - 1].trim();
                if (!candidate.isEmpty() && candidate.length() <= 50
                        && !candidate.matches(".*\\d{4}.*")
                        && !candidate.equalsIgnoreCase("Bing News")
                        && !candidate.equalsIgnoreCase("Google News")) {
                    return candidate;
                }
            }
        }

        // Strategy 3: description HTML "<a href='...'>Source Name</a> - ..."
        if (entry.getDescription() != null) {
            String desc = entry.getDescription().getValue();
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<a[^>]*>([^<]+)</a>");
            java.util.regex.Matcher matcher = pattern.matcher(desc);
            if (matcher.find()) {
                String extracted = matcher.group(1).trim();
                if (!extracted.isEmpty() && !extracted.equalsIgnoreCase("Bing") && !extracted.equalsIgnoreCase("Google")) {
                    return extracted;
                }
            }
        }

        // Strategy 4: derive publisher from the real article URL domain
        // e.g. www.bloomberg.com → Bloomberg, finance.yahoo.com → Yahoo, www.ft.com → Ft
        if (realArticleUrl != null && !realArticleUrl.isBlank() && !realArticleUrl.contains("bing.com")) {
            try {
                String host = new java.net.URI(realArticleUrl).getHost();
                if (host != null && !host.isBlank()) {
                    // strip common subdomains
                    host = host.replaceFirst("(?i)^(www|m|news|finance|business|feeds?)\\.+", "");
                    // take the second-to-last segment (domain without TLD)
                    String[] segments = host.split("\\.");
                    String domain = segments.length >= 2 ? segments[segments.length - 2] : segments[0];
                    if (!domain.isBlank() && domain.length() > 1) {
                        return domain.substring(0, 1).toUpperCase() + domain.substring(1).toLowerCase();
                    }
                }
            } catch (Exception ignored) {}
        }

        // Strategy 5: fallback to feed display name if it's not a URL or aggregator name
        if (feedSourceName != null && !feedSourceName.isBlank()
                && !feedSourceName.contains("bing.com") && !feedSourceName.contains("news.google")
                && !feedSourceName.equalsIgnoreCase("Bing News") && !feedSourceName.equalsIgnoreCase("Google News")
                && !feedSourceName.startsWith("http")) {
            return feedSourceName;
        }

        return "News";
    }
    private String extractRawContent(SyndEntry entry) {
        String content = "";
        if (entry.getContents() != null && !entry.getContents().isEmpty()) {
            content = entry.getContents().get(0).getValue();
        } else if (entry.getDescription() != null && entry.getDescription().getValue() != null) {
            content = entry.getDescription().getValue();
        }
        return stripHtml(content);
    }

    /**
     * Strip HTML using Jsoup — handles all tags, entities, and whitespace.
     */
    private String stripHtml(String html) {
        if (html == null || html.isBlank()) return "";
        try {
            return Jsoup.parse(html).text().trim();
        } catch (Exception e) {
            return html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
        }
    }

    /**
     * Google News titles arrive as "Article title - Source Name".
     * Strip the trailing " - Source Name" suffix so the title is clean.
     */
    private String stripTitle(String title) {
        if (title == null) return "";
        // Remove trailing " - Publisher" appended by Google News
        int lastDash = title.lastIndexOf(" - ");
        if (lastDash > 20) { // at least 20 chars of title before dash
            return title.substring(0, lastDash).trim();
        }
        return title;
    }

    /**
     * Configure Rome SyndFeedInput to allow DOCTYPE declarations.
     * Needed for sources like MENAFN that use DOCTYPE in their RSS feeds.
     * Sets feature flags to disable XXE (XML External Entity) attacks while allowing DOCTYPE.
     */
    private SyndFeedInput configureRomeSyndFeedInput() {
        SyndFeedInput input = new SyndFeedInput();
        try {
            // Allow DOCTYPE declarations while maintaining XXE protection
            input.setAllowDoctypes(true);
        } catch (Exception e) {
            log.debug("[RSS] setAllowDoctypes not available in Rome version, using default: {}", e.getMessage());
        }
        return input;
    }

    /**
     * Bing News RSS entries use apiclick redirect: https://www.bing.com/news/apiclick.aspx?...&url=ENCODED_REAL_URL
     * Extract the real article URL from the 'url' query parameter.
     * For non-Bing feeds, return entry.getLink() as-is.
     * 
     * Multiple extraction strategies:
     *   1. Parse url= query parameter from apiclick.aspx URL
     *   2. Look for real URLs in entry description (embedded href or plain text)
     *   3. Fall back to entry.getLink() if all else fails
     */
    private String extractRealLinkFromEntry(SyndEntry entry, String feedSourceName) {
        String entryLink = entry.getLink();
        
        if (entryLink == null || entryLink.isBlank()) {
            return entryLink;
        }
        
        if (feedSourceName == null || !feedSourceName.equalsIgnoreCase("Bing News")) {
            // Not a Bing feed — use link as-is
            return entryLink;
        }

        // Strategy 1: extract from Bing's apiclick.aspx?...&url=ENCODED_REAL_URL
        if (entryLink.contains("bing.com")) {
            try {
                java.net.URI uri = new java.net.URI(entryLink);
                String query = uri.getQuery();
                if (query != null) {
                    for (String param : query.split("&")) {
                        if (param.startsWith("url=")) {
                            try {
                                String encoded = param.substring(4);
                                String real = URLDecoder.decode(encoded, StandardCharsets.UTF_8);
                                if (!real.isBlank() && !real.contains("bing.com") && real.startsWith("http")) {
                                    log.debug("[RSS] extracted real URL from Bing apiclick");
                                    return real.trim();
                                }
                            } catch (IllegalArgumentException e) {
                                log.debug("[RSS] URL decode failed, trying raw value");
                                String raw = param.substring(4);
                                if (!raw.isBlank() && !raw.contains("bing.com") && raw.startsWith("http")) {
                                    return raw.trim();
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("[RSS] failed to parse Bing apiclick URL: {}", e.getMessage());
            }
            
            // Strategy 2: look for real URLs in description HTML or plain text
            if (entry.getDescription() != null) {
                String desc = entry.getDescription().getValue();
                try {
                    // Try to find href="..." in HTML
                    java.util.regex.Pattern hrefPattern = java.util.regex.Pattern.compile("href=[\"']([^\"']*https?://[^\"']+)[\"']");
                    java.util.regex.Matcher hrefMatcher = hrefPattern.matcher(desc);
                    if (hrefMatcher.find()) {
                        String foundUrl = hrefMatcher.group(1);
                        if (!foundUrl.contains("bing.com")) {
                            log.debug("[RSS] extracted real URL from description href");
                            return foundUrl.trim();
                        }
                    }
                    
                    // Try plain text URLs: look for https://... that's not bing
                    java.util.regex.Pattern urlPattern = java.util.regex.Pattern.compile("(https?://(?!bing\\.com)[^\\s<>\"]+)");
                    java.util.regex.Matcher urlMatcher = urlPattern.matcher(desc);
                    if (urlMatcher.find()) {
                        String foundUrl = urlMatcher.group(1);
                        log.debug("[RSS] extracted real URL from description text");
                        return foundUrl.trim();
                    }
                } catch (Exception e) {
                    log.debug("[RSS] failed to extract URL from description: {}", e.getMessage());
                }
            }
        }

        // Fallback: use entry link if real URL cannot be extracted
        // Log when falling back for debugging
        if (entryLink.contains("bing.com")) {
            log.warn("[RSS] falling back to Bing wrapper URL (could not extract real URL) for title: {}", 
                    entry.getTitle() != null ? entry.getTitle().substring(0, Math.min(50, entry.getTitle().length())) : "unknown");
        }
        return entryLink;
    }
}
