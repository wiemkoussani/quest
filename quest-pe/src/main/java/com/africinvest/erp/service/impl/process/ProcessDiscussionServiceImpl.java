package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.converters.mappers.ProcessMapper;
import com.africinvest.erp.domain.workflow.ProcessComment;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedArtifact;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedStep;
import com.africinvest.erp.dto.workflow.ProcessCommentDto;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedArtifactRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedStepRepository;
import com.africinvest.erp.service.process.IProcessDiscussionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProcessDiscussionServiceImpl implements IProcessDiscussionService {

  public static Comparator<ProcessCommentDto> CommentDateComparator = (s1, s2) -> {
    Date d1 = s1.getDate();
    Date d2 = s2.getDate();
    return d1.compareTo(d2);
  };
  private final ProcessInstanceReachedStepRepository processInstanceReachedStepRepository;
  private final ProcessInstanceReachedArtifactRepository processInstanceReachedArtifactRepository;
  private final ProcessMapper processMapper;

  @Override
  public List<ProcessCommentDto> getProcessArtifactDiscussion(Long id) {
    ProcessInstanceReachedArtifact processInstanceReachedArtifact = processInstanceReachedArtifactRepository
        .findById(id).orElse(null);
    List<ProcessCommentDto> processCommentDtoList = new ArrayList<>();
    for (ProcessComment processComment : processInstanceReachedArtifact.getProcessCommentList()) {
      processCommentDtoList.add(processMapper.processCommentToProcessCommentDto(processComment));
    }
    Collections.sort(processCommentDtoList, CommentDateComparator);
    return processCommentDtoList;
  }

  @Override
  public List<ProcessCommentDto> getProcessStepDiscussion(Long id) {
    ProcessInstanceReachedStep processInstanceReachedStep = processInstanceReachedStepRepository.findById(
        id).orElse(null);
    List<ProcessCommentDto> processCommentDtoList = new ArrayList<>();
    for (ProcessComment processComment : processInstanceReachedStep.getProcessCommentList()) {
      processCommentDtoList.add(processMapper.processCommentToProcessCommentDto(processComment));
    }
    return processCommentDtoList;
  }
}
