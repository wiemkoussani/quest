package com.africinvest.erp.agentic.rag.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * PostgreSQL connection for RAG / pgvector only.
 * <p>
 * IMPORTANT: do NOT register a {@link javax.sql.DataSource} bean here.
 * Defining any DataSource bean disables Spring Boot's MySQL auto-config
 * and makes JPA use PostgreSQL — which breaks the ERP schema.
 */
@Configuration
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RagDataSourceConfig {

    @Bean(name = "ragJdbcTemplate", destroyMethod = "")
    public JdbcTemplate ragJdbcTemplate(RagProperties ragProperties) {
        RagProperties.Datasource config = ragProperties.getDatasource();
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(config.getUrl());
        dataSource.setUsername(config.getUsername());
        dataSource.setPassword(config.getPassword());
        dataSource.setDriverClassName(config.getDriverClassName());
        dataSource.setPoolName("RagPgPool");
        dataSource.setMaximumPoolSize(10);
        return new JdbcTemplate(dataSource);
    }
}
