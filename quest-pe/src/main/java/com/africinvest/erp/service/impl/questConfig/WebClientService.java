package com.africinvest.erp.service.impl.questConfig;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class WebClientService {

  private static final ExchangeStrategies EXCHANGE_STRATEGIES = ExchangeStrategies.builder()
      .codecs(configurer -> configurer.defaultCodecs()
          .maxInMemorySize(2 * 1024 * 1024))
      .build();

  private final WebClient webClient = WebClient.builder()
      .exchangeStrategies(EXCHANGE_STRATEGIES)
      .build();

  public String fetchJsonFromUrlSync(String url) {
    return webClient.get()
        .uri(URI.create(url))
        .retrieve()
        .bodyToMono(String.class)
        .block(); // This will block until the response is received
  }

  public String fetchRevisionFromUrlSync(String url) {
    return webClient.get()
        .uri(URI.create(url))
        .retrieve()
        .bodyToMono(String.class)
        .block();
  }

  public Mono<String> fetchJsonFromUrlAsync(String url) {
    return webClient.get()
        .uri(URI.create(url))
        .retrieve()
        .bodyToMono(String.class);
  }
}
