package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.converters.mappers.ai.AiInsightMapper;
import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.deliverable.AiInsightsRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import java.util.*;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;

@Service
public class AiInsightsServiceImpl implements IAiInsightsService {

  private final AiInsightsRepository aiInsightsRepository;
  private final AiInsightMapper aiInsightMapper;

  public AiInsightsServiceImpl(AiInsightsRepository aiInsightsRepository, AiInsightMapper aiInsightMapper) {
    this.aiInsightsRepository = aiInsightsRepository;
      this.aiInsightMapper = aiInsightMapper;
  }

  @Transactional
  public AiInsightDTO createAiInsights(Long entityId, String analysisContent, AiInsightEntityTypeEnum entityType, Language language) {
    AiInsight aiInsight = new AiInsight(entityId, new Date(), new Date(), analysisContent, entityType, language);
    return aiInsightMapper.toDto(aiInsightsRepository.save(aiInsight));
  }
// it misses the entity type to update the aiinsight of a specific entity , entityId only is not enough
  @org.springframework.transaction.annotation.Transactional
  public void updateLastEntityUpdateDate(Long entityId) {
    aiInsightsRepository.updateLastEntityUpdateDate(entityId, new Date());
  }

  // this is the replacement of the previous methode: updateLastEntityUpdateDate
  @Transactional
  @Override
  public void updateLastEntityUpdateByEntityIdAndEntityType(Long entityId, AiInsightEntityTypeEnum entityType) {
    aiInsightsRepository.updateLastEntityUpdateByEntityIdAndEntityType(new Date(), entityId, entityType);
  }
  @Transactional
  @Override
  public void updateLastEntityUpdateByEntityType(AiInsightEntityTypeEnum entityType) {
    aiInsightsRepository.updateLastEntityUpdateByEntityType(new Date(), entityType);
  }


  @Override
  public boolean isOutdatedInsight(Long aiInsightsId) {
    AiInsight aiInsight = getAiInsightsById(aiInsightsId);
    return aiInsight.getLastEntityUpdate() != null &&
        aiInsight.getLastAnalysisDate() != null &&
        aiInsight.getLastEntityUpdate().after(aiInsight.getLastAnalysisDate());
  }
  private AiInsight getAiInsightsById(Long aiInsightsId) {
    return aiInsightsRepository.findById(aiInsightsId).orElseThrow(() -> new ResourceNotFoundException("AiInsights " + aiInsightsId + " not found"));
  }

  @Modifying
  @Transactional
  public AiInsightDTO updateAiAnalysisContent(Long aiInsightsId, String newAnalysisContent) {

    AiInsight aiInsight = getAiInsightsById(aiInsightsId);

    aiInsight.setLastAnalysisDate(new Date());
    aiInsight.setAnalysisContent(newAnalysisContent);
    return aiInsightMapper.toDto(aiInsightsRepository.save(aiInsight));
  }

  @Override
  public AiInsight findAiInsightsByEntityIdAndLanguageAndEntityType(Long entityId, Language language,
                                                                    AiInsightEntityTypeEnum entityType) {
    return aiInsightsRepository.findAiInsightsByEntityIdAndLanguageAndEntityType(entityId, language, entityType);
  }
  @Override
  public AiInsightDTO getAiInsightsByEntityIdAndLanguageAndEntityType(
          Long entityId, Language language, AiInsightEntityTypeEnum entityType
  ) {
    AiInsight aiInsight = findAiInsightsByEntityIdAndLanguageAndEntityType(entityId, language, entityType);
    return aiInsight != null ? aiInsightMapper.toDto(aiInsight) : null;
  }

}
