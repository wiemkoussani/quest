package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.task.FillFieldsFormProcessTaskBodyDto;
import com.africinvest.erp.dto.task.MissingMandatoryFieldsDto;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.dto.task.ValidationFieldsFormProcessTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationFormTaskResponseDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import java.security.Principal;
import org.springframework.transaction.annotation.Transactional;

public interface IProcessFieldsFormTasksService {

  void respondFieldsFormTask(Long taskId, TaskFormFieldsDto taskFormFieldsDto)
      throws DealNotFoundException, AfricinvestEntitySummaryNotFoundException;

  FillFieldsFormProcessTaskBodyDto getFillFieldsFormProcessTaskBodyById(Long id,
      Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException;

  MissingMandatoryFieldsDto allFieldsAreFilled(Long formTaskId,
      TaskFormFieldsDto taskFormFieldsDto);

  ValidationFieldsFormProcessTaskBodyDto getValidateFieldsFormProcessTaskBodyById(Long id,
      Principal principal)
      throws UserNotFoundException, CompanyNotFoundException, DealNotFoundException;

  @Transactional
  void respondToProcessValidationFormTask(ValidationFormTaskResponseDto taskResponse)
      throws DealNotFoundException, AfricinvestEntitySummaryNotFoundException;

}
