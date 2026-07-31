package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;

import java.util.List;

public record MonitoringTrigger(
        List<ArticleResultDTO> newArticles,
        List<SnapshotChange> snapshotChanges,
        String snapshotText
) {
    public int newArticleCount() { return newArticles.size(); }
}
