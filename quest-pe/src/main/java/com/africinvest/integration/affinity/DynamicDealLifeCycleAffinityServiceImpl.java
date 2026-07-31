package com.africinvest.integration.affinity;

import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.SMRResponseEnum;
import com.africinvest.erp.exception.DealLifeCycleNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class DynamicDealLifeCycleAffinityServiceImpl implements IDynamicDealLifeCycleAffinityService {


  private final DealRepository dealRepository;
  private final WorkflowInstanceRepository workflowInstanceRepository;
  private final DynamicStatusModificationRequestRepository requestRepository;
  private final StatusRepository statusRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final AIUserRepository aiUserRepository;
  private final CustomChecklistMapper customChecklistMapper;
  private final DealStaticFieldsDataIntegrityAffinityServiceImpl dealStaticFieldsDataIntegrityAffinityService;
  @Lazy
  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;
  @Value("${affinity.defaultUserLogin}")
  String defaultUserLogin;
  private Map<String, String> componentTypeToDefaultValue = new HashMap<>() {
    {
      put("ChecklistItem", "{\"response\":\"YES\",\"comment\":\"\"}");
      put("Dropdown", "null");
      put("FroalaTextarea", "null");
      put("Date", "null");
      put("InputTextComponent", "\"\"");
      put("MultiInputTextComponent", "[]");

    }
  };

  @Override
  @Transactional
  public SMRResponseDto submitDynamicStatusModificationRequestAffinity(Long dealId,
      Long requestedStatusId,
      ChecklistDataDto checklistDataDto)
      throws DealNotFoundException, UserNotFoundException, DealLifeCycleNotFoundException {
    SMRResponseDto result = new SMRResponseDto();
    AIUser user = aiUserRepository.findByLogin(defaultUserLogin);
    if (user == null) {
      throw new UserNotFoundException();
    }
    Deal deal = null;
    if (dealId > 0) {
      deal = dealRepository.findById(dealId).orElse(null);
    } else if (dealId < 0 && checklistDataDto.getId() != null) {
      ChecklistData checklistData = checklistDataRepository.findById(checklistDataDto.getId())
          .orElse(null);
      deal = dealRepository.findById(
          checklistData.getWorkflowInstance().getDynamicLifeCycle().getDeal().getId()).orElse(null);
    }
    if (deal == null) {
      throw new DealNotFoundException();
    }
    Status requestedStatus = statusRepository.findById(requestedStatusId).orElse(null);
    TransitionItem transitionItem = dynamicDealLifeCycleService.fetchTransitionBySourceAndDestination(requestedStatusId, deal);
    if (transitionItem == null) {
      result.setResponse(SMRResponseEnum.NotPermittedTransition);
      return result;
    }
    List<TeamMember> missingTeamMembers = dynamicDealLifeCycleService.calculateMissingTeamMembers(deal, transitionItem);
    if (!missingTeamMembers.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingTeamMembers);
      result.setMissingTeamMembers(
          workflowDefinitionMapper.teamMemberListToTeamMemberDtoList(missingTeamMembers));
      return result;
    }
    List<MandatoryFieldsEnum> missingMandatoryFields = dealStaticFieldsDataIntegrityAffinityService.getNotFilledMandatoryFields(dealId,
        requestedStatusId);
    if (!missingMandatoryFields.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingMandatoryFields);
      result.setMissingMandatoryFields(missingMandatoryFields);
      return result;
    }
    WorkflowInstance workflowInstance = deal.getDynamicLifeCycle().getWorkflowInstance();
    if ((transitionItem.getChecklistInstance() != null) && (checklistDataDto == null)) {
      generateDefaultChecklistSubmission(transitionItem.getChecklistInstance().getDefinition());
      checklistDataDto = new ChecklistDataDto();
      ChecklistInstance checklistInstance = transitionItem.getChecklistInstance();
      checklistDataDto
          .setChecklistInstanceDto(
              customChecklistMapper.checklistInstanceToChecklistInstanceDto(checklistInstance));
      checklistDataDto.setSubmission(
          generateDefaultChecklistSubmission(checklistInstance.getDefinition()));
      checklistDataDto.setWorkflowInstanceId(workflowInstance.getId());
    }
    ChecklistData checklistData = dynamicDealLifeCycleService.attachChecklistDataToWorkflowInstance(checklistDataDto,
        workflowInstance);
    DynamicStatusModificationRequest request = new DynamicStatusModificationRequest(user, deal,
        requestedStatus,
        transitionItem, checklistData);
    request = requestRepository.save(request);
    List<TeamMember> validatorsRole = transitionItem.getValidators();
    if (!validatorsRole.isEmpty()) {
      dynamicDealLifeCycleService.createValidationRequests(deal, requestedStatus, user, request, validatorsRole,
          deal.getDynamicDealTeam());
      result.setResponse(SMRResponseEnum.RequestSent);
    } else {
      dynamicDealLifeCycleService.moveToRequestedStatus(requestedStatus, request, workflowInstance);
      dynamicDealLifeCycleService.manageCompanyStatus(deal);
      dynamicDealLifeCycleService.manageCoinvDeal(deal, workflowInstance);
      result.setResponse(SMRResponseEnum.RequestSentAndAutoValidated);
    }
    workflowInstanceRepository.save(workflowInstance);
    System.out.println(
        "submitDynamicStatusModificationRequestAffinity response=>" + result.getResponse());
    return result;
  }

  public String generateDefaultChecklistSubmission(String definiton) {
    String submission = "{";
    JSONObject json = new JSONObject(definiton);
    JSONArray array = json.getJSONArray("components");
    for (int i = 0; i < array.length(); i++) {
      JSONArray componentList = array.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < componentList.length(); j++) {
        submission += componentList.getJSONObject(j).getString("key") + ":"
            + componentTypeToDefaultValue.get(componentList.getJSONObject(j).getString("type"))
            + ",";
      }
    }
    submission = submission.substring(0, submission.length() - 1);
    submission += "}";
    return submission;
  }


}
