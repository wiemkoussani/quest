package com.africinvest.migration.partitions.bloc65;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.enumerations.ProcessInstanceStateEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceRepository;
import com.africinvest.erp.service.impl.process.ProcessInstanceServiceImpl;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

public class V1_326_0__SetAllDealToNewestWorkflowVersion extends BaseJavaMigration {

  private final ProcessInstanceRepository processInstanceRepository = SpringUtility.getBean(ProcessInstanceRepository.class);

  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);

  private final ProcessInstanceServiceImpl processInstanceService = SpringUtility.getBean(ProcessInstanceServiceImpl.class);


  private final Environment env = SpringUtility.getBean(Environment.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    String environment = env.getProperty("application.environment");
    if (!"dev".equals(environment)) {
      return;
    }
    List<Deal> dealList = dealRepository.findDeals();
    dealList.forEach(this::updateDeal);

  }

  public void updateDeal(Deal deal) {

    if (deal.getDynamicLifeCycle() == null) {
      return;
    }
    WorkflowDefinition latestWorkflowDefinition = deal.getDynamicLifeCycle().getWorkflowDefinition().getCustomWorkflow()
        .getLatestWorkflowDefinition();
    List<Status> availableStatus = latestWorkflowDefinition.getStatusGroup().getStatus();
    if (deal.getDynamicLifeCycle().getWorkflowDefinition().getId().equals(latestWorkflowDefinition.getId())) {
      return;
    }
    deal.getDynamicLifeCycle().setWorkflowDefinition(latestWorkflowDefinition);
    List<ProcessInstance> processInstanceList = processInstanceRepository.findAllPlannedByDealId(deal.getId());

    processInstanceList.forEach(processInstance -> updateProcessInstance(processInstance, availableStatus));

    Status status = findStatusEquivalent(availableStatus, deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus());
    if (status != null) {
      deal.getDynamicLifeCycle().getWorkflowInstance().setCurrentStatus(status);
    } else {
      deal.getDynamicLifeCycle().getWorkflowInstance().setCurrentStatus(
          availableStatus.stream().max((status1, status2) -> status2.getRank() - status1.getRank()).get());
    }
  }

  public void updateProcessInstance(ProcessInstance processInstance, List<Status> availableStatus) {
    if (processInstance.getState().equals(ProcessInstanceStateEnum.DEAD) ||
        processInstance.getState().equals(ProcessInstanceStateEnum.FINISHED)) {
      return;
    }
    Status status = findStatusEquivalent(availableStatus, processInstance.getDynamicStatusModificationRequest().getRequestedStatus());
    if (status == null) {
      processInstanceService.killProcessInstance(processInstance.getId());
    } else {
      processInstance.getDynamicStatusModificationRequest().setRequestedStatus(status);
    }
  }

  public Status findStatusEquivalent(List<Status> availableStatus, Status status) {
    Status res = availableStatus.stream().filter(status1 -> status1.getId().equals(status.getId())).findFirst().orElse(null);
    if (res != null) {
      return res;
    }
    return availableStatus.stream().filter(status1 -> status1.getLabel().equals(status.getLabel())).findFirst().orElse(null);
  }
}