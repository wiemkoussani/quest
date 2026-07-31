package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.dto.task.DeliverableTaskDetailsDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import com.africinvest.erp.exception.DeliverableTaskNotFound;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IDelivrableTaskService {

  public DeliverableTasksParametersDto getDelivrableTasksParameters();

  public DeliverableTaskRequestDto saveTask(DeliverableTaskRequestDto taskDto);

  public void deleteTask(Long id);

  public PeriodParameterDto getScenarioPeriodParameter();

  public void setDeliverableTaskDisabledStatus(Long id) throws DeliverableTaskNotFound;

  public ExcludedUsersAndCompanies getCompaniesAndUsersByProfile(
      List<CompanyProfileDto> companyProfileDtos,
      List<UserProfileDto> userProfileDtos);


  @Transactional
  void validateTask(DeliverableTaskDispatchDetails dispatchReq);

  public ResultListWrapper<DeliverableTaskRequestDto> getDeliverableTasksPage(int page,
      int itemPerPage, DeliverableTaskFilterDto deliverableTaskFilterDto);

  public DeliverableTaskDispatch saveTaskDispatchFromFactory(DeliverableTaskRequest taskRequest);

  DeliverableTaskDetailsDto getTaskDetails(Long deliverableTaskRequestId);

  boolean checkCreationTask(DeliverableTaskRequestDto task);
}
