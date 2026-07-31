package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.deliverables.MetricsPeriodSummary;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * DTO for ESG data used in AI predictions, including company info, impact metrics,
 * applicable SDGs, APS, enhancements, and certifications.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EsgPredictionDataDto {

  /** Company information */
  private EsgCompanyInfo companyInfo;

  /** Impact metrics summaries */
  private List<MetricsPeriodSummary> impactData;

  /** Applicable Sustainable Development Goals */
  private List<String> applicableSustainableDevelopmentGoals;

  /** Applicable Performance Standards (APS) */
  private List<String> applicablePerformanceStandards;

  /** ESG enhancements */
  private List<EsgEnhancement> enhancements;

  /** ESG certifications */
  private List<EsgCertification> certifications;

  /** Single ESG enhancement */
  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class EsgEnhancement {
    private String enhancementType;
    private String enhancementDescription;
  }

  /** Single ESG certification */
  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class EsgCertification {
    private String certificationName;
    private String certificationYear;
    private String isCertificationPlanned;
    private String certificationFutureYear;
  }

  /** Basic company information */
  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class EsgCompanyInfo {
    private String companyName;
    private String primarySectors;
    private String secondarySectors;
  }
}
