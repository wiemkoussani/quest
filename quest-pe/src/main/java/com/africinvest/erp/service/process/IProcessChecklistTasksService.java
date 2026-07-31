package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.task.CheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.task.TaskChecKlistDto;
import com.africinvest.erp.dto.task.ValidationCheckListProcessTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationChecklistTaskResponseDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;

public interface IProcessChecklistTasksService {

  @Transactional
  void respondToProcessValidationChecklistTask(ValidationChecklistTaskResponseDto taskResponse);

  ValidationCheckListProcessTaskBodyDto getValidateChecklistProcessTaskBodyById(Long id);


  CheckListProcessTaskBodyDto getChecklistProcessTaskBodyById(Long id, Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException;

  @Transactional
  void saveChecklist(Long taskId, TaskChecKlistDto taskChecKlistDto)
      throws DealNotFoundException;

  @Transactional
  void respondChecklistTask(Long taskId, TaskChecKlistDto taskChecKlistDto)
      throws DealNotFoundException;

}
