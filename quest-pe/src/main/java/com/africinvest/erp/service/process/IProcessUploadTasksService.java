package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.domain.workflow.UploadArtifactTask;
import com.africinvest.erp.dto.process.UploadArtifactTaskGroupHeaderDto;
import com.africinvest.erp.dto.workflow.ProcessLaunchedInstanceDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskDto;
import com.africinvest.erp.dto.workflow.UploadArtifactTaskGroupDto;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

public interface IProcessUploadTasksService {

  List<UploadArtifactTaskGroupHeaderDto> getProcessUploadTasksHeaderByUser();

  UploadArtifactTaskGroupDto getProcessUploadTaskBodyByIdList(List<Long> idList);

  ProcessLaunchedInstanceDto getProcessStepsStateByUploadTaskId(Long id);

  @Transactional
  void respondUploadArtifactTask(UploadArtifactTaskDto uploadArtifactTaskDto);

  void validateArtifactAndStartNextOperation(UploadArtifactTask uploadArtifactTask);

  Map<ProcessInstanceReachedStep, List<UploadArtifactTask>> getProcessInstanceReachedStepToUploadArtifactMap(
      List<UploadArtifactTask> uploadArtifactTaskList);
}
