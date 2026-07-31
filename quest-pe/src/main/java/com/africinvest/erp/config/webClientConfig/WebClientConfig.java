package com.africinvest.erp.config.webClientConfig;


import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.azure.core.http.netty.implementation.ReadTimeoutHandler;
import com.azure.core.http.netty.implementation.WriteTimeoutHandler;
import io.netty.channel.ChannelOption;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {
  private final AiClientProperties aiClientProperties;

    public WebClientConfig(AiClientProperties aiClientProperties) {
        this.aiClientProperties = aiClientProperties;
    }

    @Bean
  public WebClient aiWebClient(WebClient.Builder builder) {
    return builder
        .baseUrl(aiClientProperties.getQuestai().getUrl())
        .clientConnector(new ReactorClientHttpConnector(HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 900_000)
            .responseTimeout(Duration.ofSeconds(900))
            .doOnConnected(conn ->
                conn.addHandlerLast(new ReadTimeoutHandler(900_000))
                    .addHandlerLast(new WriteTimeoutHandler(900_000)))))
        .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(200 * 1024 * 1024))
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiClientProperties.getQuestai().getPreGeneratedToken())
            .build();
  }
}
