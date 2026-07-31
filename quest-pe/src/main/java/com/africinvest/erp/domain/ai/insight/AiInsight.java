package com.africinvest.erp.domain.ai.insight;

import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.Language;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Data;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Data

public class AiInsight {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long entityId;

  private Date lastAnalysisDate;

  private Date lastEntityUpdate;

  private AiInsightEntityTypeEnum entityType;

  @Lob
  @Column(columnDefinition = "TEXT")
  private String analysisContent;

  private Language language;

  public AiInsight(Long entityId, Date lastAnalysisDate, Date lastEntityUpdate, String analysisContent,
                   AiInsightEntityTypeEnum entityType, Language language) {
    this.entityId = entityId;
    this.lastAnalysisDate = lastAnalysisDate;
    this.lastEntityUpdate = lastEntityUpdate;
    this.analysisContent = analysisContent;
    this.entityType = entityType;
    this.language = language;
  }

  public AiInsight() {

  }
}
