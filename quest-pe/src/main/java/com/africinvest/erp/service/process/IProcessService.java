package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.ResultMessageDto;
import com.africinvest.erp.dto.workflow.ProcessArtifactInstanceVersionDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IProcessService {
  List<ProcessArtifactInstanceVersionDto> getProcessArtifactVersions(Long id);

  @Transactional
  ResultMessageDto updateDocument(Long id, List<Long> recentVersionsIdList);
}
