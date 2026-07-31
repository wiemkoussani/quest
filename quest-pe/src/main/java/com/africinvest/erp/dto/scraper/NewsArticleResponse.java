package com.africinvest.erp.dto.scraper;

/**
 * Response DTO for the external Python scraping service.
 */
public record NewsArticleResponse(String url, String content) {
}
