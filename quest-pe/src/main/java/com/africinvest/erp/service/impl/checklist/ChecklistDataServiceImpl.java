package com.africinvest.erp.service.impl.checklist;

import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.checklist.BriefChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.ChecklistInstanceRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.checklist.IChecklistDataService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.constants.DocumentSections;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChecklistDataServiceImpl implements IChecklistDataService {

  private static final String UPLOAD_COMPONENT_PREFIX = "UploadFileInputComponent";
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final WorkflowInstanceRepository workflowInstanceRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final CustomChecklistMapper customChecklistMapper;
  private final ChecklistInstanceRepository checklistInstanceRepository;
  private final DealRepository dealRepository;
  private final IDocumentService iDocumentService;
  private final DocumentSourceRepository documentSourceRepository;

  @Override
  @Transactional
  public ChecklistDataDto saveChecklistData(ChecklistDataDto checklistDataDto) {
    ChecklistData checklistData = customChecklistMapper.checklistDataDtoToChecklistData(
        checklistDataDto);
    List<Long> documentIds = getChecklistsDocsIds(checklistData);
    DocumentSource existingDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(
        "DEAL", DocumentSections.Deal.CHECKLIST);
    documentIds.forEach(documentId -> {
      iDocumentService.updateDocumentSource(documentId, existingDocSource);
    });
    Long worklfowInstanceId = checklistDataDto.getWorkflowInstanceId();
    if (worklfowInstanceId == null) {
      worklfowInstanceId = dealRepository.findById(checklistDataDto.getDealId()).get().getDynamicLifeCycle().getWorkflowInstance().getId();
    }
    WorkflowInstance workflowInstance = workflowInstanceRepository
        .findById(worklfowInstanceId).orElse(null);
    checklistData.setWorkflowInstance(workflowInstance);
    checklistData.setSubmissionTime(new Date());
    ChecklistData savedChecklistData = checklistDataRepository.save(checklistData);
    return customChecklistMapper.checklistDataToChecklistDataDto(
        savedChecklistData);
  }

  private List<Long> getChecklistsDocsIds(ChecklistData checklistData) {
    List<Long> documentIds = new ArrayList<>();
    String jsonString = checklistData.getSubmission();
    if (jsonString != null && !jsonString.isEmpty()) {
      documentIds.addAll(this.extractDocumentIds(jsonString));
    }

    return documentIds;
  }

  private List<Long> extractDocumentIds(String jsonString) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);
      return extractDocumentIds(rootNode);
    } catch (Exception e) {
      logger.error("An error occurred", 2);
      return new ArrayList<>();
    }
  }

  public List<Long> extractDocumentIds(JsonNode jsonNode) {
    return StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(jsonNode.fields(), Spliterator.ORDERED),
            false)
        .filter(entry -> entry.getKey().startsWith(UPLOAD_COMPONENT_PREFIX))
        .map(Map.Entry::getValue)
        .filter(JsonNode::isArray)
        .flatMap(arrayNode -> StreamSupport.stream(arrayNode.spliterator(), false))
        .map(documentNode -> documentNode.get("id"))
        .filter(Objects::nonNull)
        .filter(JsonNode::isNumber)
        .map(JsonNode::asLong)
        .collect(Collectors.toList());
  }

  @Override
  public List<BriefChecklistDataDto> getBriefChecklistDataListByWorkflowInstance(
      Long workflowInstanceId) {
    List<ChecklistData> checklistDataList = checklistDataRepository
        .findAllByWorkflowInstance_Id(workflowInstanceId);
    return customChecklistMapper.checklistDataListToBriefChecklistDataDtoList(checklistDataList);
  }

  @Override
  public ChecklistDataDto getChecklistDataByWorkflowInstanceAndChecklistInstance(Long workflowInstanceId, Long checklistInstanceId) {
    ChecklistData checklistData = checklistDataRepository.findByWorkflowInstanceIdAndChecklistInstanceId(workflowInstanceId,
        checklistInstanceId).orElse(null);
    if (checklistData == null) {
      checklistData = new ChecklistData();
      checklistData.setChecklistInstance(checklistInstanceRepository.findById(checklistInstanceId).get());
      checklistData.setWorkflowInstance(workflowInstanceRepository.findById(workflowInstanceId).get());
      checklistData.setSubmission("{}");
      checklistData.setSubmissionTime(new Date());
      checklistData = checklistDataRepository.save(checklistData);
    }
    return customChecklistMapper.checklistDataToChecklistDataDto(checklistData);
  }
}
