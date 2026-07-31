package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDispatchDetails;
import com.africinvest.erp.dto.deliverables.DeliverableTaskDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskHistoryDto;
import com.africinvest.erp.dto.deliverables.DeliverableTaskInstanceValidationStatusHistoryDto;
import com.africinvest.erp.enumerations.DeliverableTaskValidationTypeEnum;
import com.africinvest.erp.exception.DeliverableTaskNotFoundException;

import java.util.List;

public interface IDeliverablePeriodicTaskService {

  public ResultListWrapper<DeliverableTaskDto> getDeliverablePeriodicTasksByUser();

  public DeliverableTaskDispatchDetails getTaskDispatch(Long taskId);

  public ResultListWrapper<DeliverableTaskDto> getArchivedDeliverablePeriodicTasksByUser();

  public void deletePeriodicTask(Long taskId);

  public ResultListWrapper<DeliverableTaskDto> getDeliverablePeriodicTasksByCompany();

  public ResultListWrapper<DeliverableTaskDto> getArchivedDeliverablePeriodicTasksByCompany();

  public DeliverableTaskDto archiveDeliverablePeriodicTaskByUser(Long taskId,
                                                                 DeliverableTaskValidationTypeEnum validationType, Boolean changeToCurrentTasks)
      throws DeliverableTaskNotFoundException;

  public DeliverableTaskDto archiveDeliverablePeriodicTaskByCompany(Long taskId);

  public ResultListWrapper<DeliverableTaskHistoryDto> getDeliverablePeriodicTasksHistoryByCompany(int page, int itemPerPage);

  public List<DeliverableTaskInstanceValidationStatusHistoryDto> getDeliverablePeriodicTasksHistoryDetails(Long taskId);
}
