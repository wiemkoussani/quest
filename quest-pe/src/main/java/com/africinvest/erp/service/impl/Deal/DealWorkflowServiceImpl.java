package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.dto.task.ValidationRequestModelDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.deal.DynamicLifeCycleRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.erp.repository.workflow.DynamicValidationRequestRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.Deal.IDealStatusService;
import com.africinvest.erp.service.Deal.IDealWorkflowService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealWorkflowServiceImpl implements IDealWorkflowService {

  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  private final DealRepository dealRepository;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
  private final AIUserMapper aiUserMapper;
  @Lazy
  private final IWorkflowService workflowService;
  private final ITransitionWorkflowService transitionWorkflowService;
  private final IDealStatusService dealStatusService;
  private final WorkflowInstanceRepository workflowInstanceRepository;
  private final DynamicLifeCycleRepository dynamicLifeCycleRepository;
  private final DynamicDealTeamRepository dynamicDealTeamRepository;


  @Override
  @Transactional
  public List<DealWorkfowDetailsDto> getDealWorkflowDetails(Long dealId, boolean validated)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    List<DealWorkfowDetailsDto> workflowDetails = new ArrayList<>();
    if (deal == null) {
      throw new DealNotFoundException();
    }
    DealLifeCycle process = deal.getProcess();
    List<DynamicStatusModificationRequest> allCurrentSMR;
    if (validated) {
      allCurrentSMR = dynamicStatusModificationRequestRepository
          .findAllByDealIdAndValidatedIsTrue(deal.getId());
    } else {
      allCurrentSMR = dynamicStatusModificationRequestRepository
          .findAllByDealIdAndValidatedIsNull(deal.getId());
    }
    if (!allCurrentSMR.isEmpty()) {
      for (DynamicStatusModificationRequest req : allCurrentSMR) {
        DealWorkfowDetailsDto wkDetails = new DealWorkfowDetailsDto();
        wkDetails.setApplicant(aiUserMapper.aiUsertoAIUserDto(req.getApplicant()));
        if (process != null) {
          wkDetails.setCurrentStatus(process.getCurrentStatus().getName());
        }
        wkDetails.setRequestedStatus(req.getRequestedStatus().getLabel());
        wkDetails.setDate(req.getDate());
        wkDetails.setValidationRequest(
            workflowDefinitionMapper.dynamicValidationRequestListToDynamicValidationRequestDtoList(
                dynamicValidationRequestRepository.findByStatusAndDynamicStatusModificationRequestId(
                    TaskStatusEnum.NOT_ANSWERED, req.getId())));
        workflowDetails.add(wkDetails);
      }
    }
    return workflowDetails;
  }


  @Override
  public WorkflowData getWorkflowData(CompanyDealTeamWrapperDto companyAndDeal, DealDto dealDto, Deal deal)
      throws WorkflowDefinitionNotFoundException {
    WorkflowDefinition lastWorkflowDefinition;
    WorkflowDefinitionDto workflowDefinitionDto;

    workflowDefinitionDto = companyAndDeal.getSelectedWorkflow() == null ? transitionWorkflowService.getLastWorkflowDefinition()
        : workflowService.getLastDefinitionByCustomWorkflow(companyAndDeal.getSelectedWorkflow().getId());

    lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(workflowDefinitionDto);
    if (!workflowService.hasCompleteDefinition(lastWorkflowDefinition)) {
      throw new WorkflowDefinitionIsNotComplete();
    }
    Status initStat = dealStatusService.getStatus(dealDto, lastWorkflowDefinition);
    if (lastWorkflowDefinition.getCashflowStatusList().stream().mapToLong(Status::getId).boxed().anyMatch(e -> e.equals(initStat.getId()))
        && dealDto.getInvestments().getFirstInvestment().getInvestmentEntity() == null) {
      throw new FundNotFoundException();
    }
    DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
    WorkflowInstance workflowInstance = new WorkflowInstance();
    DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();

    initWorkflowData(deal, workflowInstance, initStat, dynamicLifeCycle, lastWorkflowDefinition, dynamicDealTeam);
    WorkflowData workflowData = new WorkflowData(lastWorkflowDefinition, dynamicLifeCycle, workflowInstance, dynamicDealTeam);
    return workflowData;
  }

  @Override
  public WorkflowData getWorkflowData(TaskOpportunityDto opportunity, Deal deal)
      throws WorkflowDefinitionNotFoundException {
    DealDetailsDto dealDetailsDto = opportunity.getDealDetails();
    WorkflowDefinition lastWorkflowDefinition;
    WorkflowDefinitionDto workflowDefinitionDto;

    workflowDefinitionDto = opportunity.getSelectedWorkflow() == null ? transitionWorkflowService.getLastWorkflowDefinition()
        : workflowService.getLastDefinitionByCustomWorkflow(opportunity.getSelectedWorkflow().getId());

    lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(workflowDefinitionDto);
    if (!workflowService.hasCompleteDefinition(lastWorkflowDefinition)) {
      throw new WorkflowDefinitionIsNotComplete();
    }
    Status initStat = lastWorkflowDefinition.getStatusGroup().getFirst();
    if (lastWorkflowDefinition.getCashflowStatusList().stream().mapToLong(Status::getId).boxed().anyMatch(e -> e.equals(initStat.getId()))
        && dealDetailsDto.getFirstInvestmentEntity().getInvestmentEntity() == null) {
      throw new FundNotFoundException();
    }
    DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
    WorkflowInstance workflowInstance = new WorkflowInstance();
    DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();
    initWorkflowData(deal, workflowInstance, initStat, dynamicLifeCycle, lastWorkflowDefinition, dynamicDealTeam);
    WorkflowData workflowData = new WorkflowData(lastWorkflowDefinition, dynamicLifeCycle, workflowInstance, dynamicDealTeam);
    return workflowData;
  }

  @Override
  public DealWorkflowDetailsWrapperModelDTO getWorkflowDetails(Long dealId) {
    try {
      List<DynamicStatusModificationRequest> ongoing = dynamicStatusModificationRequestRepository
              .findAllByDealIdAndValidatedIsNull(dealId);
      List<DynamicStatusModificationRequest> validated = dynamicStatusModificationRequestRepository
              .findAllByDealIdAndValidatedIsTrue(dealId);

      List<DealWorkflowDetailsModelDTO> ongoingDtos = ongoing.stream()
              .map(req -> {
                DealWorkflowDetailsModelDTO dto = workflowDefinitionMapper
                        .dynamicStatusModificationRequestToWorkflowDetailsModelDto(req);
                List<ValidationRequestModelDto> validationRequests = workflowDefinitionMapper
                        .dynamicValidationRequestListToValidationRequestModelDtoList(
                                dynamicValidationRequestRepository
                                        .findByStatusAndDynamicStatusModificationRequestId(
                                                TaskStatusEnum.NOT_ANSWERED, req.getId()));
                dto.setValidationRequests(validationRequests);
                return dto;
              })
              .collect(Collectors.toList());

      List<DealWorkflowDetailsModelDTO> validatedDtos = validated.stream()
              .map(req -> {
                DealWorkflowDetailsModelDTO dto = workflowDefinitionMapper
                        .dynamicStatusModificationRequestToWorkflowDetailsModelDto(req);
                List<ValidationRequestModelDto> validationRequests = workflowDefinitionMapper
                        .dynamicValidationRequestListToValidationRequestModelDtoList(
                                dynamicValidationRequestRepository
                                        .findByStatusAndDynamicStatusModificationRequestId(
                                                TaskStatusEnum.NOT_ANSWERED, req.getId()));
                dto.setValidationRequests(validationRequests);
                return dto;
              })
              .collect(Collectors.toList());

      DealWorkflowDetailsWrapperModelDTO wrapper = new DealWorkflowDetailsWrapperModelDTO(ongoingDtos ,validatedDtos );
      wrapper.setOngoing(ongoingDtos);
      wrapper.setValidated(validatedDtos);
      return wrapper;
    } catch (Exception e) {
      return null;
    }}
  public void initWorkflowData(Deal deal, WorkflowInstance workflowInstance, Status initStat, DynamicLifeCycle dynamicLifeCycle,
      WorkflowDefinition lastWorkflowDefinition, DynamicDealTeam dynamicDealTeam) {
    workflowInstance.setCurrentStatus(initStat);
    workflowInstance.addHistory(initStat.getLabel(), new Date());
    workflowInstanceRepository.save(workflowInstance);
    dynamicLifeCycle.setWorkflowInstance(workflowInstance);
    dynamicLifeCycle.setDeal(deal);
    dynamicLifeCycle.setWorkflowDefinition(lastWorkflowDefinition);
    deal.setDynamicLifeCycle(dynamicLifeCycle);
    dynamicLifeCycleRepository.save(dynamicLifeCycle);
    dynamicDealTeam.setDeal(deal);
    dynamicDealTeam.setTeamDefinition(lastWorkflowDefinition.getCustomWorkflow().getTeamDefinition());
    deal.setDynamicDealTeam(dynamicDealTeam);
    dynamicDealTeamRepository.save(dynamicDealTeam);
  }

  public record WorkflowData(WorkflowDefinition lastWorkflowDefinition, DynamicLifeCycle dynamicLifeCycle,
                             WorkflowInstance workflowInstance, DynamicDealTeam dynamicDealTeam) {

  }
}
