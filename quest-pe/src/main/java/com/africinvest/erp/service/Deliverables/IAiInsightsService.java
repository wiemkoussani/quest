package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;

import jakarta.transaction.Transactional;

public interface IAiInsightsService {

  // this is the replacement of the previous methode: updateLastEntityUpdateDate
  void updateLastEntityUpdateByEntityIdAndEntityType(Long entityId, AiInsightEntityTypeEnum entityType);

  @Transactional
  void updateLastEntityUpdateByEntityType(AiInsightEntityTypeEnum entityType);

  boolean isOutdatedInsight(Long aiInsightsId);

  AiInsight findAiInsightsByEntityIdAndLanguageAndEntityType(Long entityId, Language language, AiInsightEntityTypeEnum entityType);

  AiInsightDTO updateAiAnalysisContent(Long aiInsightsId, String newAnalysisContent);

  AiInsightDTO createAiInsights(Long entityId, String analysisContent, AiInsightEntityTypeEnum entityType, Language language);

  void updateLastEntityUpdateDate(Long entityId);

  AiInsightDTO getAiInsightsByEntityIdAndLanguageAndEntityType(
          Long entityId, Language language, AiInsightEntityTypeEnum entityType
  );
}
