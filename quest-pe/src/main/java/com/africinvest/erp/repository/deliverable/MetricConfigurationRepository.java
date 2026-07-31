package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import com.africinvest.erp.domain.parameter.Parameter;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface MetricConfigurationRepository extends CrudRepository<MetricConfiguration, Long>,
    RevisionRepository<MetricConfiguration, Long, Integer> {

  MetricConfiguration findByCompanyAndCategoryParam(Company company, Parameter categoryParam);

  @Modifying
  @NativeQuery("delete from METRIC_CONFIGURATION_TEMPLATES where TEMPLATE_ID = ?1")
  void deleteMetricConfigurationTemplate(Long templateId);
}
