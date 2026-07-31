package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.workflow.ProcessCommentDto;

import java.util.List;

public interface IProcessDiscussionService {
  List<ProcessCommentDto> getProcessStepDiscussion(Long id);

  List<ProcessCommentDto> getProcessArtifactDiscussion(Long id);

}
