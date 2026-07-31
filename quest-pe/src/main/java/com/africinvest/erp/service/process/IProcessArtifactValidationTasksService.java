package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.workflow.ValidationArtifactTaskBodyDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskDto;
import com.africinvest.erp.dto.workflow.ValidationArtifactTaskResponseDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IProcessArtifactValidationTasksService {

  List<ValidationArtifactTaskDto> getProcessValidationArtifactTasksHeaderByUser();

  @Transactional
  void respondToProcessValidationArtifactTask(ValidationArtifactTaskResponseDto taskResponse);

  ValidationArtifactTaskBodyDto getArtifactValidationTaskBodyById(Long id);

}
