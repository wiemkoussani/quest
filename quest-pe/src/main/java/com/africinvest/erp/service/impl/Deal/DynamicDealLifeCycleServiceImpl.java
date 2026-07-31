package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.CheckListParametersDto;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.commons.PushNotificationMessage;
import com.africinvest.erp.dto.task.DynamicMoreInformationRequestDto;
import com.africinvest.erp.dto.task.DynamicMoreInformationRequestFactoryWrapper;
import com.africinvest.erp.dto.task.DynamicValidationRequestDto;
import com.africinvest.erp.dto.task.DynamicValidationRequestFactoryWrapper;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Deal.IDealDataIntegrityService;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DynamicDealLifeCycleServiceImpl implements IDynamicDealLifeCycleService {

  private final DealRepository dealRepository;
  private final FollowOnDealRepository followOnDealRepository;
  private final SessionBean sessionBean;
  private final WorkflowInstanceRepository workflowInstanceRepository;
  private final DynamicStatusModificationRequestRepository requestRepository;
  private final StatusRepository statusRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final TransitionItemRepository transitionItemRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
  private final IDealLifeCycleMailSenderFacadeService iMailSender;
  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final DynamicLifeCycleRepository dynamicLifeCycleRepository;
  private final DynamicDealTeamRepository dynamicDealTeamRepository;
  private final AIUserRepository aiUserRepository;
  private final ICompanyDealService companyDealService;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final FundRepository fundRepository;
  @Lazy
  private final IProcessInstanceService processInstanceService;
  private final ProcessInstanceRepository processInstanceRepository;
  private final IPushNotificationService pushNotificationService;
  private final WorkflowDefinitionRepository workflowDefinitionRepository;
  private final TaskFactoryService taskFactoryService;
  private final CustomChecklistMapper customChecklistMapper;
  private final GICSMapper gICSMapper;
  private final LocationMapper locationMapper;
  private final CompanyStatusDefinitionRepository companyStatusDefinitionRepository;
  private final CompanyRepository companyRepository;
  private final IDealDataIntegrityService dynamicDealLifeCycleDataIntegrityService;
  private final CoInvDealServiceImpl coInvDealService;
  @Value("${affinity.defaultUserLogin}")
  String defaultUserLogin;
  @Value("${application.globalFundBehavior}")
  private boolean isGlobalFundBehavior;

  @Override
  @Transactional
  public SMRResponseDto submitDynamicStatusModificationRequest(Long dealId, Long requestedStatusId,
      ChecklistDataDto checklistDataDto)
      throws DealNotFoundException, UserNotFoundException, DealLifeCycleNotFoundException, RoleNotFoundException, GlobalFundException {
    SMRResponseDto result = new SMRResponseDto();
    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    Deal deal = getDeal(dealId, checklistDataDto);
    Status requestedStatus = statusRepository.findById(requestedStatusId).orElse(null);
    TransitionItem transitionItem = fetchTransitionBySourceAndDestination(requestedStatusId, deal);
    if (transitionItem == null) {
      result.setResponse(SMRResponseEnum.NotPermittedTransition);
      return result;
    }
    WorkflowInstance workflowInstance = deal.getDynamicLifeCycle().getWorkflowInstance();
    if (!deal.getCoInvestments().isEmpty() && requestedStatus
        .equals(workflowInstance.getDynamicLifeCycle().getWorkflowDefinition()
            .getCoInvForkStatus())) {
      List<ProcessInstanceStateEnum> ongoingProcess = Arrays.asList(ProcessInstanceStateEnum.IN_PROGRESS, ProcessInstanceStateEnum.PAUSED);
      Boolean exists = processInstanceRepository.existsProcessInstancesByDealIdAndStateIn(dealId, ongoingProcess);
      if (exists) {
        result.setResponse(SMRResponseEnum.NotPermittedTransitionWithOngoingProcess);
        return result;
      }
    }
    List<TeamMember> missingTeamMembers = calculateMissingTeamMembers(deal, transitionItem);
    if (!missingTeamMembers.isEmpty()) {
      result.setResponse(SMRResponseEnum.MissingTeamMembers);
      result.setMissingTeamMembers(
          workflowDefinitionMapper.teamMemberListToTeamMemberDtoList(missingTeamMembers));
      return result;
    }
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findByTransitionSnapshotId(
        transitionItem.getTransitionSnapshot().getId());
    SMRResponseDto result1 = checkIfFundIsRequired(workflowDefinition, requestedStatus, deal, result);
    if (result1 != null) {
      return result1;
    }
    dynamicDealLifeCycleDataIntegrityService.setMissingFields(dealId, requestedStatusId, result);

    if (result.hasMissingData()) {
      return result;
    }
    if ((transitionItem.getChecklistInstance() != null) && (checklistDataDto == null)) {
      result.setResponse(SMRResponseEnum.RequireChecklist);

      result.setChecklistInstance(customChecklistMapper.checklistInstanceToChecklistInstanceDto(
          transitionItem.getChecklistInstance()
      ));
      result.setChecklistData(
          getChecklistData(workflowInstance, transitionItem.getChecklistInstance())
      );
      return result;
    }
    ChecklistData checklistData = attachChecklistDataToWorkflowInstance(checklistDataDto,
        workflowInstance);
    DynamicStatusModificationRequest request = new DynamicStatusModificationRequest(user, deal,
        requestedStatus,
        transitionItem, checklistData);
    request.setApplicant(user);
    request.setDeal(deal);
    request.setRequestedStatus(requestedStatus);
    request.setTransitionItem(transitionItem);
    request.setCheckListData(checklistData);
    requestRepository.save(request);
    List<TeamMember> validatorsRole = transitionItem.getValidators();
    if (!validatorsRole.isEmpty()) {
      createValidationRequests(deal, requestedStatus, user, request, validatorsRole,
          deal.getDynamicDealTeam());
      result.setResponse(SMRResponseEnum.RequestSent);
    } else if (transitionItem.getProcessDefinition() != null) {
      launchProcess(deal, request);
      result.setResponse(SMRResponseEnum.ProcessLanched);
    } else {
      moveToRequestedStatus(requestedStatus, request, workflowInstance);
      manageCompanyStatus(deal);
      manageCoinvDeal(deal, workflowInstance);
      manageDealFollowOn(deal, requestedStatus);
      result.setResponse(SMRResponseEnum.RequestSentAndAutoValidated);
      deal.setAuditField(!deal.isAuditField());
    }
    requestRepository.save(request);
    workflowInstanceRepository.save(workflowInstance);
    return result;
  }

  public SMRResponseDto checkIfFundIsRequired(WorkflowDefinition workflowDefinition, Status requestedStatus, Deal deal,
      SMRResponseDto result)
      throws GlobalFundException {
    if (workflowDefinition.getCashflowStatusList().stream().mapToLong(Status::getId).boxed()
        .anyMatch(e -> e.equals(requestedStatus.getId()))
        || requestedStatus.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO)) {
      if (deal.getFirstInvestment().getInvestmentEntity() == null) {
        if (isGlobalFundBehavior) {
          InvestmentEntity globalInvestment = new InvestmentEntity();
          List<Fund> globalFunds = fundRepository.findByGlobalTrue();
          if (globalFunds.isEmpty() || globalFunds.size() > 1) {
            throw new GlobalFundException();
          }
          globalInvestment.setInvestmentEntity(globalFunds.get(0));
          globalInvestment.setInvestmentSize(deal.getTicketSize());
          deal.setFirstInvestment(investmentEntityRepository.save(globalInvestment));
        } else {
          result.setResponse(SMRResponseEnum.NotPermittedTransitionWithoutFund);
          return result;
        }
      }
    }
    return null;
  }

  public Deal getDeal(Long dealId, ChecklistDataDto checklistDataDto) throws DealNotFoundException {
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
    return deal;
  }

  private void launchProcess(Deal deal, DynamicStatusModificationRequest request)
      throws RoleNotFoundException {
    List<TeamMember> processTeamMemberList = new ArrayList<>();
    List<TeamMember> dealTeamMemberList = new ArrayList<>();
    Set<TeamMember> teamMemberNotFoundList = new HashSet<>();
    String exceptionError = "";
    ProcessDefinition processDefinition = request.getTransitionItem().getProcessDefinition();
    ProcessInstance processInstance = processInstanceService.createProcessInstance(deal,
        processDefinition);
    teamMemberNotFoundList = getMissingTeamMembers(deal, processTeamMemberList, dealTeamMemberList, processDefinition);
    if (!teamMemberNotFoundList.isEmpty()) {
      for (TeamMember teamMember : teamMemberNotFoundList) {
        exceptionError += teamMember.getLabel() + ", ";
      }
      throw new RoleNotFoundException("Role not found in this deal are " + exceptionError);
    }
    processInstance.setDynamicStatusModificationRequest(request);
    processInstanceRepository.save(processInstance);
    processInstanceService.launchFirstSteps(processInstance, deal);
  }

  public Set<TeamMember> getMissingTeamMembers(Deal deal, List<TeamMember> processTeamMemberList, List<TeamMember> dealTeamMemberList,
      ProcessDefinition processDefinition) {
    Set<TeamMember> teamMemberNotFoundList;
    for (ProcessStepDefinition processStepDefinition : processDefinition.getSteps()) {
      if (processStepDefinition.getType().equals(StepTypeEnum.VALIDATION)) {
        processTeamMemberList.addAll(processStepDefinition.getValidators());
      } else if (processStepDefinition.getType().equals(StepTypeEnum.DOCUMENTS)) {
        for (ProcessArtifactDefinition processArtifactDefinition : processStepDefinition
            .getProcessArtifactDefinitions()) {
          processTeamMemberList.addAll(processArtifactDefinition.getUploaders());
          processTeamMemberList.addAll(processArtifactDefinition.getValidators());
        }
      } else if (processStepDefinition.getType().equals(StepTypeEnum.CHECKLIST)) {
        processTeamMemberList.addAll(
            processStepDefinition.getProcessChecklistDefinition().getAssignees());
        processTeamMemberList.addAll(
            processStepDefinition.getProcessChecklistDefinition().getValidators());

      } else if (processStepDefinition.getType().equals(StepTypeEnum.MANDATORY_FIELDS_fORM)) {
        processTeamMemberList.addAll(
            processStepDefinition.getProcessMandatoryFieldsDefinition().getAssignees());
        processTeamMemberList.addAll(
            processStepDefinition.getProcessMandatoryFieldsDefinition().getValidators());

      }

    }
    for (TeamMemberInstance teamMemberInstance : deal.getDynamicDealTeam().getTeamMembers()) {
      if (teamMemberInstance.getConcreteUser() != null) {
        dealTeamMemberList.add(teamMemberInstance.getTeamMember());
      }
    }
    teamMemberNotFoundList = processInstanceService.extractMissingRoles(dealTeamMemberList,
        processTeamMemberList);
    return teamMemberNotFoundList;
  }

  @Transactional
  @Override
  public ChecklistData attachChecklistDataToWorkflowInstance(ChecklistDataDto checklistDataDto,
      WorkflowInstance workflowInstance) {
    ChecklistData checklistData = null;
    if ((checklistDataDto != null)
        && (checklistDataDto.getSubmission() != null)) {
      checklistData = customChecklistMapper.checklistDataDtoToChecklistData(checklistDataDto);
      checklistData.setWorkflowInstance(workflowInstance);
      checklistData.setSubmissionTime(new Date());
      workflowInstance.getChecklists().add(checklistData);
      checklistDataRepository.save(checklistData);
      workflowInstanceRepository.save(workflowInstance);
    }
    return checklistData;
  }

  @Transactional
  @Override
  public TransitionItem fetchTransitionBySourceAndDestination(Long requestedStatusId, Deal deal) {
    TransitionSnapshot transitionSnapshot = deal.getDynamicLifeCycle().getWorkflowDefinition()
        .getTransitionSnapshot();
    Long sourceStatusId = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus()
        .getId();
    return transitionItemRepository.findByTransitionSnapshotAndSourceIdAndDestinationId(
        transitionSnapshot,
        sourceStatusId, requestedStatusId);
  }

  @Override
  @Transactional
  public void manageCompanyStatus(Deal deal) {

    Company dealCompany = deal.getCompany();
    updateCompanyStatus(dealCompany);
    companyDealService.save(dealCompany);
  }

  @Override
  @Transactional
  public void manageDealFollowOn(Deal deal, Status requestedStatus) {
    WorkflowDefinition workflowDefinition = deal.getDynamicLifeCycle().getWorkflowDefinition();
    List<Status> statuses = workflowDefinition.getFollowOnApprovalStatus();
    if (statuses.contains(requestedStatus) && deal.getFollowOnDeals().size() > 0) {
      Double investmentSize = null;
      if (deal.getFirstInvestment().getInvestmentSize() != null) {
        investmentSize = deal.getFirstInvestment().getInvestmentSize();
      }
      List<FollowOnDeal> followOnDeals = new ArrayList<>();
      for (FollowOnDeal followOn : deal.getFollowOnDeals()) {
        if (!followOn.isApproved()) {
          if (investmentSize != null && followOn.getFirstInvestment().getInvestmentSize() != null) {
            investmentSize += followOn.getFirstInvestment().getInvestmentSize();
          }
          followOn.setApproved(true);
          followOnDeals.add(followOn);
        }
      }
      if (!followOnDeals.isEmpty()) {
        followOnDealRepository.saveAll(followOnDeals);
      }
      deal.getFirstInvestment().setInvestmentSize(investmentSize);
      dealRepository.save(deal);
    }

  }

  @Transactional
  @Override
  public void moveToRequestedStatus(Status requestedStatus,
      DynamicStatusModificationRequest request,
      WorkflowInstance workflowInstance) {
    workflowInstance.setCurrentStatus(requestedStatus);
    workflowInstance.getHistory().put(requestedStatus.getLabel(), new Date());
    request.setValidated(true);
    requestRepository.save(request);
  }

  @Override
  public void createValidationRequests(Deal deal, Status requestedStatus, AIUser user,
      DynamicStatusModificationRequest request, List<TeamMember> validatorsRole,
      DynamicDealTeam dynamicDealTeam) {
    List<TeamMemberInstance> relatedTeamMemberInstanceList = teamMemberInstanceRepository
        .findAllByDynamicDealTeam_IdAndTeamMemberIsInAndActiveTrue(dynamicDealTeam.getId(),
            validatorsRole);
    List<DynamicValidationRequest> validationRequestList = new ArrayList<>();
    for (TeamMemberInstance teamMemberInstance : relatedTeamMemberInstanceList) {
      AIUser validator = teamMemberInstance.getConcreteUser();
      DynamicValidationRequestFactoryWrapper validationRequestWrapper = new DynamicValidationRequestFactoryWrapper(
          validator, requestedStatus, request, deal, user);
      TaskFactory<DynamicValidationRequestFactoryWrapper> taskFactory = new TaskFactory<>(
          taskFactoryService);
      DynamicValidationRequest validationRequest = (DynamicValidationRequest) taskFactory
          .createTask(SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST, validationRequestWrapper);
      System.out.println(
          "[email sent] user: " + validator.getUsername() + " email: " + validator.getEmail());
      iMailSender.sendEmailStatusModificationRequest(request, validator);
      validationRequestList.add(validationRequest);
    }
    dynamicValidationRequestRepository.saveAll(validationRequestList);
  }

  @Transactional
  @Override
  public List<TeamMember> calculateMissingTeamMembers(Deal deal, TransitionItem transitionItem) {
    Set<TeamMember> missingTeamMembers = new HashSet<>();
    List<TeamMember> requiredTeamMembersForTransitionValidation = transitionItem.getValidators();
    for (TeamMember requiredMember : requiredTeamMembersForTransitionValidation) {
      if (teamMemberInstanceRepository.countByDynamicDealTeamIsAndTeamMemberIsAndActiveTrue(
          deal.getDynamicDealTeam(), requiredMember) == 0) {
        missingTeamMembers.add(requiredMember);
      }
    }
    ProcessDefinition processDefinition = transitionItem.getProcessDefinition();
    if (processDefinition != null) {
      List<TeamMember> processTeamMemberList = new ArrayList<>();
      List<TeamMember> dealTeamMemberList = new ArrayList<>();
      Set<TeamMember> teamMemberNotFoundList = getMissingTeamMembers(deal, processTeamMemberList, dealTeamMemberList, processDefinition);
      missingTeamMembers.addAll(teamMemberNotFoundList);

    }
    return missingTeamMembers.stream().toList();
  }

  @Override
  public List<DynamicValidationRequestDto> getDynamicValidationRequestListByUser()
      throws UserNotFoundException {
    AIUser validator = sessionBean.getUser();
    if (validator == null) {
      throw new UserNotFoundException();
    }
    List<DynamicValidationRequest> dynamicValidationRequests = dynamicValidationRequestRepository
        .findByValidatorIdAndStatusAndHasMoreInformationRequestFalseOrderByCreationDateDesc(validator.getId(),
            TaskStatusEnum.NOT_ANSWERED);
    return workflowDefinitionMapper.
        dynamicValidationRequestListToDynamicValidationRequestDtoList(dynamicValidationRequests);
  }

  @Override
  @Transactional
  public void rejectRequest(Long id, String message) throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException {
    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    System.out.println(id);
    DynamicValidationRequest valReq = dynamicValidationRequestRepository.findById(id).orElse(null);
    if (valReq == null) {
      throw new ValidationRequestNotFoundException();
    }
    if (!user.equals(valReq.getValidator())) {
      throw new OperationNotAuthorizedException();
    }
    if (valReq.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      throw new OperationNotPermittedException();
    }

    valReq.setStatus(TaskStatusEnum.REJECTED);
    valReq.setRejectionMessage(message);
    valReq = dynamicValidationRequestRepository.save(valReq);

    DynamicStatusModificationRequest dynamicStatusModificationRequest = valReq
        .getDynamicStatusModificationRequest();

    dynamicStatusModificationRequest.setValidated(false);
    requestRepository.save(dynamicStatusModificationRequest);
    /*************** send email *************/
    iMailSender.sendEmailRejectRequest(valReq);
    /*************************************/
    // delete related validation Request
    dynamicMoreInformationRequestRepository
        .deleteByDynamicValidationRequestDynamicStatusModificationRequest(
            dynamicStatusModificationRequest);
    dynamicValidationRequestRepository.deleteByDynamicStatusModificationRequest(
        dynamicStatusModificationRequest);
  }

  @Override
  @Transactional
  public void validateRequest(Long id)
      throws ValidationRequestNotFoundException, OperationNotPermittedException, OperationNotAuthorizedException,
      UserNotFoundException, DealLifeCycleNotFoundException, RoleNotFoundException {

    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }

    DynamicValidationRequest valReq = dynamicValidationRequestRepository.findById(id).orElse(null);
    if (valReq == null) {
      throw new ValidationRequestNotFoundException();
    }

    if (valReq.getDynamicStatusModificationRequest().getValidated() != null) {
      throw new OperationNotPermittedException();
    }

    if (!user.equals(valReq.getValidator())) {
      throw new OperationNotAuthorizedException();
    }

    if (valReq.getStatus().equals(TaskStatusEnum.VALIDATED)) {
      throw new OperationNotPermittedException();
    }

    valReq.setStatus(TaskStatusEnum.VALIDATED);
    valReq = dynamicValidationRequestRepository.save(valReq);
    DynamicStatusModificationRequest dynamicStatusModificationRequest = valReq
        .getDynamicStatusModificationRequest();
    Deal deal = dynamicStatusModificationRequest.getDeal();
    if (dynamicValidationRequestRepository.countByDynamicStatusModificationRequestIdAndStatus(
        dynamicStatusModificationRequest.getId(), TaskStatusEnum.NOT_ANSWERED) == 0) {
      if (dynamicStatusModificationRequest.getTransitionItem().getProcessDefinition() != null) {
        launchProcess(deal, dynamicStatusModificationRequest);
      } else {
        WorkflowInstance workflowInstance = valReq.getWorkflowInstance();
        Status requestedStatus = valReq.getRequestedStatus();
        workflowInstance.setCurrentStatus(requestedStatus);
        workflowInstance.getHistory().put(requestedStatus.getLabel(), new Date());
        dynamicStatusModificationRequest.setValidated(true);
        requestRepository.save(dynamicStatusModificationRequest);
        workflowInstanceRepository.save(workflowInstance);
        iMailSender.sendEmailDealStatusChanged(deal.getId(), requestedStatus.getLabel());
        manageCompanyStatus(deal);
        manageCoinvDeal(deal, workflowInstance);
        manageDealFollowOn(deal, requestedStatus);
      }
      /*********** send email **************/
      iMailSender.sendEmailValidateRequest(valReq.getId());
      /************************************/
    }
  }

  @Override
  public void manageCoinvDeal(Deal deal, WorkflowInstance workflowInstance) {
    if (deal.getInvestmentTypeParameter() != null) {
      if (deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.COINV)
          && workflowInstance.getCurrentStatus()
          .equals(workflowInstance.getDynamicLifeCycle().getWorkflowDefinition()
              .getCoInvForkStatus())) {
        for (InvestmentEntity coInvestment : deal.getCoInvestments()) {
          coInvDealService.cloneCoinvDeal(deal, workflowInstance, coInvestment);
        }
        deal.getCoInvestments().clear();
        dealRepository.save(deal);
      }
    }
  }


  @Override
  @Transactional(isolation = Isolation.READ_UNCOMMITTED)
  public void updateCompanyStatusForAllCompanies() {
    List<Company> companyList = companyRepository.findByCategory(AfricinvestEntityCategoryEnum.DEAL);
    int size = companyList.size();
    int count = 0;
    System.out.println("COMPANY SIZE : " + size);
    for (Company company : companyList) {
      updateCompanyStatus(company);
      count++;
      System.out.println("PROGRESS : " + count + "/" + size);
    }
    companyRepository.saveAll(companyList);

  }

  @Transactional
  public void updateCompanyStatus(Company company) {

    CompanyStatusDefinition companyStatusDefinition = companyStatusDefinitionRepository.findFirst1ByOrderByCreationDateDesc();
    // companyStatus it must not be NULL, it should be IDENTIFIED, PIPELINE,
    // INPORTFOLIO, EXITED
    List<Deal> allCompanyDeals = company.getDeals();
    List<Deal> allCompanyDealsFollowInExcluded = new ArrayList<>();
    InvestmentTypeParameter followOnInv = investmentTypeParameterRepository.findInvestmentTypeParameterByInvestmentType(
        DealTypeEnum.FOLLOWONINV);
    for (Deal aDeal : allCompanyDeals) {
      if (aDeal.getInvestmentTypeParameter().getId()
          != followOnInv.getId()) {
        allCompanyDealsFollowInExcluded.add(aDeal);
      }
    }
    List<Status> allDealsCurrentStatus = new ArrayList<>();
    for (Deal dealItr : allCompanyDealsFollowInExcluded) {
      if (dealItr.getDynamicLifeCycle() != null) {
        Status dealStatus = dealItr.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus();
        allDealsCurrentStatus.add(dealStatus);
      }
    }
    CompanyDynamicStatusEnum calculatedCompanyStatus = calculateCompanyStatus(
        companyStatusDefinition, allDealsCurrentStatus);
    company.setDynamicCompanyStatus(calculatedCompanyStatus);

  }

  public CompanyDynamicStatusEnum calculateCompanyStatus(
      CompanyStatusDefinition companyStatusDefinition, List<Status> allDealsCurrentStatus) {

    for (CompanyStatusConfig companyStatusConfig : companyStatusDefinition.getCompanyStatusConfigList()) {
      boolean ruleSatisfied = false;
      Set<DealStatusEnum> configStatus = companyStatusConfig.getStatusTypes().stream()
          .collect(Collectors.toSet());
      Set<DealStatusEnum> dealStatus = allDealsCurrentStatus.stream().map(Status::getRelatedConcreteStatus).collect(Collectors.toSet());
      if (companyStatusConfig.getDealCardinality() == DealCardinalityEnum.ALL) {
        ruleSatisfied = configStatus.containsAll(dealStatus);
      } else if (companyStatusConfig.getDealCardinality() == DealCardinalityEnum.ONE) {
        ruleSatisfied = dealStatus.stream().anyMatch(configStatus::contains);
      }

      if (ruleSatisfied) {
        return companyStatusConfig.getCompanyStatus();
      }
    }
    return companyStatusDefinition.getDefaultStatus();
  }

  @Override
  @Transactional
  public void submitDynamicMoreInformationRequest(Long validationId, Long mirId, String text)
      throws UserNotFoundException, ValidationRequestNotFoundException {
    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    if (mirId != null) {
      DynamicMoreInformationRequest miReq = dynamicMoreInformationRequestRepository.findById(mirId)
          .orElse(null);
      miReq.setCurrentMoreInformationRequest(false);
      dynamicMoreInformationRequestRepository.save(miReq);
    }
    DynamicValidationRequest dynamicValidationRequest = dynamicValidationRequestRepository.findById(
        validationId).orElse(null);
    if (dynamicValidationRequest == null) {
      throw new ValidationRequestNotFoundException();
    }
    dynamicValidationRequest.setHasMoreInformationRequest(true);
    dynamicValidationRequestRepository.save(dynamicValidationRequest);
    DynamicMoreInformationRequestFactoryWrapper moreInfoRequestWrapper = new DynamicMoreInformationRequestFactoryWrapper(
        dynamicValidationRequest, user, dynamicValidationRequest.getCreatedBy(), text);
    TaskFactory<DynamicMoreInformationRequestFactoryWrapper> taskFactory = new TaskFactory<DynamicMoreInformationRequestFactoryWrapper>(
        taskFactoryService);
    DynamicMoreInformationRequest infoRequest = (DynamicMoreInformationRequest) taskFactory
        .createTask(SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST, moreInfoRequestWrapper);
    dynamicMoreInformationRequestRepository.save(infoRequest);
    iMailSender.sendEmailSubmitMoreInformationRequest(infoRequest.getId());
  }

  @Override
  @Transactional
  public List<DynamicMoreInformationRequestDto> getDynamicMoreInformationRequestByConcerned()
      throws UserNotFoundException {
    AIUser user = sessionBean.getUser();
    if (user == null) {
      throw new UserNotFoundException();
    }
    List<DynamicMoreInformationRequest> infoRequestSentToMe = dynamicMoreInformationRequestRepository
        .findByConcernedAndAnswerIsNull(user);
    List<DynamicMoreInformationRequest> infoRequestSentByMe = dynamicMoreInformationRequestRepository
        .findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatus(
            user, TaskStatusEnum.NOT_ANSWERED);
    List<DynamicMoreInformationRequest> dynamicMoreInformationRequestList = new ArrayList<>();
    dynamicMoreInformationRequestList.addAll(infoRequestSentByMe);
    dynamicMoreInformationRequestList.addAll(infoRequestSentToMe);
    return workflowDefinitionMapper.dynamicMoreInformationRequestListToDynamicMoreInformationRequestDtoList(
        dynamicMoreInformationRequestList);
  }

  @Override
  @Transactional
  public void answerToInformationRequest(Long requestId, String text)
      throws MoreInformationRequestNotFoundException {
    DynamicMoreInformationRequest infoRequest = dynamicMoreInformationRequestRepository.findById(
        requestId).orElse(null);
    if (infoRequest == null) {
      throw new MoreInformationRequestNotFoundException();
    }
    infoRequest.setAnswer(text);
    PushNotificationMessage pushNotificationMessage = new PushNotificationMessage("newTask",
        "New Task Received");
    this.pushNotificationService.pushToUserAfterTransactionCommit(
        infoRequest.getCreatedBy().getId() + QuestAppTypeEnum.ERP.toString(),
        pushNotificationMessage);
    infoRequest.getDynamicValidationRequest().setSeen(false);
    dynamicMoreInformationRequestRepository.save(infoRequest);
    iMailSender.sendEmailAnswerToInformationRequest(infoRequest.getId());
  }


  @Override
  @Transactional
  public void archiveValidationRequestAndMoreInformationRequest(Long reqId,
      RequestInformationType requestType,
      Boolean changeToCurrentTasks)
      throws ValidationRequestNotFoundException, MoreInformationRequestNotFoundException {
    if (requestType.equals(RequestInformationType.ANSWERED_INFORMATION_REQUEST)
        || requestType.equals(RequestInformationType.INFORMATION_REQUEST)) {
      DynamicMoreInformationRequest mir = dynamicMoreInformationRequestRepository.findById(reqId)
          .orElse(null);
      if (mir == null) {
        throw new MoreInformationRequestNotFoundException();
      }
      mir.setArchived(changeToCurrentTasks);
      dynamicMoreInformationRequestRepository.save(mir);
    }
    if (requestType.equals(RequestInformationType.VALIDATION_REQUEST)) {
      DynamicValidationRequest validationRequest = dynamicValidationRequestRepository.findById(
          reqId).orElse(null);
      if (validationRequest == null) {
        throw new ValidationRequestNotFoundException();
      }
      validationRequest.setArchived(changeToCurrentTasks);
      dynamicValidationRequestRepository.save(validationRequest);
    }
  }

  @Override
  public Long getCurrentTasks(Principal principal) throws UserNotFoundException {
    AIUser user = aiUserRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    Long sizeVR = dynamicValidationRequestRepository
        .countByValidatorAndStatusAndHasMoreInformationRequestFalseAndArchivedFalseOrderByCreationDateDesc(
            user,
            TaskStatusEnum.NOT_ANSWERED);
    Long sizeMIR = dynamicMoreInformationRequestRepository
        .countByCreatedByAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatusAndArchivedFalseOrderByCreationDateDesc(
            user, TaskStatusEnum.NOT_ANSWERED);
    return sizeMIR + sizeVR;
  }

  @Override
  @Transactional
  public CheckListParametersDto getCheckListParameters(Long dealId) throws DealNotFoundException {
    CheckListParametersDto checkListParameters = new CheckListParametersDto();
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Company company = deal.getCompany();
      checkListParameters.setCompanyName(company.getName());
      checkListParameters.setDropboxLink(deal.getDropboxLink());
      if (company.getFullAddress() != null && company.getFullAddress().getCountry() != null) {
        checkListParameters.setCountry(locationMapper.locationToLocationDto(company.getFullAddress().getCountry()));
      }
      checkListParameters.setActivity(new ArrayList<>());

      for (GICS gics : company.getSectors()) {
        checkListParameters.getActivity().add(gICSMapper.gicsToGICSDto(gics));
      }
      return checkListParameters;
    } else {
      throw new DealNotFoundException();
    }
  }


  @Override
  public Boolean checkDealFundNeed(Long dealId) {
    DynamicLifeCycle dynamicLifeCycle = dealRepository.findById(dealId).get().getDynamicLifeCycle();
    if (this.isFundNeededCashflowRelated(dynamicLifeCycle) || this.isFundNeededStatusTypeRelated(dynamicLifeCycle)) {
      return true;
    } else {
      return false;
    }
  }

  private boolean isFundNeededCashflowRelated(DynamicLifeCycle dynamicLifeCycle) {
    return dynamicLifeCycle.getWorkflowDefinition().getCashflowStatusList().stream()
        .mapToLong(Status::getId).boxed().anyMatch(
            e -> e.equals(dynamicLifeCycle.getWorkflowInstance().getCurrentStatus().getId()));
  }

  private boolean isFundNeededStatusTypeRelated(DynamicLifeCycle dynamicLifeCycle) {
    Status currentStatus = dynamicLifeCycle.getWorkflowInstance().getCurrentStatus();
    return currentStatus.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO);
  }

  private ChecklistDataDto getChecklistData(WorkflowInstance workflowInstance,
      ChecklistInstance checklistInstance) {
    List<ChecklistData> checklistData = checklistDataRepository
        .findByChecklistInstanceAndWorkflowInstanceOrderBySubmissionTimeDesc(
            checklistInstance,
            workflowInstance
        )
        .orElse(null);

    if (!checklistData.isEmpty()) {
      return customChecklistMapper.checklistDataToChecklistDataDto(checklistData.get(0));
    } else {
      return new ChecklistDataDto();
    }

  }
}
