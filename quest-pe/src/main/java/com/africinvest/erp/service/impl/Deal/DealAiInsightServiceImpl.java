package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.config.propertiesConfig.AiClientProperties;
import com.africinvest.erp.converters.mappers.DealCompanyMapper;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.ai.AiProvider;
import com.africinvest.erp.dto.ai.gemini.GeminiRequestDto;
import com.africinvest.erp.dto.ai.openAi.OpenAiTextRequestDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.dto.deal.overview.CompanySizeDto;
import com.africinvest.erp.dto.deal.overview.DealDataModelDto;
import com.africinvest.erp.dto.deal.overview.DealModelDTO;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.service.Deal.IDealAiInsightService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceService;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.ai.client.IQuestAiClient;
import com.africinvest.erp.service.api.IAiChatService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import com.africinvest.utils.prompt.AiPrompt;
import com.africinvest.utils.prompt.OpenAiPrompt;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.africinvest.utils.prompt.QuestAiPrompt;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.LazyInitializer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
/**
 * Service implementation for generating AI-driven insights for deals.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Fetch deal data and transform it into structured DTOs.</li>
 *   <li>Build system and user prompts for AI providers (OpenAI, Quest AI, Gemini).</li>
 *   <li>Call AI clients to generate analysis content.</li>
 *   <li>Cache, update, and persist AI insights via {@link IAiInsightsService}.</li>
 * </ul>
 * </p>
 *
 * <p>
 * This service ensures that insights are up-to-date and handles multiple AI providers.
 * It prepares data including metrics, valuation, key figures, and financial structure.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>
 * {@code
 * String analysis = dealAiInsightService.analyseDeal(dealId, principal, AiProvider.OPEN_AI);
 * }
 * </pre>
 * </p>
 */
@Service
public class DealAiInsightServiceImpl implements IDealAiInsightService {
  private final IDealService dealService;
  private final IMetricTemplateInstanceService metricTemplateInstanceService;
  private final DealCompanyMapper dealCompanyMapper;
  private final IAiInsightsService aiInsightsService;
  private final AIUserService userService;
  private final IAiChatService<OpenAiTextRequestDto> openAiApiService;
  private final IAiChatService<GeminiRequestDto> geminiApiService;
  private final IPromptBuilderService promptBuilderService;
  private final IQuestAiClient aiClient;
  private final AiClientProperties aiClientProperties;
  private final DealMapper dealMapper;
  private final ChatClient simpleChatClient;
  public DealAiInsightServiceImpl(IDealService dealService,
                                  IMetricTemplateInstanceService metricTemplateInstanceService, DealCompanyMapper dealCompanyMapper,
                                  IAiInsightsService aiInsightsService, AIUserService userService, IAiChatService<OpenAiTextRequestDto> openAiApiService, IAiChatService<GeminiRequestDto> geminiApiService,
                                  IPromptBuilderService promptBuilderService, IQuestAiClient aiClient, AiClientProperties aiClientProperties, DealMapper dealMapper, ChatClient simpleChatClient) {
      this.dealService = dealService;
    this.metricTemplateInstanceService = metricTemplateInstanceService;
    this.dealCompanyMapper = dealCompanyMapper;
    this.aiInsightsService = aiInsightsService;
    this.userService = userService;
    this.openAiApiService = openAiApiService;
      this.geminiApiService = geminiApiService;
      this.promptBuilderService = promptBuilderService;
      this.aiClient = aiClient;
      this.aiClientProperties = aiClientProperties;
      this.dealMapper = dealMapper;
      this.simpleChatClient = simpleChatClient;
  }

  @Override
  public AiInsightDTO analyseDeal(Long dealId, Principal principal) {
    AiProvider aiProvider = aiClientProperties.getAiProvider();
    Language language = userService.getLanguageByPrincipal(principal);
    AiInsightDTO aiInsightDTO =
            aiInsightsService.getAiInsightsByEntityIdAndLanguageAndEntityType(
                    dealId, language, AiInsightEntityTypeEnum.DEAL);
    if (aiInsightDTO != null && !aiInsightsService.isOutdatedInsight(aiInsightDTO.getId())) {
      return aiInsightDTO;
    }
    String dealAnalysis = generateDealAnalysis(dealId, language, aiProvider);
    if (aiInsightDTO != null) {
      return aiInsightsService.updateAiAnalysisContent(aiInsightDTO.getId(), dealAnalysis);
    }
    return aiInsightsService.createAiInsights(
            dealId, dealAnalysis, AiInsightEntityTypeEnum.DEAL, language);
  }

  private String generateDealAnalysis(Long dealId, Language language, AiProvider aiProvider) {
    Deal deal = dealService.getDealById(dealId);
    DealDataModelDto dealdata = dealMapper.dealToDealDataModelDto(deal);
    DealModelDTO data = new DealModelDTO();
    if (deal != null) {
      setDealInfo(dealdata, data);

      setMetrics(deal, data);
//      set valuation at entry
      setValuationAtEntry(deal, data);
      //set key figures
      setValuationKeyFigures(deal, data);
      //set deal financial structure
      setDealFinancialStructure(deal, data);
    }

    String dealData = promptBuilderService.convertToJson(data);
    String userPrompt = """
        Available Data:
        %s""".formatted(dealData);

      return switch (aiProvider != null ? aiProvider : AiProvider.OPEN_AI) {
        case QUEST_AI -> getResponseFromQuestAi(userPrompt, language);
        case GEMINI -> getResponseFromGemini(userPrompt, language); // not yet implemented
        case OPEN_AI -> getResponseFromOpenAi(userPrompt, language);
      };
  }

  private void setDealInfo(DealDataModelDto dealdata, DealModelDTO data) {
    data.setDealData(dealdata);
  }

  private String getResponseFromGemini(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.DEAL_ANALYSIS_PROMPT, language);
    GeminiRequestDto request = geminiApiService.buildRequest(systemPrompt, userPrompt);
    return geminiApiService.sendRequest(request);
  }

  private String getResponseFromQuestAi(String userPrompt, Language language) {
    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.DEAL_ANALYSIS_PROMPT, language);
    String response = simpleChatClient.prompt(systemPrompt).user(userPrompt).call().content();
    assert response != null;
    return response;
  }

  private String getResponseFromOpenAi(String userPrompt,Language language) {

    String systemPrompt = promptBuilderService.addLanguageToSystemPrompt(AiPrompt.DEAL_ANALYSIS_PROMPT, language);
    OpenAiTextRequestDto request = openAiApiService.buildRequest(systemPrompt, userPrompt);
    return openAiApiService.sendRequest(request);

  }

  private Object getHibernateProxyTarget(Object proxy) {
    if (proxy instanceof HibernateProxy hibernateProxy) {
      LazyInitializer lazyInitializer = hibernateProxy.getHibernateLazyInitializer();
      return lazyInitializer.getImplementation();
    }
    return proxy;
  }

  private void setDealFinancialStructure(Deal deal, DealModelDTO data) {
    List<DealFinancialStructureDTO> dealFinancialStructureDTOList = new ArrayList<>();
    deal.getIcApprovals().forEach(icApproval -> {
      if (icApproval.getIcApprovalInstrumentType() != null) {
        Object target = getHibernateProxyTarget(icApproval.getIcApprovalInstrumentType());
        if (target instanceof ICApprovalInstrumentType type && icApproval.getLcyValue() != null) {
          dealFinancialStructureDTOList.add(
              new DealFinancialStructureDTO(type.getValue(), icApproval.getLcyValue().toString()));
        }
      }
    });
    data.setDealFinancialStructureDTO(dealFinancialStructureDTOList);
  }

  private void setValuationAtEntry(Deal deal, DealModelDTO data) {
    List<ValuationAtEntryDTO> valuationAtEntryList = new ArrayList<>();
    if (deal.getCustomValuationAtEntry() != null) {
      deal.getCustomValuationAtEntry().getCustomFieldValues().forEach(customFieldValue -> {
        if (!customFieldValue.getValues().isEmpty()) {
          String value = customFieldValue.getValues().get(0).getValue();

          if (value != null) {
            ValuationAtEntryDTO valuationAtEntry = new ValuationAtEntryDTO();
            valuationAtEntry.setValuationName(customFieldValue.getCustomField().getFieldName());
            valuationAtEntry.setValuationValue(value);
            valuationAtEntryList.add(valuationAtEntry);
          }
        }
      });
    }

    if (deal.getPremoneyEval() != null) {
      ValuationAtEntryDTO preMoneyEval = new ValuationAtEntryDTO("Pre-money", deal.getPremoneyEval().toString());
      valuationAtEntryList.add(preMoneyEval);
    }
    if (deal.getPostmoneyEval() != null) {
      ValuationAtEntryDTO postMoneyEval = new ValuationAtEntryDTO("Post-money", deal.getPostmoneyEval().toString());
      valuationAtEntryList.add(postMoneyEval);
    }
    if (deal.getPriceEarning() != null) {
      ValuationAtEntryDTO priceEarning = new ValuationAtEntryDTO("P/E", deal.getPriceEarning().toString());
      valuationAtEntryList.add(priceEarning);
    }
    if (deal.getPriceToBook() != null) {
      ValuationAtEntryDTO priceToBook = new ValuationAtEntryDTO("P/B", deal.getPriceToBook().toString());
      valuationAtEntryList.add(priceToBook);
    }

    data.setValuationAtEntry(valuationAtEntryList);
  }

  private void setValuationKeyFigures(Deal deal, DealModelDTO data) {
    List<ValuationKeyFiguresDTO> valuationKeyFigures = new ArrayList<>();
    CompanySizeDto companySizeDto = dealCompanyMapper.dealToCompanySizeDto(deal);
    if (companySizeDto != null) {
      if (companySizeDto.getAsOfDate() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("As of date", new Date(companySizeDto.getAsOfDate()).toString()));
      }
      if (companySizeDto.getRevenue() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Revenues", companySizeDto.getRevenue().toString()));
      }
      if (companySizeDto.getEbitda() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("EBITDA", companySizeDto.getEbitda().toString()));
      }

      if (companySizeDto.getNetIncome() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Net income", companySizeDto.getNetIncome().toString()));
      }

      if (companySizeDto.getNetEquity() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Net equity", companySizeDto.getNetEquity().toString()));
      }

      if (companySizeDto.getNetDebt() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Net debt", companySizeDto.getNetDebt().toString()));
      }

      if (companySizeDto.getTotalAssets() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Total assets", companySizeDto.getTotalAssets().toString()));
      }

      if (companySizeDto.getSalaries() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Salaries", companySizeDto.getSalaries().toString()));
      }

      if (companySizeDto.getNumberOfEmployees() != null) {
        valuationKeyFigures.add(new ValuationKeyFiguresDTO("Nb of employees", companySizeDto.getNumberOfEmployees().toString()));
      }
    }
    if (deal.getCustomKeyFigures() != null) {
      deal.getCustomKeyFigures().getCustomFieldValues().forEach(customFieldValue -> valuationKeyFigures.add(
          new ValuationKeyFiguresDTO(customFieldValue.getCustomField().getFieldName(), customFieldValue.getValues().get(0).getValue())));
    }
    data.setValuationKeyFigures(valuationKeyFigures);
  }

  private void setMetrics(Deal deal, DealModelDTO data) {
    data.setMetrics(metricTemplateInstanceService.getMetricsSummary(deal.getCompany().getId(), "null"));
  }

}
