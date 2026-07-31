package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundValuationInsightDataDto;
import com.africinvest.erp.dto.fund.FundValuationInsightDataDto.FundDetails;
import com.africinvest.erp.dto.fund.FundValuationInsightDataDto.Valuation;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Fund.IFundValuationInsightService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.prompt.OpenAiPrompt;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Field;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundValuationInsightServiceImpl implements IFundValuationInsightService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final FundRepository fundRepository;
  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final ValuationHistoryRepository valuationRepository;
  private final ParameterMapper parameterMapper;
  private final IAiInsightsService aiInsightsService;
  private final AIUserService userService;
  private final IPromptBuilderService promptBuilderService;

  @Override
  public String generateFundValuationInsight(Long fundId, Principal principal) throws JsonProcessingException {
    Language language = userService.getLanguageByPrincipal(principal);
    AiInsight aiInsight = aiInsightsService.findAiInsightsByEntityIdAndLanguageAndEntityType(fundId, language,
        AiInsightEntityTypeEnum.FUND_VALUATION);
    String fundValuationAnalysis = "";
    if (aiInsight != null) {
      if (aiInsightsService.isOutdatedInsight(aiInsight.getId())) {
        fundValuationAnalysis = generateFundValuationAnalysis(fundId, language);
        aiInsightsService.updateAiAnalysisContent(aiInsight.getId(), fundValuationAnalysis);
      } else {
        fundValuationAnalysis = aiInsight.getAnalysisContent();
      }
    } else {
      fundValuationAnalysis = generateFundValuationAnalysis(fundId, language);
      aiInsightsService.createAiInsights(fundId, fundValuationAnalysis, AiInsightEntityTypeEnum.FUND_VALUATION, language);
    }
    return fundValuationAnalysis;
  }

  private String generateFundValuationAnalysis(Long fundId, Language language) {
    String stringifiedGptRequest;
    ObjectMapper objectMapper = new ObjectMapper();
    FundValuationInsightDataDto data = new FundValuationInsightDataDto();
    setGptDataValuation(data, fundId);
    setGptDataFundDetails(data, fundId);
    try {
      stringifiedGptRequest = objectMapper.writeValueAsString(data);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }

    String systemPrompt = OpenAiPrompt.fundValuationAnalysesSystemPrompt;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
    String userPrompt = getUserPrompt(stringifiedGptRequest);

    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);
  }

  private List<Valuation> convertvaluationHistoryListToInsightValuationList(List<ValuationHistory> valuationHistoryList) {
    List<Valuation> insightValuationList = new ArrayList<>();
    valuationHistoryList.forEach(valuationHistory -> {
      Valuation insightValuation = convertValuationHistoryToInsightValuationObject(valuationHistory);
      insightValuationList.add(insightValuation);
    });
    return insightValuationList;
  }

  private Valuation convertValuationHistoryToInsightValuationObject(ValuationHistory valuationHistory) {
    Valuation valuation = new Valuation();
    try {
      for (Field field : ValuationHistory.class.getDeclaredFields()) {
        field.setAccessible(true);
        Object value = field.get(valuationHistory);
        valuation.setName(field.getName());
        valuation.setValue(value != null ? value.toString() : null);
      }
    } catch (IllegalAccessException e) {
      logger.error("An error occurred", e);
    }

    return valuation;
  }

  private void setGptDataValuation(FundValuationInsightDataDto data, Long fundId) {
    List<ValuationHistory> valuationHistory = valuationRepository.getValuationHistory(fundId);
    data.setValuations(convertvaluationHistoryListToInsightValuationList(valuationHistory));
  }

  private void setGptDataFundDetails(FundValuationInsightDataDto data, Long fundId) {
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
        "Please provide a comprehensive analysis, including detailed insights on the fund performance, based on the following fund information:\n"
            + "-----------------------------------------\n"
            + stringifiedGptRequest
            + "\n"
            + "-----------------------------------------";
  }
}
