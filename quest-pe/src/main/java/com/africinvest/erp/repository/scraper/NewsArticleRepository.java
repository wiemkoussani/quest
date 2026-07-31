package com.africinvest.erp.repository.scraper;

import com.africinvest.erp.domain.news_agent.NewsArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    Optional<NewsArticle> findByUrlHash(String urlHash);

    /** Used by getRecentCompanyNews — JSON LIKE match on company_tags. */
    @Query("SELECT a FROM NewsArticle a WHERE a.companyTags LIKE %:company% ORDER BY a.publishedAt DESC")
    List<NewsArticle> findByCompanyName(@Param("company") String company);


    /** Count articles for a company created after a given timestamp — used by the nightly gate. */
    @Query("SELECT COUNT(a) FROM NewsArticle a WHERE a.companyTags LIKE %:company% AND a.createdAt > :since")
    int countNewArticlesSince(@Param("company") String company, @Param("since") LocalDateTime since);

    /** Fetch articles for a company created after a given timestamp — used to pass only new articles to the pipeline. */
    @Query("SELECT a FROM NewsArticle a WHERE a.companyTags LIKE %:company% AND a.createdAt > :since ORDER BY a.publishedAt DESC")
    List<NewsArticle> findArticlesSince(@Param("company") String company, @Param("since") LocalDateTime since);
}