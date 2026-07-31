package com.africinvest.erp.service.impl.Deliverables;

import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.MetricTemplateInstanceMapper;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewDto;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceReviewRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceReviewService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MetricTemplateInstanceReviewServiceImpl implements
    IMetricTemplateInstanceReviewService {

  private final MetricTemplateInstanceReviewRepository reviewRepository;

  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final SessionBean sessionBean;

  private final TemplateInstanceRepository templateInstanceRepository;

  private final TemplateDataRepository templateDataRepository;

  private final ITemplateService templateService;

  @Lazy
  private final IMetricUtilsService metricUtilsService;

  @Override
  public ResultListWrapper<MetricTemplateInstanceReviewDto> getPage(int page, int itemsPerPage,
      Long metricTemplateInstanceId) {
    Page<MetricTemplateInstanceReview> reviewsPage = reviewRepository
        .findAllByMetricTemplateInstanceIdOrderByDateDesc(PageRequest.of(page - 1, itemsPerPage),
            metricTemplateInstanceId);
    List<MetricTemplateInstanceReviewDto> reviewDtoList = reviewsPage.getContent().stream()
        .map(
            metricTemplateInstanceMapper::metricTemplateInstanceReviewToMetricTemplateInstanceReviewDto)
        .collect(toList());
    return new ResultListWrapper<>(reviewsPage.getTotalElements(), reviewDtoList);
  }

  @Override
  @Transactional
  public void addReview(Long id, MetricTemplateInstanceReviewDto req) {
    MetricTemplateInstance metricInstance = metricTemplateInstanceRepository.findById(id)
        .orElse(null);
    AIUser user = sessionBean.getUser();
    MetricTemplateInstanceReview review = new MetricTemplateInstanceReview();
    review.setReviewer(user);
    review.setReviewerGhost(user.getUniqueName());
    review.setDate(req.getDate());
    review.setDescription(req.getDescription());
    review.setMetricTemplateInstance(metricInstance);
    TemplateData templateData = new TemplateData();
    if (req.getTemplateData().getSubmission() != null) {
      templateData.setSubmission(req.getTemplateData().getSubmission());
    } else {
      MetricTemplateInstanceReview lastReview = metricUtilsService.findLastReviewByInstanceAndDate(
          metricInstance,
          req.getDate());
      if (lastReview != null) {
        templateData.setSubmission(lastReview.getTemplateData().getSubmission());
      } else {
        templateData.setSubmission(metricInstance.getTemplateData().getSubmission());
      }
    }
    templateData.setSubmissionTime(new Date());
    TemplateInstance templateInstance = templateInstanceRepository
        .findById(req.getTemplateData().getTemplateInstanceId()).orElse(null);
    templateData.setTemplateInstance(templateInstance);
    templateDataRepository.save(templateData);
    review.setTemplateData(templateData);
    reviewRepository.save(review);
  }

  @Override
  @Transactional
  public void deleteReview(Long id) {
    MetricTemplateInstanceReview review = reviewRepository.findById(id).orElse(null);
    TemplateData reviewData = review.getTemplateData();
    review.setTemplateData(null);
    templateDataRepository.deleteById(reviewData.getId());
    MetricTemplateInstance instance = review.getMetricTemplateInstance();
    instance.getReviews().remove(review);
    metricTemplateInstanceRepository.save(instance);
    reviewRepository.deleteById(id);
  }

  @Override
  @Transactional
  public MetricTemplateInstanceReviewDto editReview(Long reviewId,
      MetricTemplateInstanceReviewDto reqBody) {
    MetricTemplateInstanceReview review = reviewRepository.findById(reviewId).orElse(null);
    review.updateDateAndDescription(reqBody);
    templateService.saveTemplateData(reqBody.getTemplateData());
    return metricTemplateInstanceMapper.metricTemplateInstanceReviewToMetricTemplateInstanceReviewDto(
        review);
  }

  @Override
  public MetricTemplateInstanceReviewDto getReviewById(Long reviewId) {
    MetricTemplateInstanceReview review = reviewRepository.findById(reviewId).orElse(null);
    return metricTemplateInstanceMapper.metricTemplateInstanceReviewToMetricTemplateInstanceReviewDto(
        review);
  }

  @Override
  @Transactional
  public MetricTemplateInstanceReview addReviewFromSheet(MetricTemplateInstance metricInstance,
      MetricTemplateInstanceReviewDto req) {
    MetricTemplateInstance originMetricInstance = metricTemplateInstanceRepository.findById(
        metricInstance.getId()).orElse(null);
    MetricTemplateInstanceReview review = new MetricTemplateInstanceReview();
    review.setReviewer(sessionBean.getUser());
    review.setDate(req.getDate());
    review.setDescription(req.getDescription());
    review.setMetricTemplateInstance(originMetricInstance);
    TemplateData templateData = metricInstance.getTemplateData();
    if (metricInstance.getTemplateData().getSubmission() == null) {
      MetricTemplateInstanceReview lastReview = metricUtilsService.findLastReviewByInstanceAndDate(
          metricInstance,
          req.getDate());
      if (lastReview != null) {
        templateData.setSubmission(lastReview.getTemplateData().getSubmission());
      } else {
        templateData.setSubmission(metricInstance.getTemplateData().getSubmission());
      }
    }
    templateData.setTemplateInstance(metricInstance.getTemplateInstance());
    review.setTemplateData(templateData);
    return review;
  }
}
