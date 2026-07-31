package com.africinvest.erp.service.process;

import com.africinvest.erp.domain.workflow.UpdateDocumentRequest;
import com.africinvest.erp.dto.process.UpdateDocumentTaskDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IProcessDocumentTasksService {

  @Transactional
  void respondToUpdateDocumentTask(Long id, boolean response);

  List<UpdateDocumentTaskDto> getProcessUpdateDocumentHeadersByUser();

  void removeUpdateDocumentTask(Long id);

  UpdateDocumentTaskDto getUpdateDocumentTaskBodyById(Long id);

  List<UpdateDocumentTaskDto> toUpdateDocumentRequestDtoList(
      List<UpdateDocumentRequest> uploadArtifactTaskList);
}
