package com.africinvest.erp.service.impl.questConfig;

import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.questConfig.ConfigJsonData;
import com.africinvest.erp.repository.questConfig.ConfigJsonDataRepository;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class QuestConfigServiceImpl implements IQuestConfigService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final WebClientService webClientService;
  private final ConfigJsonDataRepository configJsonDataRepository;
  private final String configCalculationUrl;
  private final String configVisibilityUrl;

  public QuestConfigServiceImpl(
      WebClientService webClientService, ConfigJsonDataRepository configJsonDataRepository,
      @Value("${application.client}") String client,
      @Value("${application.questConfigBaseUrl}") String baseUrl) {
    this.webClientService = webClientService;
    this.configJsonDataRepository = configJsonDataRepository;
    this.configVisibilityUrl = baseUrl + client;
    this.configCalculationUrl = baseUrl + client + "_calculationMethods";
  }

  @Override
  public boolean isApplicableValue(CalculationKey calculationKeyEnum, CalculationMode calculationModeEnum) {
    String jsonString = this.getModesJsonData();
    if (jsonString != null && calculationKeyEnum != null && calculationModeEnum != null) {
      String calculationKey = calculationKeyEnum.calculationKey;
      String calculationMode = calculationModeEnum.calculationMode;
      ObjectMapper objectMapper = new ObjectMapper();
      try {
        JsonNode rootNode = objectMapper.readTree(jsonString).get("strategies");
        for (JsonNode node : rootNode) {
          if (node.get("id").asText().equals(calculationKey) && node.get("value").asText().equals(calculationMode)) {
            return true;
          }
        }
      } catch (Exception e) {
        logger.error("An error occurred", e);
        return false;
      }
    }
    return false;
  }

  private String getRevision(String jsonString) {
/*    if (jsonString != null) {
      ObjectMapper objectMapper = new ObjectMapper();
      try {
        JsonNode rootNode = objectMapper.readTree(jsonString);
        return rootNode.path("_rev").asText();
      } catch (Exception e) {
        logger.error("An error occurred", e);
      }
    }*/
    return "";
  }

  @Override
  @PostConstruct
  public void updateJsonModesData() {
    this.updateJsonDataByUrl(this.configCalculationUrl);
  }

  @Override
  @PostConstruct
  public void updateJsonVisibilityData() {
    this.updateJsonDataByUrl(this.configVisibilityUrl);
  }

  public void updateJsonDataByUrl(String url) {
    try {
      String newJson = webClientService.fetchJsonFromUrlSync(url);
      if (newJson != null) {
        System.out.println("Fetched JSON for URL " + url);
        this.updateJsonRepo(url, newJson);
      }
    } catch (WebClientResponseException e) {
      System.out.println(
          "Error fetching JSON for URL: " + url + " - Status: " + e.getStatusCode() + " - Response Body: " + e.getResponseBodyAsString());
    } catch (Exception e) {
      System.out.println("Error updating cache for URL:" + e);
    }
  }

  private void updateJsonRepo(String url, String newJson) {
    String existingRevision = configJsonDataRepository.findRevByUrl(url);
    if (existingRevision == null) {
      ConfigJsonData jsonData = new ConfigJsonData(url, newJson, this.getRevision(newJson));
      configJsonDataRepository.save(jsonData);
      System.out.println("New JSON data saved");
    } else {
      /*String newRevision = this.getRevision(newJson);
      if (!newRevision.equals(existingRevision)) {
      */
      ConfigJsonData existingJsonData = configJsonDataRepository.findByUrl(url);
      existingJsonData.setJson(newJson);
      existingJsonData.setRev("");
      configJsonDataRepository.save(existingJsonData);
      System.out.println("JSON data updated");
    }
    /*else {
        System.out.println("No update required");
      }*/
  }

  @Override
  public String getModesJsonData() {
    return this.getJsonData(this.configCalculationUrl);
  }

  @Override
  public String getModesVisibilityData() {
    return this.getJsonData(this.configVisibilityUrl);
  }

  public String getJsonData(String url) {
    ConfigJsonData jsonData = configJsonDataRepository.findByUrl(url);
    if (jsonData != null) {
      return jsonData.getJson();
    }
    return null;
  }


  public void updateJsonDataAsync() {
    String url = this.configCalculationUrl;
    //    logger.info("Updating cache for URL: {}", url);
    webClientService.fetchJsonFromUrlAsync(url)
        .doOnNext(json -> {
          this.updateJsonRepo(url, json);
          System.out.println("Cache updated for URL " + url);
        })
        .doOnError(e -> System.out.println("Error fetching JSON for URL: " +
            url + e))
        .onErrorResume(error -> Mono.empty())
        .then();
  }
}
