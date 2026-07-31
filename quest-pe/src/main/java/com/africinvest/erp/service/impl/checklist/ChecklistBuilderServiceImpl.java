package com.africinvest.erp.service.impl.checklist;

import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.CustomChecklistDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.TeamDefinitionMembershipEnum;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.checklist.IChecklistBuilderService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChecklistBuilderServiceImpl implements IChecklistBuilderService {

  private final CustomChecklistRepository customChecklistRepository;

  private final ChecklistDataRepository checklistDataRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final TransitionSnapshotRepository transitionSnapshotRepository;

  private final TransitionItemRepository transitionItemRepository;

  private final TeamDefinitionRepository teamDefinitionRepository;

  private final CustomChecklistMapper customChecklistMapper;

  private final ChecklistInstanceRepository checklistInstanceRepository;


  @Override
  public CustomChecklistDto saveCustomChecklist(CustomChecklistDto customChecklistDto) {
    CustomChecklist customChecklist =
        customChecklistMapper.customChecklistDtoToCustomChecklist(customChecklistDto);
    customChecklistRepository.save(customChecklist);
    return customChecklistMapper.customChecklistToCustomChecklistDto(customChecklist);
  }


  @Override
  public ResultListWrapper<CustomChecklistDto> getCustomChecklists(int page, int itemPerPage, String searchQuery) {
    Page<CustomChecklist> customChecklistPage = this.customChecklistRepository
        .findAllByActiveTrueAndNameContainingIgnoreCase(searchQuery, PageRequest.of(page - 1, itemPerPage));
    List<CustomChecklist> customChecklist = customChecklistPage.getContent();
    List<CustomChecklistDto> customChecklistDto = new ArrayList<>();
    for (CustomChecklist checklist : customChecklist) {
      customChecklistDto.add(customChecklistMapper.customChecklistToCustomChecklistDto(checklist));
    }
    Long count = customChecklistPage.getTotalElements();
    return new ResultListWrapper<>(count, customChecklistDto);
  }


  @Override
  public List<ChecklistDataDto> getSchemaSubmissionsByWorkflowInstance(Long schemaId,
      Long workflowId) {
    List<ChecklistData> checklistDataList = this.checklistDataRepository
        .findAllByChecklistInstance_IdAndWorkflowInstance_IdOrderById(schemaId, workflowId);
    List<ChecklistDataDto> checklistDataDtoList = new ArrayList<>();
    for (ChecklistData checklistData : checklistDataList) {
      checklistDataDtoList.add(
          customChecklistMapper.checklistDataToChecklistDataDto(checklistData));
    }
    return checklistDataDtoList;
  }

  @Override
  @Transactional
  public CustomChecklistDto deleteCustomChecklist(Long id) {
    CustomChecklist customChecklist = customChecklistRepository.findById(id).orElse(null);
    customChecklist.setActive(false);
    final Date creationDate = new Date();
    TransitionSnapshot recentTransitionSnapshot = transitionSnapshotRepository
        .findFirst1ByOrderByCreationDateDesc();
    TransitionSnapshot transitionSnapshot = new TransitionSnapshot();
    transitionSnapshot.setCreationDate(creationDate);
    if (recentTransitionSnapshot != null) {
      transitionSnapshot.setStatusGroup(recentTransitionSnapshot.getStatusGroup());
      List<TransitionItem> recentTransitionItemList = recentTransitionSnapshot.getTransitionItemList();
      List<TransitionItem> transitionItemList = new ArrayList<>();
      for (TransitionItem transitionItem : recentTransitionItemList) {
        Set<MandatoryFieldsEnum> mandatoryFields = new HashSet<>(
            transitionItem.getMandatoryFields());
        List<TeamMember> validators = new ArrayList<>(transitionItem.getValidators());
        ChecklistInstance checklistInstance = null;
        List<ICApprovalInstrumentType> icApprovalInstrumentTypes = new ArrayList<>(
            transitionItem.getDynamicICApprovalMandatoryFields());
        List<Parameter> parameterList = new ArrayList<>(
            transitionItem.getDynamicSubICApprovalMandatoryFields());
        transitionItemList.add(
            new TransitionItem(transitionItem.getSource(), transitionItem.getDestination(),
                transitionSnapshot, mandatoryFields, validators, checklistInstance,
                transitionItem.getProcessDefinition(), icApprovalInstrumentTypes, parameterList));
      }
      transitionItemRepository.saveAll(transitionItemList);
      transitionSnapshot.setTransitionItemList(transitionItemList);
    } else {
      transitionSnapshot.setStatusGroup(null);
      transitionSnapshot.setTransitionItemList(null);
    }
    transitionSnapshotRepository.save(transitionSnapshot);
    WorkflowDefinition workflowDefinition = new WorkflowDefinition();
    workflowDefinition.setTransitionSnapshot(transitionSnapshot);
    workflowDefinition.setWorkflowModificationDate(creationDate);
    TeamDefinition teamDefinition = this.teamDefinitionRepository
        .findFirst1ByRelatedToOrderByCreationDateDesc(TeamDefinitionMembershipEnum.WORKFLOW);
    workflowDefinition.getCustomWorkflow().setTeamDefinition(teamDefinition);
    workflowDefinition.setStatusGroup(transitionSnapshot.getStatusGroup());
    workflowDefinition.setWorkflowModification(WorkflowModificationEnum.DELETE_CHECKLIST);
    WorkflowDefinition recentWorkflowDefinition = workflowDefinitionRepository
        .findFirst1ByOrderByWorkflowModificationDateDesc();
    if (recentWorkflowDefinition.getCoInvForkStatus() != null) {
      workflowDefinition.setCoInvForkStatus(recentWorkflowDefinition.getCoInvForkStatus());
    }
    if (recentWorkflowDefinition.getCashflowStatusList() != null) {
      workflowDefinition.setCashflowStatusList(
          new ArrayList<>(recentWorkflowDefinition.getCashflowStatusList()));
    }
    workflowDefinitionRepository.save(workflowDefinition);
    return
        customChecklistMapper.customChecklistToCustomChecklistDto(
            this.customChecklistRepository.save(customChecklist));
  }


  @Override
  public boolean checkFilledChecklist(String definition, String submission) {
    boolean result = true;
    JSONObject definitionJsonObject = new JSONObject(definition);
    JSONObject submissionJsonObject = new JSONObject(submission);
    JSONArray components = definitionJsonObject.getJSONArray("components");
    result = validComponents(result, submissionJsonObject, components);

    return result;
  }

  @Override
  public ChecklistInstanceDto getChecklistInstanceByChecklistMetaDataId(Long id) {
    Optional<ChecklistInstance> byId = checklistInstanceRepository.findByChecklistMetaData_Id(id);
    return byId
        .map(customChecklistMapper::checklistInstanceToChecklistInstanceDto)
        .orElse(null);
  }

  @Override
  @Transactional
  public ChecklistInstanceDto cloneChecklistInstanceByChecklistMetaDataId(Long id) {

    Optional<ChecklistInstance> instance = checklistInstanceRepository.findByChecklistMetaData_Id(id);
    if (instance.isPresent()) {
      ChecklistInstance checklistInstance = instance.get();
      ChecklistInstance newInstance = customChecklistMapper.deepCloneChecklistInstance(checklistInstance);
      ChecklistInstance savedChecklistinstance = checklistInstanceRepository.save(newInstance);
      CustomChecklist checklistMetaDataToSave = savedChecklistinstance.getChecklistMetaData();
      checklistMetaDataToSave.setName(checklistMetaDataToSave.getName().concat(" - Copy"));
      checklistMetaDataToSave.setChecklistInstance(savedChecklistinstance);
      customChecklistRepository.save(checklistMetaDataToSave);
      return customChecklistMapper.checklistInstanceToChecklistInstanceDto(savedChecklistinstance);
    }
    return null;

  }

  private boolean validComponents(boolean result, JSONObject submissionJsonObject,
      JSONArray components) {
    for (int i = 0; i < components.length(); i++) {
      if (components.getJSONObject(i).has("key")) {
        String key = components.getJSONObject(i).getString("key");
        if (components.getJSONObject(i).has("mandatory") && components.getJSONObject(i)
            .getBoolean("mandatory")) {
          if (!submissionJsonObject.has(key)) {
            result = false;
            break;
          } else {
            boolean isDateOrDropdownField = key.contains("Date") || key.contains("Dropdown");
            boolean isChecklistItem = key.contains("ChecklistItem");
            boolean isMultiInputField = key.contains("UploadFileInputComponent")
                || key.contains("MultiInputTextComponent");
            boolean isTextInputField = key.contains("InputTextComponent")
                || key.contains("FroalaTextarea1");

            if (isMultiInputField) {
              boolean isMultiInputField_with_emptyValueList = submissionJsonObject
                  .getJSONArray(key)
                  .isEmpty();
              if (isMultiInputField_with_emptyValueList) {
                result = false;
                break;
              }
            } else if (isTextInputField) {
              boolean isTextInputField_with_emptyValue = submissionJsonObject.isNull(key)
                  || Objects.equals(submissionJsonObject.getString(key), "");
              if (isTextInputField_with_emptyValue) {
                result = false;
                break;
              }
            } else if (isDateOrDropdownField) {
              boolean isDateOrDropdownField_with_nullValue = submissionJsonObject.isNull(key);
              if (isDateOrDropdownField_with_nullValue) {
                result = false;
                break;
              }
            } else if (isChecklistItem) {
              boolean isChecklistItem_with_nullResponse = submissionJsonObject
                  .getJSONObject(key)
                  .getString("response")
                  .equals("null");
              if (isChecklistItem_with_nullResponse) {
                result = false;
                break;
              }
            }

          }
        }
      } else if (components.getJSONObject(i).has("components")) {
        result = result && validComponents(result, submissionJsonObject,
            components.getJSONObject(i).getJSONArray("components"));
      }
    }
    return result;
  }
}
