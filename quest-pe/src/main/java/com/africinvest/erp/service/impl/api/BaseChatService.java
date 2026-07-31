package com.africinvest.erp.service.impl.api;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.exception.custom.AiBadResponseException;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Abstract base class for all AI chat services.
 * <p>
 * This class provides common infrastructure for communicating with external
 * chat APIs, including dependency injection of the {@link RestTemplate} and
 * a robust {@link #postWithRetries(String, HttpEntity, Class)} mechanism
 * that handles retries with exponential backoff.
 * <p>
 * Concrete service implementations should extend this class and provide
 * the business logic specific to their {@link IAiChatService} contract.
 */
@Slf4j
public abstract class BaseChatService {
  private final RestTemplate restTemplate;
  private final AiClientProperties aiClientProperties;

  /**
   * Constructs the BaseChatService, injecting the required RestTemplate.
   * * @param restTemplate The Spring RestTemplate used for making HTTP calls.
   */
  protected BaseChatService(RestTemplate restTemplate, AiClientProperties aiClientProperties) {
    this.restTemplate = restTemplate;
      this.aiClientProperties = aiClientProperties;
  }

  /**
   * Executes an HTTP POST request to a given URL with a built-in retry mechanism.
   * <p>
   * The method attempts the call up to {@link #maxRetries} times. If an attempt
   * fails, the subsequent attempt is delayed using exponential backoff starting
   * from {@link #retryDelay}.
   *
   * @param <T> The type of the request body (input).
   * @param <R> The expected type of the response body (output).
   * @param apiUrl The full URL of the external API endpoint.
   * @param requestEntity The request entity containing the body and HTTP headers.
   * @param responseType The Class object representing the expected response body type.
   * @return The response body of type R upon a successful 2xx status code.
   * @throws RuntimeException if the maximum number of retries is reached or
   * if the API returns a non-2xx status code that is not handled.
   */
  protected <T, R> R sendWithRetries(String apiUrl, HttpMethod httpMethod, HttpEntity<T> requestEntity, Class<R> responseType, int maxRetries) {
    int delay = aiClientProperties.getRetryDelay();

    for (int attempt = 0; attempt < maxRetries; attempt++) {
      try {

        ResponseEntity<R> response = restTemplate.exchange(apiUrl, httpMethod, requestEntity, responseType);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
          return response.getBody();
        }
        throw new AiBadResponseException("AI API returned non-success: " + response.getStatusCode());
      } catch (HttpClientErrorException.NotFound e) {
        throw new ResourceNotFoundException("Not found in AI provider.", e);

      } catch (Exception e) {
        if (attempt == maxRetries -1) {
          log.error("AI service call failed after {} attempts to URL {}: {}", attempt+1, apiUrl, e.toString());
          throw new AiServiceException("AI Server Is Unreachable.",e);
        } else {
          log.warn("Attempt {}/{} to call AI service failed: {}", attempt, maxRetries, e.getMessage());
        }
        sleep(delay);
      }
    }
    throw new AiServiceException("AI service temporarily unavailable. Please try again later.");
  }

  private void sleep(int delay) {
    try {
      Thread.sleep(delay);
    } catch (InterruptedException ignored) {
      Thread.currentThread().interrupt();
    }
  }

  protected <T, R> R sendWithRetries(String apiUrl, HttpMethod httpMethod, HttpEntity<T> requestEntity, Class<R> responseType) {
    return sendWithRetries(apiUrl,httpMethod, requestEntity, responseType, aiClientProperties.getRetryMax());
  }


}