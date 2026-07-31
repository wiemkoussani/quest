package com.africinvest.erp.service.process;

import com.africinvest.erp.dto.workflow.ProcessCommentDto;

public interface IProcessCommentService {

  void saveStepComment(ProcessCommentDto processComment);

  void saveArtifactComment(ProcessCommentDto processComment);

  void saveCommentReply(ProcessCommentDto processComment);
}
