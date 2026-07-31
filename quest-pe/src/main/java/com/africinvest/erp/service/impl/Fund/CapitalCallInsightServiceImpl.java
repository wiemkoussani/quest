package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.CapitalCallAndDistMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.cashflow.CapitalCallInsightDto;
import com.africinvest.erp.dto.cashflow.CapitalCallInsightDto.CapitalCallAndDistGpt;
import com.africinvest.erp.dto.cashflow.CapitalCallInsightDto.FundDetails;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Fund.ICapitalCallInsightService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CapitalCallInsightServiceImpl implements ICapitalCallInsightService {

  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final FundRepository fundRepository;
  private final ParameterMapper parameterMapper;
  private final AIUserService userService;
  private final IAiInsightsService aiInsightsService;
  private final CapitalCallAndDistRepository capitalCallRepo;
  private final CapitalCallAndDistMapper capitalCallAndDistMapper;
  private final IPromptBuilderService promptBuilderService;


  @Override
  public String analyseCapitalCallAndDistributionsUsingGpt(Long fundId, Principal principal)
      throws JsonProcessingException {

    Language language = userService.getLanguageByPrincipal(principal);
    AiInsight aiInsight = aiInsightsService.findAiInsightsByEntityIdAndLanguageAndEntityType(fundId, language,
        AiInsightEntityTypeEnum.CAPITALCALL);
    String capitalCallAnalysis = "";
    if (aiInsight != null) {
      if (aiInsightsService.isOutdatedInsight(aiInsight.getId())) {
        capitalCallAnalysis = generateCapitalCallAnalysis(fundId, language);
        aiInsightsService.updateAiAnalysisContent(aiInsight.getId(), capitalCallAnalysis);
      } else {
        capitalCallAnalysis = aiInsight.getAnalysisContent();
      }
    } else {
      capitalCallAnalysis = generateCapitalCallAnalysis(fundId, language);
      aiInsightsService.createAiInsights(fundId, capitalCallAnalysis, AiInsightEntityTypeEnum.CAPITALCALL, language);
    }
    return capitalCallAnalysis;

  }

  private String generateCapitalCallAnalysis(Long fundId, Language language) {
    CapitalCallInsightDto data = new CapitalCallInsightDto();
    ObjectMapper objectMapper = new ObjectMapper();
    String stringifiedGptRequest;
    //set company info data
    setGptDataFundDetails(data, fundId);
    //set capital call and distributions list
    setCapitalCallList(fundId, data);

    try {
      stringifiedGptRequest = objectMapper.writeValueAsString(data);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }

    String systemPrompt = OpenAiPrompt.capitalCallInsightSystemPrompt;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
    String userPrompt = getUserPrompt(stringifiedGptRequest);

    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);
  }

  private void setCapitalCallList(Long fundId, CapitalCallInsightDto data) {
    List<CapitalCallAndDist> capitalCallAndDistList = capitalCallRepo.findByFundIdOrderByDateAsc(fundId);
    List<CapitalCallAndDistGpt> capitalCallAndDistGpts = capitalCallAndDistMapper.capitalCallAndDistListToCapitalCallAndDistGptList(
        capitalCallAndDistList);
    data.setCapitalCallAndDistributionsGptList(capitalCallAndDistGpts);
  }

  private void setGptDataFundDetails(CapitalCallInsightDto data, Long fundId) {
    Fund fund = fundRepository.findById(fundId).orElse(null);
    if (fund != null) {
      FundDetails fundDetails = new FundDetails();
      fundDetails.setName(fund.getName());
      if (fund.getFundStatus() != null) {
        fundDetails.setStatus(fund.getFundStatus().getValue());
      }
      ParameterDto fundType = parameterMapper.parameterToParameterDto(fund.getFundType());
      if (fundType != null) {
        fundDetails.setType(fundType.getValue());
      }
      ParameterDto fundLegalForm = parameterMapper.parameterToParameterDto(fund.getLegalForm());
      if (fundLegalForm != null) {
        fundDetails.setLegalForm(fundLegalForm.getValue());
      }
      data.setFundDetails(fundDetails);
    }
  }

  private String getUserPrompt(String stringifiedGptRequest) {
    return
        "Based on the following data, provide insightful analysis of the capital call and distributions:\n"
            + "-----------------------------------------\n"
            + stringifiedGptRequest
            + "\n"
            + "-----------------------------------------\n";
  }

}
