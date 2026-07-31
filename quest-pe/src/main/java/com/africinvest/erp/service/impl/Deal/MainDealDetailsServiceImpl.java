package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deal.IMainDealDetailsService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MainDealDetailsServiceImpl implements IMainDealDetailsService {

  private final IDealService dealService;
  private final DealRepository dealRepository;
  private final AIUserRepository userRepository;
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  private final IWorkflowService workflowService;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final DealOverviewMapper dealOverviewMapper;

  @Override
  @Transactional
  public BasicDealDetailsDto getMainDealDetails(Long dealId, Integer revisionId,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (principal == null) {
      throw new UserNotFoundException();
    }
    AIUser user = userRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    BasicDealDetailsDto mainDealDetailsDto = dealOverviewMapper.dealToBasicDealDetailsDto(deal);
    DynamicStatusModificationRequest request = getDynamicStatusModificationRequestFromRepository(
        dealId, revisionId);
    if (request != null) {
      mainDealDetailsDto
          .setRequestedStatus(
              workflowDefinitionMapper.statusToStatusDto(request.getRequestedStatus()));
    }
    List<Status> cashflowStatusList = deal.getDynamicLifeCycle().getWorkflowDefinition()
        .getCashflowStatusList();
    if (cashflowStatusList.contains(
        deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())) {
      mainDealDetailsDto.setInPortfolio(true);
    }
    Status coInvForkStatus = deal.getDynamicLifeCycle().getWorkflowDefinition()
        .getCoInvForkStatus();
    mainDealDetailsDto.setCoInvForkStatus(coInvForkStatus.equals(
        deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus()));
    if (mainDealDetailsDto.getRequestedStatus() == null) {
      List<StatusDto> nextStatusList = workflowService.getNeighborsStatus(
          deal.getDynamicLifeCycle());
      mainDealDetailsDto.addAllNextStatus(nextStatusList);
    }
    return mainDealDetailsDto;
  }

  DynamicStatusModificationRequest getDynamicStatusModificationRequestFromRepository(Long id,
      Integer revisionId) {
    if (revisionId == null) {
      return dynamicStatusModificationRequestRepository
          .findFirstByDealIdAndValidatedIsNullOrderByDateDesc(id);
    } else {
      return dealRepository.findDynamicStatusModificationRequestAtSpecificRevision(id,
          revisionId);
    }
  }

}
