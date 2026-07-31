package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.TemplateDisplayModeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplateDataDto {

  private Long id;

  private String submission;

  private String schema;

  private String templateName;

  private Long templateInstanceId;

  private PeriodDto scenarioPeriod;

  private TemplateDisplayModeEnum displayMode;

  public TemplateDataDto() {
  }

  public TemplateDataDto(Long templateInstanceId, String submission) {
    this.submission = submission;
    this.templateInstanceId = templateInstanceId;
  }

  public TemplateDataDto(String submission, Long templateInstanceId) {
    this.submission = submission;
    this.templateInstanceId = templateInstanceId;
  }
}
