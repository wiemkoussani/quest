package com.africinvest.erp.enumerations.news_agent;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Enum of all supported news sources with metadata.
 */
public enum NewsSource {

    // ── Confirmed working on your server ──────────────────────────────
    BBC_RSS(
            "https://feeds.bbci.co.uk/news/business/rss.xml",
            "BBC News"),

    NYT_RSS(
            "https://rss.nytimes.com/services/xml/rss/nyt/Business.xml",
            "The New York Times"),

    GUARDIAN_RSS(
            "https://www.theguardian.com/uk/business/rss",
            "The Guardian"),

    MARKETWATCH_RSS(
            "https://feeds.content.dowjones.io/public/rss/mw_topstories",
            "MarketWatch"),

    // ── Balanced coverage: broad business + PE deal tracking sources ─────────────

    PE_HUB(
            "https://www.pehub.com/rss/",
            "PE Hub"),

    PRIVATE_EQUITY_WIRE_RSS(
            "https://www.privateequitywire.co.uk/rss",
            "Private Equity Wire"),

    JD_SUPRA_PE_RSS(
            "https://www.jdsupra.com/topics/private-equity-funds/senior-investors_rss/",
            "JD Supra Private Equity"),

    TECHCRUNCH_PE_RSS(
            "https://techcrunch.com/tag/private-equity/feed/",
            "TechCrunch Private Equity"),

    // ── Africa / Sub-Saharan PE sources ───────────────────────────────────

    HOW_WE_MADE_IT(
            "https://www.howwemadeitinafrica.com/feed/",
            "How We Made It"),

    DISRUPT_AFRICA(
            "https://disrupt-africa.com/feed/",
            "Disrupt Africa"),

    AFRICA_REPORT(
            "https://www.theafricareport.com/feed/",
            "The Africa Report"),

    TECHCABAL(
            "https://techcabal.com/feed/",
            "TechCabal"),

    TECHPOINT_AFRICA(
            "https://techpoint.africa/feed/",
            "Techpoint Africa Funding"),

    IMPACT_ALPHA(
            "https://impactalpha.com/feed/",
            "Impact Alpha"),

    PE_AFRICA_NEWS(
            "https://africaprivateequitynews.substack.com/feed",
            "Africa Private Equity News"),

    AFRICA_CAPITAL_DIGEST(
            "https://www.africacapitaldigest.com/feed/",
            "Africa Capital Digest"),

    LIVEMINT_PE(
            "https://www.livemint.com/rss/money",
            "LiveMint Money"),

    BUYOUTS_INSIDER(
            "https://www.buyoutsinsider.com/feed/",
            "Buyouts Insider"),

    THE_LEAD_LEFT(
            "https://theleadleft.com/feed/",
            "The Lead Left"),

    SEEKING_ALPHA_PE(
            "https://seekingalpha.com/tag/private-equity.xml",
            "Seeking Alpha PE"),

    ALTASSETS(
            "https://www.altassets.net/feed",
            "AltAssets"),

    // ── Verified active global PE / alternatives sources ───────────────────
    PE_PROFESSIONAL(
            "https://peprofessional.com/feed",
            "PE Professional"),

    UNQUOTE(
            "https://unquote.com/feeds/rss",
            "Unquote"),

    FT_PRIVATE_EQUITY(
            "https://www.ft.com/private-equity?format=rss",
            "Financial Times PE"),

    NYT_PE_RSS(
            "https://nytimes.com/svc/collections/v1/publish/https://www.nytimes.com/topic/subject/private-equity/rss.xml",
            "NYT Private Equity"),

    // ── SEC & Regulatory Feeds ────────────────────────────────────────────
    SEC_EDGAR_13F(
            "https://www.sec.gov/cgi-bin/browse-edgar?action=getcurrent&type=13F-HR&output=atom",
            "SEC 13F Filings"),

    SEC_8K(
            "https://www.sec.gov/cgi-bin/browse-edgar?action=getcurrent&type=8-K&output=atom",
            "SEC 8-K Current Reports"),

    SEC_EDGAR_CURRENT(
            "https://www.sec.gov/cgi-bin/browse-edgar?action=getcurrent&output=atom",
            "SEC Current Filings"),

    // ── Reuters Feeds ──────────────────────────────────────────────────────
    REUTERS_DEALS_RSS(
            "https://feeds.reuters.com/reuters/mergersnews",
            "Reuters M&A News"),

    // ── Financial Markets / Investing ──────────────────────────────────────
    INVESTING_COM_MARKETS(
            "https://www.investing.com/rss/news.rss",
            "Investing.com Markets"),

    // ── Bloomberg (all verified ✅) ─────────────────────────────────────────
    BLOOMBERG_MARKETS(
            "https://feeds.bloomberg.com/markets/news.rss",
            "Bloomberg Markets"),

    BLOOMBERG_TECHNOLOGY(
            "https://feeds.bloomberg.com/technology/news.rss",
            "Bloomberg Technology"),

    BLOOMBERG_POLITICS(
            "https://feeds.bloomberg.com/politics/news.rss",
            "Bloomberg Politics"),

    BLOOMBERG_WEALTH(
            "https://feeds.bloomberg.com/wealth/news.rss",
            "Bloomberg Wealth"),

    // ── WSJ (all verified ✅) ──────────────────────────────────────────────
    WSJ_MARKETS(
            "https://feeds.a.dj.com/rss/RSSMarketsMain.xml",
            "WSJ Markets"),

    WSJ_WORLD(
            "https://feeds.a.dj.com/rss/RSSWorldNews.xml",
            "WSJ World News"),

    // ── CNBC (verified ✅) ─────────────────────────────────────────────────
    CNBC_TOP_NEWS(
            "https://www.cnbc.com/id/100003114/device/rss/rss.html",
            "CNBC Top News");

    // ──────────────────────────────────────────────────────────────────────
    private final String baseUrl;
    private final String displayName;

    NewsSource(String baseUrl, String displayName) {
        this.baseUrl = baseUrl;
        this.displayName = displayName;
    }

    public String getBaseUrl()              { return baseUrl; }
    public String getDisplayName()          { return displayName; }
    public static List<String> buildCompanyFeedUrls(String company) {
        String companyEncoded = URLEncoder.encode(company, StandardCharsets.UTF_8);

        List<String> urls = new ArrayList<>();

        // No bare-name angle: ambiguous names (e.g. "Apollo") pull in unrelated
        // homonyms (robots, hospitals, space missions). Every query carries
        // finance context so Bing ranks the right entity first.
        List<String> angles = List.of(
                company + " private equity",
                company + " fund investment",
                company + " acquisition deal",
                company + " portfolio company exit",
                company + " earnings results AUM"
        );
        angles.stream()
                .map(query -> "https://www.bing.com/news/search?q="
                        + URLEncoder.encode(query, StandardCharsets.UTF_8) + "&format=rss")
                .forEach(urls::add);

        urls.add("https://www.globenewswire.com/RssFeed/keyword/" + companyEncoded);

        Arrays.stream(values())
                .map(NewsSource::getBaseUrl)
                .forEach(urls::add);

        return Collections.unmodifiableList(urls);
    }

}

