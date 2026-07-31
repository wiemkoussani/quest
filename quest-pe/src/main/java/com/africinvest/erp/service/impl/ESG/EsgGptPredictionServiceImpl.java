package com.africinvest.erp.service.impl.ESG;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.questAi.AiMode;
import com.africinvest.erp.dto.ai.questAi.Prompt;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import com.africinvest.erp.dto.esg.*;
import com.africinvest.erp.dto.esg.EsgPredictionDataDto.EsgCertification;
import com.africinvest.erp.dto.esg.EsgPredictionDataDto.EsgCompanyInfo;
import com.africinvest.erp.dto.esg.EsgPredictionDataDto.EsgEnhancement;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import com.africinvest.erp.service.ESG.IESGService;
import com.africinvest.erp.service.ESG.IEsgGptPredictionService;
import com.africinvest.erp.service.Parameter.IESGParameterService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.prompt.AiPrompt;
import com.africinvest.utils.prompt.OpenAiPrompt;

import java.lang.reflect.Method;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
@Slf4j
@Service
@RequiredArgsConstructor
public class EsgGptPredictionServiceImpl implements IEsgGptPredictionService {

  private final IESGParameterService esgParameterService;
  private final IMetricTemplateInstanceService metricTemplateInstanceService;
  private final AIUserService userService;
    private final AiClientProperties aiClientProperties;
    private final IAiChatService<OpenAiTextRequestDto> aiChatService;
  private final IPromptBuilderService promptBuilderService;
  private final IAiChatService<GeminiRequestDto> geminiApiService;
  private final IDealService dealService;
  private final IESGService esgService;
  private final ChatClient simpleChatClient;

  @Override
  public APSValuationDto analyseEsgUsingAi(Long dealId, APSValuationDto apsValuation, Principal principal){
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    //deal service not deal repository
    Deal deal = dealService.getDealById(dealId);
    Language language = userService.getLanguageByPrincipal(principal);
    EsgPredictionDataDto data = new EsgPredictionDataDto();
    FicheESGDto ficheESGDto;
    try{
      ficheESGDto = esgService.getFiche(dealId, null);
    }catch(Exception e){
      throw new IllegalArgumentException("Could not get fiche",e);
    }
    // Populate prediction data
    setImpactData(deal, data);
    setCompanyInfo(dealId, data);
    setASDG(ficheESGDto, data);
    setAPS(data, apsValuation);
    setEnhancements(ficheESGDto, data);
    setCertifications(ficheESGDto, data);

    String esgData = promptBuilderService.convertToJson(data);
    String userPrompt = """
        Available Data:
        %s""".formatted(esgData);

    APSValuationDto apsResponse = switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
      case QUEST_AI -> getResponseFromQuestAi(userPrompt, language);
      case GEMINI -> getResponseFromGemini(userPrompt, language);
      case OPEN_AI -> getResponseFromOpenAi(userPrompt,language);
    };

    assert apsResponse != null;
    setAPSPickedTrue(apsResponse);
    return apsResponse;

  }

  private APSValuationDto getResponseFromGemini(String userPrompt, Language language) {
    log.info("[Gemini] Starting APS valuation generation using Gemini");

    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.esgAPSRiskAndOpportunityPredictions, language);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    String response= geminiApiService.sendRequest(request);
    return promptBuilderService.parseJsonToEntity(response, APSValuationDto.class);
  }

  private APSValuationDto getResponseFromOpenAi(String userPrompt, Language language) {
    log.info("[OpenAI] Starting APS valuation generation using OpenAI");
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.esgAPSRiskAndOpportunityPredictions, language);
    OpenAiTextRequestDto request = aiChatService.buildRequest(systemPrompt, userPrompt);
    String response = aiChatService.sendRequest(request);
    return promptBuilderService.parseJsonToEntity(response, APSValuationDto.class);
  }

  private APSValuationDto getResponseFromQuestAi(String userPrompt, Language language){
    log.info("[QuestAI] Starting APS valuation generation using Spring AI");
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.esgAPSRiskAndOpportunityPredictions, language);
    String response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().content();
    assert response != null;
    log.info("[QuestAI] APS valuation generation completed successfully");
    return promptBuilderService.parseJsonToEntity(response, APSValuationDto.class);


  }

  /**
   * Extracts all selected Sustainable Development Goals (SDGs) from the ESG fiche
   * using reflection on {@link ASDGDto} and adds them to the prediction data.
   */
  private void setASDG(FicheESGDto ficheESGDto, EsgPredictionDataDto data) {
    List<String> asdgList = new ArrayList<>();

    ASDGDto asdgDto = ficheESGDto.getAsdg();
    if (asdgDto == null) {
      data.setApplicableSustainableDevelopmentGoals(new ArrayList<>());
      log.warn("ASDGDto is null for ficheESGDto");
      return;
    }

    Method[] methods = ASDGDto.class.getDeclaredMethods();
    for (Method method : methods) {
      if (method.getName().startsWith("get") && method.getReturnType() == Boolean.class) {
        try {
          Boolean value = (Boolean) method.invoke(asdgDto);
          if (Boolean.TRUE.equals(value)) { // null-safe check
            String attributeName = method.getName().substring(3);
            attributeName = Character.toLowerCase(attributeName.charAt(0)) + attributeName.substring(1);
            asdgList.add(attributeName);
          }
        } catch (Exception e) {
          throw new RuntimeException("Failed to invoke ASDG getter " + method.getName(), e);
        }
      }
    }

    data.setApplicableSustainableDevelopmentGoals(asdgList);
  }

  /**
   * Populates the list of ESG certifications from the fiche into the prediction data.
   * Handles null lists safely.
   */
  private void setCertifications(FicheESGDto ficheESGDto, EsgPredictionDataDto data) {
    List<EsgCertification> certificationList = new ArrayList<>();
    if (ficheESGDto.getCertifications() == null) {
      data.setCertifications(List.of());
      log.warn("EsgCertifications are null for ficheESGDto");
      return;
    }
    ficheESGDto.getCertifications().forEach(certif -> {
      EsgCertification certification = new EsgCertification();
      certification.setCertificationName(certif.getName());
      if (certif.getYear() != null) {
        certification.setCertificationYear(certif.getYear().toString());
      }
      if (certif.getPlanned() != null) {
        certification.setIsCertificationPlanned(certif.getPlanned().toString());
      }
      if (certif.getFutureYear() != null) {
        certification.setCertificationFutureYear(certif.getFutureYear().toString());
      }
      certificationList.add(certification);
    });
    data.setCertifications(certificationList);
  }

  /**
   * Adds ESG enhancement actions from the fiche to the prediction data.
   * Handles null lists safely.
   */
  private void setEnhancements(FicheESGDto ficheESGDto, EsgPredictionDataDto data) {
    List<EsgEnhancement> enhancementList = new ArrayList<>();
    if (ficheESGDto.getEnhancements() == null) {
      data.setEnhancements(enhancementList);
      log.warn("EsgEnhancements is null for ficheESGDto");
      return;
    }
    ficheESGDto.getEnhancements().forEach((enhancement) -> {
      EsgEnhancement esgEnhancement = new EsgEnhancement();
      esgEnhancement.setEnhancementType(enhancement.getType().getValue());
      esgEnhancement.setEnhancementDescription(enhancement.getDescription());
      enhancementList.add(esgEnhancement);
    });
    data.setEnhancements(enhancementList);
  }

  /**
   * Extracts the picked Performance Standards (APS) from the APSValuationDto
   * and adds them to the prediction data.
   */
  private void setAPS(EsgPredictionDataDto data, APSValuationDto apsValuationDto) {
    List<String> apsList = new ArrayList<>();
//    APSValuationDto apsValuationDto = ficheESGDto.getApsValuation();
    if (apsValuationDto.getBioConvAndSustNatResMan().getPicked()) {
      apsList.add("bioConvAndSustNatResMan");
    }
    if (apsValuationDto.getCommHealthSafeSec().getPicked()) {
      apsList.add("commHealthSafeSec");
    }
    if (apsValuationDto.getCulturalHeritage().getPicked()) {
      apsList.add("culturalHeritage");
    }
    if (apsValuationDto.getIndigenousPeoples().getPicked()) {
      apsList.add("indigenousPeoples");
    }
    if (apsValuationDto.getLabAndworkCond().getPicked()) {
      apsList.add("labAndworkCond");
    }
    if (apsValuationDto.getLandAquiAndInvolReset().getPicked()) {
      apsList.add("landAquiAndInvolReset");
    }
    if (apsValuationDto.getPollPrevent().getPicked()) {
      apsList.add("pollPrevent");
    }
    if (apsValuationDto.getSocialAndEnvirAssess().getPicked()) {
      apsList.add("socialAndEnvirAssess");
    }
    data.setApplicablePerformanceStandards(apsList);
  }

  /**
   * Loads company name and sector information from ESG parameters
   * and populates the prediction data.
   */
  private void setCompanyInfo(Long dealId, EsgPredictionDataDto data){
    try {
      FicheESGParametersDto ficheESGParametersDto = esgParameterService.getFicheParameters(dealId, null);
      EsgCompanyInfo companyInfo = new EsgCompanyInfo();
      companyInfo.setCompanyName(ficheESGParametersDto.getCompanyName());
      List<String> primarySectors = new ArrayList<>();
      List<String> secondarySectors = new ArrayList<>();
      ficheESGParametersDto.getSector().forEach(sector -> primarySectors.add(sector.getName()));
      ficheESGParametersDto.getGroupIndustry().forEach(sector -> secondarySectors.add(sector.getName()));
      companyInfo.setPrimarySectors(String.join(", ", primarySectors));
      companyInfo.setSecondarySectors(String.join(", ", secondarySectors));
      data.setCompanyInfo(companyInfo);
    }catch (Exception e){
      throw new IllegalArgumentException("CompanyInfo cannot be null");
    }
  }

  /**
   * Loads the "Impact Data" metrics summary of the company and sets it
   * in the prediction data object.
   */
  private void setImpactData(Deal deal, EsgPredictionDataDto data) {
    data.setImpactData(metricTemplateInstanceService.getMetricsSummary(deal.getCompany().getId(), "Impact Data"));
  }

  /**
   * Marks all APS fields in the APSValuationDto as picked to ensure
   * AI-generated APS items are considered selected by default.
   */
  private void setAPSPickedTrue(APSValuationDto apsResponse) {
    if (apsResponse.getBioConvAndSustNatResMan() != null) {
      apsResponse.getBioConvAndSustNatResMan().setPicked(true);
    }
    if (apsResponse.getCommHealthSafeSec() != null) {
      apsResponse.getCommHealthSafeSec().setPicked(true);
    }
    if (apsResponse.getCulturalHeritage() != null) {
      apsResponse.getCulturalHeritage().setPicked(true);
    }
    if (apsResponse.getIndigenousPeoples() != null) {
      apsResponse.getIndigenousPeoples().setPicked(true);
    }
    if (apsResponse.getLabAndworkCond() != null) {
      apsResponse.getLabAndworkCond().setPicked(true);
    }
    if (apsResponse.getLandAquiAndInvolReset() != null) {
      apsResponse.getLandAquiAndInvolReset().setPicked(true);
    }
    if (apsResponse.getPollPrevent() != null) {
      apsResponse.getPollPrevent().setPicked(true);
    }
    if (apsResponse.getSocialAndEnvirAssess() != null) {
      apsResponse.getSocialAndEnvirAssess().setPicked(true);
    }
  }
}
