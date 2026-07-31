package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.workflow.ProcessComment;
import com.africinvest.erp.domain.workflow.ProcessCommentReply;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.dto.workflow.ProcessCommentDto;
import com.africinvest.erp.repository.workflow.ProcessCommentReplyRepository;
import com.africinvest.erp.repository.workflow.ProcessCommentRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedArtifactRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedStepRepository;
import com.africinvest.erp.service.process.IProcessCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessCommentServiceImpl implements IProcessCommentService {
  private final SessionBean sessionBean;
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final ProcessCommentRepository processCommentRepository;
  private final ProcessCommentReplyRepository processCommentReplyRepository;

  @Override
  public void saveStepComment(ProcessCommentDto processCommentDto) {
    ProcessInstanceReachedStep processInstanceReachedStep = processInstanceReachedStepRepository
        .findById(processCommentDto.getStepId()).orElse(null);
    ProcessComment processComment = new ProcessComment(sessionBean.getUser(),
        processCommentDto.getContent());
    processCommentRepository.save(processComment);
    processInstanceReachedStep.addStepComment(processComment);
    processInstanceReachedStepRepository.save(processInstanceReachedStep);
  }

  @Override
  public void saveArtifactComment(ProcessCommentDto processCommentDto) {
    ProcessInstanceReachedArtifact processInstanceReachedArtifact = processInstanceReachedArtifactRepository
        .findById(processCommentDto.getArtifactId()).orElse(null);
    ProcessComment processComment = new ProcessComment(sessionBean.getUser(),
        processCommentDto.getContent());
    processCommentRepository.save(processComment);
    processInstanceReachedArtifact.addArtifactComment(processComment);
    processInstanceReachedArtifactRepository.save(processInstanceReachedArtifact);
  }

  @Override
  public void saveCommentReply(ProcessCommentDto processCommentDto) {
    ProcessComment processComment = processCommentRepository.findById(
        processCommentDto.getParentCommentId()).orElse(null);
    if (processCommentDto.getType().equals("comment")) {
      ProcessCommentReply processCommentReply = new ProcessCommentReply(sessionBean.getUser(),
          processCommentDto.getContent(), processComment.getUser(), processComment);
      processCommentReplyRepository.save(processCommentReply);
      processComment.addCommentReply(processCommentReply);
    }
    if (processCommentDto.getType().equals("reply")) {
      ProcessCommentReply processCommentReplied = processCommentReplyRepository
          .findById(processCommentDto.getId()).orElse(null);
      ProcessCommentReply processCommentReply = new ProcessCommentReply(sessionBean.getUser(),
          processCommentDto.getContent(), processCommentReplied.getUser(), processComment);
      processCommentReplyRepository.save(processCommentReply);
      processComment.addCommentReply(processCommentReply);
    }
    processCommentRepository.save(processComment);

  }

}
