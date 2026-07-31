package com.africinvest.erp.service.monitoring;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class MonitoringConfiguration {

    @Bean
    public NimModelFactory nimModelFactory(
            @Qualifier("nimWebClient")
            WebClient nimWebClient,
            @Qualifier("mistralWebClient")
            WebClient mistralWebClient,
            ObjectMapper objectMapper) {
        return new NimModelFactory(nimWebClient, mistralWebClient, objectMapper);
    }

    @Bean
    public MonitoringAnalysisService monitoringAnalysisService(
            NimModelFactory nimModelFactory,
            MonitoringReportHistoryService historyService) {
        return new MonitoringAnalysisService(nimModelFactory, historyService);
    }

    @Bean
    public AnalysisDecisionService analysisDecisionService(NimModelFactory nimModelFactory) {
        return new AnalysisDecisionService(nimModelFactory);
    }
}
