package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.exception.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IDeliverableManualTaskService {

  public ManualTaskDto saveManualTask(ManualTaskDto task);

  @Transactional
  ResultListWrapper<ManualTaskDto> getManualTasksPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long followUpId);

  @Transactional
  List<ManualTaskDto> getInboxManualTasks();

  @Transactional
  void validateManualTask(Long id) throws UserNotFoundException, ValidationRequestNotFoundException,
      OperationNotAuthorizedException, DocumentNotFoundException, TaskValidatedException;

  @Transactional
  void archiveManualTask(Long id, Boolean changeToCurrentTasks)
      throws UserNotFoundException, OperationNotAuthorizedException, ValidationRequestNotFoundException;

  @Transactional
  void rejectManualTask(Long id)
      throws UserNotFoundException, ValidationRequestNotFoundException, OperationNotAuthorizedException;
}
