package com.africinvest.erp.service.impl.FollowUp;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.specification.FollowUpSpecification;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.service.Deliverables.IDeliverableManualTaskService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.service.document.IDocumentService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class FollowUpServiceImpl implements IFollowUpService {

  private final FollowUpRepository followUpRepository;
  private final FollowUpMapper followUpMapper;
  private final SessionBean sessionBean;
  private final AIUserMapper aIUserMapper;
  private final IDeliverableManualTaskService manualTaskService;
  private final ManualTaskRepository manualTaskRepository;
  private final MessageNotificationRepository messageNotificationRepository;
  private final IDocumentService iDocumentService;
  private final InvestorMapper mapper ;

  @Override
  @Transactional
  public ResultListWrapper<FollowUpDto> getFollowUpPage(Long relatedToId, Long activityId, SpecificationConfig specificationConfig,
      PageRequest page) {

    Page<FollowUp> followUps = fetchFollowUpPage(relatedToId,activityId,specificationConfig,page);

    return new ResultListWrapper<>(
            followUps.getTotalElements(),
            followUps.getContent().stream()
                    .map(followUpMapper::followUpToFollowUpDto)
                    .collect(Collectors.toList())
    );
  }


  public List<com.africinvest.erp.agentic.model.investor.FollowUpModelDTO> getFollowUpPageModel(Long id) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC",
            "", "");
    PageRequest page = PageRequest.of (0 , Integer.MAX_VALUE) ;
    Page<FollowUp> followUps = fetchFollowUpPage(id,null,specificationConfig,page);
    return  followUps.getContent().stream()
            .map(f -> mapper.followUpToFollowUpModelDto(f))
            .toList();

  }


  private Page<FollowUp> fetchFollowUpPage(Long relatedToId, Long activityId, SpecificationConfig specificationConfig, PageRequest page){
    specificationConfig.setSearchFields(
            Arrays.asList("name"));

    Specification<FollowUp> specification = Specification.where(
            new EntitySpecification<>(new FollowUpSpecification(relatedToId, activityId), specificationConfig));
    return followUpRepository.findAll(specification, page);
  }

  @Override
  public List<FollowUpModelDTO> getFollowUpsForModel(Long relatedToId){
    PageRequest pageRequest = PageRequest.of(0, 2147483647);

    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
    return fetchFollowUpPage(relatedToId, null, specificationConfig, pageRequest).stream()
            .map(followUpMapper::followUpToFollowUpModelDTO)
            .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public FollowUpDto saveFollowUp(FollowUpDto followUpDto) {
    FollowUp followUp = followUpMapper.followUpDtoToFollowUp(followUpDto);
    this.removeFollowUpDocumentsStaging(followUpDto, followUp);
    followUp = followUpRepository.save(followUp);
    if (followUpDto.isGenerateTask()) {
      followUpDto.setId(followUp.getId());
      generateTask(followUpDto);
    }
    return followUpMapper.followUpToFollowUpDto(followUp);
  }

  private void removeFollowUpDocumentsStaging(FollowUpDto followUpDto, FollowUp followUp) {
    List<Document> documents = new ArrayList<>();
    for (DocumentDto documentDto : followUpDto.getDocuments()) {
      documents.add(iDocumentService.removeStagingTagFromDocument(documentDto));
    }
    followUp.setDocuments(documents);
  }

  public void generateTask(FollowUpDto followUpDto) {
    ManualTaskDto manualTaskDto = new ManualTaskDto();
    manualTaskDto.setFollowUp(followUpDto);
    manualTaskDto.getAssignees().addAll(followUpDto.getResponsibles());
    manualTaskDto.setDescription(followUpDto.getDescription());
    manualTaskDto.setStatus(TaskStatusEnum.NOT_ANSWERED);
    manualTaskDto.setSubject(followUpDto.getName());
    manualTaskDto.setCreatedBy(aIUserMapper.aiUsertoAIUserDto(sessionBean.getUser()));
    manualTaskDto.setType(SpecificTaskTypeEnum.MANUAL);
    manualTaskDto.setCreationDate(new Date());
    manualTaskDto.setDeadlineDate(followUpDto.getDueDate());
    manualTaskDto.getDocuments().addAll(followUpDto.getDocuments());
    manualTaskService.saveManualTask(manualTaskDto);
  }

  @Override
  @Transactional
  public void deleteFollowUp(Long followUpId) {
    deleteManualTaskByFollowUp(List.of(followUpId));
    followUpRepository.deleteById(followUpId);
  }

  @Override
  @Transactional
  public void deleteFollowUpByActivityId(Long activityId) {
    List<Long> followUpIds = followUpRepository.findByActivity_Id(activityId);
    if (followUpIds.isEmpty()) {
      return;
    }

    deleteManualTaskByFollowUp(followUpIds);

    followUpRepository.deleteByIdIn(followUpIds);
  }

  @Transactional
  public void deleteManualTaskByFollowUp(List<Long> followUpIds) {
    List<Long> taskIds = manualTaskRepository.findByFollowUp_IdIn(followUpIds);
    if (!taskIds.isEmpty()) {
      messageNotificationRepository.deleteByManualTask_IdIn(taskIds);
      manualTaskRepository.deleteByIdIn(taskIds);
    }
  }

}
