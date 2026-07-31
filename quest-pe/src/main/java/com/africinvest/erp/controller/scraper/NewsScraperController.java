package com.africinvest.erp.controller.scraper;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.service.scraper.NewsScrapingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/news")
public class NewsScraperController {

    private final NewsScrapingService newsScrapingService;

    /**
     * Returns all news articles for the given company, sorted newest-first.
     *
     * @param name Company name to scrape news for
     * @param daysBack Number of days to look back from today
     */
    @GetMapping("/company")
    public ResponseEntity<List<ArticleResultDTO>> getCompanyNews(
            @RequestParam String name,
            @RequestParam(defaultValue = "365") int daysBack,
            @RequestParam(defaultValue = "false") boolean refresh) {

        int effectiveDaysBack = Math.min(Math.max(daysBack, 0), 365);
        return ResponseEntity.ok(newsScrapingService.getCompanyNews(name, List.of(), effectiveDaysBack, refresh));
    }

}
