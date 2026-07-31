package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.domain.deliverable.TemplateData;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricTemplateInstanceData {

  private TemplateData templateData;
  private Date sourceDate;
  private Long metricTemplateInstanceId;
  private Long reviewId;

  public MetricTemplateInstanceData(MetricTemplateInstance metricTemplateInstance) {
    this.templateData = metricTemplateInstance.getTemplateData();
    this.sourceDate = metricTemplateInstance.getDate();
    this.metricTemplateInstanceId = metricTemplateInstance.getId();
  }

  public MetricTemplateInstanceData(MetricTemplateInstanceReview review) {
    this.templateData = review.getTemplateData();
    this.sourceDate = review.getDate();
    this.reviewId = review.getId();
  }
}
