package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewDto;
import org.springframework.transaction.annotation.Transactional;

public interface IMetricTemplateInstanceReviewService {

  ResultListWrapper<MetricTemplateInstanceReviewDto> getPage(int page, int itemsPerPage,
      Long metricTemplateInstanceId);

  void addReview(Long id, MetricTemplateInstanceReviewDto reviewDto);

  @Transactional
  void deleteReview(Long id);

  MetricTemplateInstanceReviewDto editReview(Long reviewId,
      MetricTemplateInstanceReviewDto reqBody);

  MetricTemplateInstanceReviewDto getReviewById(Long reviewId);

  public MetricTemplateInstanceReview addReviewFromSheet(MetricTemplateInstance metricInstance,
      MetricTemplateInstanceReviewDto req);
}
