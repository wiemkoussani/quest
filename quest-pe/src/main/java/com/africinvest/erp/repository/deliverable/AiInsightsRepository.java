package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import java.util.Date;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AiInsightsRepository extends JpaRepository<AiInsight, Long> {

  @Modifying
  @Transactional
  @Query("update AiInsight ai set ai.lastEntityUpdate = ?2 where ai.entityId = ?1")
  void updateLastEntityUpdateDate(Long entityId, Date date);

  @Modifying
  @Transactional
  @Query("update AiInsight a set a.lastEntityUpdate = :lastEntityUpdate where a.entityId = :entityId and a.entityType = :entityType")
  void updateLastEntityUpdateByEntityIdAndEntityType(Date lastEntityUpdate, Long entityId, AiInsightEntityTypeEnum entityType);

  @Modifying
  @Transactional
  @Query("update AiInsight a set a.lastEntityUpdate = :lastEntityUpdate where a.entityType = :entityType")
  void updateLastEntityUpdateByEntityType(Date lastEntityUpdate, AiInsightEntityTypeEnum entityType);

  AiInsight findAiInsightsByEntityIdAndLanguageAndEntityType(Long entityId, Language language, AiInsightEntityTypeEnum entityType);

}
