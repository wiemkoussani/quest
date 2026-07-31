package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricIdentifierDto {

  private String identifier;

  private List<MetricTemplateInstanceDto> metricTemplateInstances;

  private String category;

  private Date date;

  private QuestAppTypeEnum modeType;

  public MetricIdentifierDto() {
  }

  public MetricIdentifierDto(String identifier, QuestAppTypeEnum modeType) {
    this.identifier = identifier;
    this.modeType = modeType;
  }
}
