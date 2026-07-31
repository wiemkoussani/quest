package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceReviewService;
import com.africinvest.erp.service.Deliverables.IMetricValueService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/metrics-reviews")
public class MetricsReviewsController {

  private final IMetricTemplateInstanceReviewService reviewService;
  private final IMetricValueService metricValueService;


  @GetMapping("/{metricTemplateInstanceId}/page")
  ResponseEntity<ResultListWrapper<MetricTemplateInstanceReviewDto>> getReviewsPageByInstance(
      @PathVariable Long metricTemplateInstanceId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage) {
    return new ResponseEntity<>(
        reviewService.getPage(page, itemsPerPage, metricTemplateInstanceId), HttpStatus.OK);
  }

  @PostMapping("/{metricTemplateInstanceId}")
  ResponseEntity<Void> addNewReview(@PathVariable Long metricTemplateInstanceId,
      @RequestBody MetricTemplateInstanceReviewDto reviewDto) {
    reviewService.addReview(metricTemplateInstanceId, reviewDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping("/{reviewId}")
  ResponseEntity<MetricTemplateInstanceReviewDto> getReviewById(@PathVariable Long reviewId) {
    return new ResponseEntity<>(
        reviewService.getReviewById(reviewId),
        HttpStatus.OK);
  }

  @DeleteMapping(value = "/{reviewId}")
  ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
    reviewService.deleteReview(reviewId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PatchMapping(value = "/{reviewId}")
  ResponseEntity<MetricTemplateInstanceReviewDto> editReview(@PathVariable Long reviewId,
      @RequestBody MetricTemplateInstanceReviewDto reqBody) {
    return new ResponseEntity<>(
        reviewService.editReview(reviewId, reqBody),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{metricTemplateInstanceId}/excel-like")
  public ResponseEntity<Map<Long, Map<String, List<MetricValueDto>>>> getCompanyMetrics(
      @PathVariable Long metricTemplateInstanceId) {
    return new ResponseEntity<>(
        metricValueService.getReviewsExcelLike(metricTemplateInstanceId), HttpStatus.OK);
  }
}
