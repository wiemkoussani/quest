package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstanceReview;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetricTemplateInstanceReviewRepository extends
    CrudRepository<MetricTemplateInstanceReview, Long> {

  Page<MetricTemplateInstanceReview> findAllByMetricTemplateInstanceIdOrderByDateDesc(
      Pageable pageRequest,
      Long metricTemplateInstanceId);

  List<MetricTemplateInstanceReview> findAllByMetricTemplateInstanceIn(
      List<MetricTemplateInstance> metricTemplateInstanceList);

  MetricTemplateInstanceReview findFirstByMetricTemplateInstanceIdOrderByDateDescIdDesc(Long id);

  MetricTemplateInstanceReview findByTemplateDataId(Long templateDataId);

  @Query("select review from MetricTemplateInstanceReview as review where review.metricTemplateInstance.id = ?1 and review.date <= ?2 order by review.date desc")
  Page<MetricTemplateInstanceReview> findLastByMetricTemplateInstanceAndDate(
      Long metricTemplateInstanceId,
      Date dateTime, Pageable pageable);

  @Modifying
  @Query("update MetricTemplateInstanceReview set reviewer=null where reviewer= ?1")
  public void updateOnUserDelete(AIUser user);

}
