package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.ai.questAi.AiMode;
import com.africinvest.erp.dto.ai.questAi.Prompt;
import com.africinvest.erp.dto.ai.questAi.QuestAiRequest;
import com.africinvest.erp.dto.ai.questAi.QuestAiResponse;
import com.africinvest.erp.dto.cashflow.CashflowFieldSingularValueModelDTO;
import com.africinvest.erp.dto.cashflow.CashflowFieldValueModelDTO;
import com.africinvest.erp.dto.cashflow.FundCashflowModelDTO;
import com.africinvest.erp.dto.cashflow.CashflowModelDTO;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.esg.EsgPredictionDataDto.EsgCompanyInfo;
import com.africinvest.erp.dto.esg.FicheESGParametersDto;
import com.africinvest.erp.dto.position.PositionModelDTO;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Fund.ICashflowInsightService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Parameter.IESGParameterService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.position.IPositionService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;

import com.africinvest.utils.prompt.AiPrompt;
import com.africinvest.utils.prompt.OpenAiPrompt;
import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.africinvest.utils.prompt.QuestAiPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CashflowInsightServiceImpl implements ICashflowInsightService {

  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final IESGParameterService esgParameterService;
    private final AIUserService userService;
  private final DealRepository dealRepository;
  private final IAiInsightsService aiInsightsService;
    private final IFundCashflowService fundCashflowService;
  private final IPositionService positionService;
  private final IPromptBuilderService promptBuilderService;
  private final IAiChatService<GeminiRequestDto> geminiApiService;
  private final AiClientProperties aiClientProperties;
  private final ChatClient simpleChatClient;

  @Override
  public AiInsightDTO analyseCashflowUsingAi(Long dealId, Long fundId, Principal principal){

    AiProvider aiProvider = aiClientProperties.getAiProvider();


    Language language = userService.getLanguageByPrincipal(principal);
    AiInsightDTO aiInsightDTO = aiInsightsService.getAiInsightsByEntityIdAndLanguageAndEntityType(dealId, language,
          AiInsightEntityTypeEnum.CASHFLOW);

    // Return existing valid insight
    if (aiInsightDTO != null && !aiInsightsService.isOutdatedInsight(aiInsightDTO.getId())) {
      return aiInsightDTO;
    }

    // Generate new analysis
    String cashflowAnalysis = generateCashflowAnalysis(dealId,fundId, language, aiProvider);

    // Update or create based on existence
    if (aiInsightDTO != null) {
      return aiInsightsService
              .updateAiAnalysisContent(aiInsightDTO.getId(), cashflowAnalysis);
    }

    return aiInsightsService
            .createAiInsights(dealId, cashflowAnalysis, AiInsightEntityTypeEnum.CASHFLOW, language);

  }


  private String generateCashflowAnalysis(Long dealId, Long fundId, Language language,AiProvider aiProvider){
    CashflowModelDTO cashflowModelDTO = new CashflowModelDTO();
    //set company info data
    setCompanyInfo(dealId, cashflowModelDTO);
    //set cashflow list
    setCashflowList(dealId, fundId, cashflowModelDTO);

    setCashflowPosition(dealId, cashflowModelDTO);

    String cashflowData = promptBuilderService.convertToJson(cashflowModelDTO);
    String userPrompt = """
        Available Data:
        %s""".formatted(cashflowData);


    String aiResponse = switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
      case QUEST_AI -> getResponseFromQuestAi(userPrompt, language);
      case GEMINI -> getResponseFromGemini(userPrompt, language);
      case OPEN_AI -> getResponseFromOpenAi(userPrompt, language);
    };
  return aiResponse;
  }
  private String getResponseFromQuestAi(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.cashflowInsightSystemPrompt, language);
    String response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().content();
    assert response != null;
    return response;
  }

  private String getResponseFromGemini(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.cashflowInsightSystemPrompt, language);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    return geminiApiService.sendRequest(request);
  }

  private String getResponseFromOpenAi(String userPrompt, Language language) {
    String systemPrompt = AiPrompt.cashflowInsightSystemPrompt;
    systemPrompt = promptBuilderService.addLanguageToSystemPrompt(systemPrompt, language);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);
  }

  private void setCashflowPosition(Long dealId, CashflowModelDTO data) {
    if (data == null) {
      throw new IllegalArgumentException("CashflowInsightDto cannot be null");
    }

    PositionModelDTO positionDto = positionService.getGlobalPositionDTO(dealId);
    if (positionDto != null) {
      data.setGlobalPosition(positionDto.toCleanModelMap());
    }
  }


//add the try catch exceptions
  private void setCompanyInfo(Long dealId, CashflowModelDTO data){
    FicheESGParametersDto ficheESGParametersDto;
    try{
      ficheESGParametersDto = esgParameterService.getFicheParameters(dealId, null);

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

  private void setCashflowList(Long dealId, Long fundId, CashflowModelDTO data) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Long companyId = deal.getCompany().getId();
      List<FundCashflowModelDTO> fundCashflows = fundCashflowService.getFundCashflowsWithFinalFields(fundId, companyId);
      Map<String,Object> flattenedCashflows =flatten(fundCashflows);
      data.setCashflowList(flattenedCashflows);
    }
  }

public Map<String, Object> flatten(List<FundCashflowModelDTO> cashflowList) {

  Map<String, Object> flattened = new LinkedHashMap<>();

  if (cashflowList == null) return flattened;

  int index = 1;

  for (FundCashflowModelDTO cashflow : cashflowList) {

    Map<String, Object> fieldMap = new LinkedHashMap<>();

    // ------- STATIC FIELDS -------
    if (cashflow.getInstrument() != null && cashflow.getInstrument().getCurrency() != null) {
      putIfValid(fieldMap, "Instrument Currency",
              cashflow.getInstrument().getCurrency().getName());
    }

    if(cashflow.getFund() != null) {
      putIfValid(fieldMap, "Fund Name", cashflow.getFund().getName());
    }
    if (cashflow.getTransactionNature() != null ) {
      putIfValid(fieldMap, "Transaction Nature", cashflow.getTransactionNature().getCode());

    }
    putIfValid(fieldMap, "Exit Type", valueOf(cashflow.getExitType()));
    putIfValid(fieldMap, "Valuation Method", valueOf(cashflow.getValuationMethod()));
    putIfValid(fieldMap, "Cashflow Stage", valueOf(cashflow.getCashflowStage()));
    putIfValid(fieldMap, "Options", valueOf(cashflow.getOptions()));

    if (cashflow.getLoan() != null) {
      putIfValid(fieldMap, "Loan Amount",
              cashflow.getLoan().getAmount());
    }

    putIfValid(fieldMap, "Amount In Fcy", cashflow.getAmountInFcy());
    putIfValid(fieldMap, "Amount In Lcy", cashflow.getAmountInLcy());
    putIfValid(fieldMap, "Exchange Rate", cashflow.getExchangeRate());
    putIfValid(fieldMap, "Number Of Shares", cashflow.getNumberOfShares());
    putIfValid(fieldMap, "Price Per Share", cashflow.getPricePerShare());
    putIfValid(fieldMap, "Nominal Value", cashflow.getNominalValue());
    putIfValid(fieldMap, "Avg Cost Price Per Share", cashflow.getAverageCostPricePerShare());
    putIfValid(fieldMap, "Balance Loan", cashflow.getBalanceLoan());
    putIfValid(fieldMap, "Number Of CB", cashflow.getNumberOfCB());
    putIfValid(fieldMap, "Price Per CB", cashflow.getPricePerCB());
    putIfValid(fieldMap, "Pre Money Valuation", cashflow.getPreMoneyValuation());
    putIfValid(fieldMap, "Post Money Valuation", cashflow.getPostMoneyValuation());
    putIfValid(fieldMap, "EBITDA Multiple", cashflow.getEbitdaMultiple());
    putIfValid(fieldMap, "Year Of Reference", cashflow.getYearOfReference());
    putIfValid(fieldMap, "PER", cashflow.getPer());
    putIfValid(fieldMap, "Price To Book", cashflow.getPriceToBook());
    putIfValid(fieldMap, "Amount Invested In SPV", cashflow.getAmountInvestedInSPV());
    putIfValid(fieldMap, "Realized", cashflow.getRealized());
    putIfValid(fieldMap, "Calculation Method",
            cashflow.getCalculationMethod() != null ?
                    cashflow.getCalculationMethod().name() : null);

    // ------- DYNAMIC FIELDS -------
    if (cashflow.getCashflowFieldValues() != null) {
      for (CashflowFieldValueModelDTO fieldValue : cashflow.getCashflowFieldValues()) {
        if (fieldValue == null || fieldValue.getCashflowField() == null) continue;

        CashflowFieldTypeEnum fieldType = fieldValue.getCashflowField().getFieldType();
        if(fieldType == null || fieldType == CashflowFieldTypeEnum.FILE) continue;
        String label = fieldValue.getCashflowField().getLabel();
        if (label == null || label.isBlank()) continue;

        for (CashflowFieldSingularValueModelDTO singular : fieldValue.getValues()) {
          if (singular == null) continue;

          if(fieldType == CashflowFieldTypeEnum.MULTICURRENCY && singular.getAmountValue() != null &&
                  singular.getAmountValue().getAmountIC() != null){
            fieldMap.put(label + " Instrument Currency Amount",
                    singular.getAmountValue().getAmountIC());
          }else if (singular.getValue() != null ) {
            fieldMap.put(label, singular.getValue());
          }

        }
      }
    }

    // ---- Put this cashflow under its own key ----
    flattened.put("cashflow " + index, fieldMap);

    index++;
  }

  return flattened;
}

  private String valueOf(ParameterModelDTO p) {
    return p != null ? p.getValue() : null;
  }

  private void putIfValid(Map<String, Object> map, String key, Object value) {
    if (value == null) return;
    map.put(key, value);
  }



}
