package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.CheckListParametersDto;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.task.DynamicMoreInformationRequestDto;
import com.africinvest.erp.dto.task.DynamicValidationRequestDto;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.enumerations.RequestInformationType;
import com.africinvest.erp.exception.*;
import java.security.Principal;
import java.util.List;

import com.africinvest.erp.exception.custom.DealNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IDynamicDealLifeCycleService {

  @Transactional
  SMRResponseDto submitDynamicStatusModificationRequest(Long dealId, Long requestedStatusId,
      ChecklistDataDto checklistDataDto)
      throws DealNotFoundException, UserNotFoundException, DealLifeCycleNotFoundException, RoleNotFoundException, GlobalFundException;

  @Transactional
  void manageDealFollowOn(Deal deal, Status requestedStatus);

  @Transactional
  void moveToRequestedStatus(Status requestedStatus,
      DynamicStatusModificationRequest request,
      WorkflowInstance workflowInstance);

  void createValidationRequests(Deal deal, Status requestedStatus, AIUser user,
      DynamicStatusModificationRequest request, List<TeamMember> validatorsRole,
      DynamicDealTeam dynamicDealTeam);

  @Transactional
  List<TeamMember> calculateMissingTeamMembers(Deal deal, TransitionItem transitionItem);

  List<DynamicValidationRequestDto> getDynamicValidationRequestListByUser()
      throws UserNotFoundException;

  @Transactional
  void rejectRequest(Long id, String message) throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException;

  @Transactional
  void validateRequest(Long id)
      throws ValidationRequestNotFoundException, OperationNotPermittedException, OperationNotAuthorizedException,
      UserNotFoundException, DealLifeCycleNotFoundException, RoleNotFoundException;

  void manageCoinvDeal(Deal deal, WorkflowInstance workflowInstance);

  @Transactional
  void updateCompanyStatusForAllCompanies();

  @Transactional
  void submitDynamicMoreInformationRequest(Long validationId, Long mirId, String text)
      throws UserNotFoundException, ValidationRequestNotFoundException;

  @Transactional
  List<DynamicMoreInformationRequestDto> getDynamicMoreInformationRequestByConcerned()
      throws UserNotFoundException;

  @Transactional
  void answerToInformationRequest(Long requestId, String text)
      throws MoreInformationRequestNotFoundException;

  void archiveValidationRequestAndMoreInformationRequest(Long reqId,
      RequestInformationType requestInformationType,
      Boolean changeToCurrentTasks)
      throws ValidationRequestNotFoundException, MoreInformationRequestNotFoundException;

  Long getCurrentTasks(Principal principal) throws UserNotFoundException;

  @Transactional
  CheckListParametersDto getCheckListParameters(Long dealId) throws DealNotFoundException;

  @Transactional
  ChecklistData attachChecklistDataToWorkflowInstance(ChecklistDataDto checklistDataDto,
      WorkflowInstance workflowInstance);

  @Transactional
  TransitionItem fetchTransitionBySourceAndDestination(Long requestedStatusId, Deal deal);

  public void manageCompanyStatus(Deal deal);


  Boolean checkDealFundNeed(Long dealId);
}
