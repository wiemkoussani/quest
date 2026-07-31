package com.africinvest.erp.repository.deliverable;

import com.africinvest.erp.domain.deliverable.DeliverablePeriodTaskInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface DeliverablePeriodTaskInstanceRepository
    extends CrudRepository<DeliverablePeriodTaskInstance, Long>,
    JpaSpecificationExecutor<MetricTemplateInstance> {

  public List<DeliverablePeriodTaskInstance> findByTaskInstanceId(Long taskId);

  DeliverablePeriodTaskInstance findByTemplateDataId(Long templateDataId);

  void deleteByTemplateData_TemplateInstance_Template_Id(Long id);


}
