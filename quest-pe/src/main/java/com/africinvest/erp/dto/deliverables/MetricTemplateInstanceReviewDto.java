package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricTemplateInstanceReviewDto {

  private Long id;

  private AIUserDto reviewer;

  private String reviewerGhost;

  private MetricTemplateInstanceDto metricTemplateInstance;

  private TemplateDataDto templateData;

  private String description;

  private Date date;

}
