package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.task.ValidationStepTaskBodyDto;
import com.africinvest.erp.dto.task.ValidationStepTaskDto;
import com.africinvest.erp.dto.task.ValidationStepTaskResponseDto;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IProcessStepValidationTasksService {

  List<ValidationStepTaskDto> getProcessValidationStepTasksHeaderByUser();

  @Transactional
  void respondToProcessStepValidationTask(ValidationStepTaskResponseDto taskResponse);


  ValidationStepTaskBodyDto getStepValidationTaskBodyById(Long id);

}
