package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.deal.DealStatus;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.StatusModificationRequest;
import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealLifeCycleRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealStatusRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.CheckListRepository;
import com.africinvest.erp.repository.workflow.StatusModificationRequestRepository;
import com.africinvest.erp.service.Deal.IDealLifeCycleService;
import com.africinvest.erp.service.Deal.IDealProcessStatusService;
import com.africinvest.erp.service.Workflow.IWorkflowValidatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DealProcessStatusServiceImp implements IDealProcessStatusService {

  private final DealRepository dealRepository;

  private final DealLifeCycleRepository dealLifeCycleRepository;

  private final CompanyRepository companyRepository;

  private final AIUserRepository aiuserRepository;

  private final StatusModificationRequestRepository requestRepository;

  private final ValidationRequestRepository validationRequestRepository;

  private final DealStatusRepository dealStatusRepository;

  private final IWorkflowValidatorService workflowValidatorService;

  private final CheckListRepository checkListRepository;

  private final StatusModificationRequestRepository statusModificationRepository;

  private final IDealLifeCycleService dealLifeCycleService;


  @Override
  @Transactional
  public void submitStatusModificationRequest(Long dealId, DealStatusEnum requestedStatus,
                                              String reasonOfRejection,
                                              Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException {

    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (!dealLifeCycleService.isTransitionPermitted(deal, requestedStatus)) {
      throw new StatusNotPermittedException();
    }
    if (deal != null) {
      StatusModificationRequest request = new StatusModificationRequest();
      if (principal == null) {
        throw new UserNotFoundException();
      }
      AIUser user = aiuserRepository.findByLogin(principal.getName());
      if (user == null) {
        throw new UserNotFoundException();
      }
      // save status modification request
      request.setApplicant(user);
      request.setDate(new Date());
      request.setRequestedStatus(requestedStatus);
      request.setDeal(deal);
      request = requestRepository.save(request);

      // set ReasonOf Rejection
      if (reasonOfRejection != null) {
        deal.setReasonOfRejection(reasonOfRejection);
        dealRepository.save(deal);
      }

      // save validation request
      List<AIUser> validators = workflowValidatorService.getValidatorsByDealAndRequestedStatus(deal,
          requestedStatus);

      // notify validators
      if (!validators.isEmpty()) {
        List<ValidationRequest> validationRequests = new ArrayList<>();
        for (AIUser validator : validators) {
          ValidationRequest validation = new ValidationRequest();
          validation.setValidator(validator);
          validation.setDate(new Date());
          validation.setRequestedStatus(requestedStatus);
          validation.setApplicant(user);
          validation.setProcess(deal.getProcess());
          validation.setStatusModificationRequest(request);
          validationRequests.add(validation);
        }
        validationRequestRepository.saveAll(validationRequests);

      } else {
        DealLifeCycle process = deal.getProcess();
        DealStatus dealStatus = process.getCurrentStatus();
        if (requestedStatus.equals(DealStatusEnum.DEAD)) {
          dealStatus.setDead(true);
        } else {
          dealStatus.setName(requestedStatus);
          process.getHistory().put(requestedStatus, new Date());
        }
        dealStatusRepository.save(dealStatus);
        dealLifeCycleRepository.save(process);
        request.setValidated(true);
        request = requestRepository.save(request);

        // Company Status Management
        Company dealCompany = process.getDeal().getCompany();
        CompanyStatusEnum companyStauts = getCompanyStaus(dealCompany.getId());
        dealCompany.setCompanyStatus(companyStauts);
        companyRepository.save(dealCompany);
      }

    } else {
      throw new DealNotFoundException();
    }

  }

  @Override
  @Transactional
  public void goToAndBackFromOnHoldStatus(Long id, boolean action, String reasonOfRejection,
                                          List<OtherTeamDto> teams)
      throws DealNotFoundException, OperationNotPermittedException {

    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    DealStatus dealStatus = deal.getProcess().getCurrentStatus();
    if (dealStatus.getName().ordinal() >= DealStatusEnum.IN_PORTFOLIO.ordinal()) {
      throw new OperationNotPermittedException();
    }
    dealStatus.setOnHold(action);
    dealStatusRepository.save(dealStatus);

    if (reasonOfRejection != null) {
      deal.setReasonOfRejection(reasonOfRejection);
      dealRepository.save(deal);
    }

    if (teams != null && !teams.isEmpty()) {
      /**
       * send email of rejection reason
       **/
      for (OtherTeamDto team : teams) {
        // iMailSender.sendEmailRejectionReason(id,DealStatusEnum.ON_HOLD,reasonOfRejection,team);
      }

    }

  }

  @Override
  public CompanyStatusEnum getCompanyStaus(Long id) {
    List<Object> dealStatusList = dealRepository.findAllCompanyDealStatus(id);
    List<DealStatusEnum> dealStatusValues = new ArrayList<>();
    for (Object status : dealStatusList) {
      DealStatusEnum value = (DealStatusEnum) status;
      dealStatusValues.add(value);
    }
    if (dealStatusValues.contains(DealStatusEnum.IN_PORTFOLIO)) {
      return CompanyStatusEnum.IN_PORTFOLIO;
    } else if (dealStatusValues.size() == 1 && dealStatusValues.get(0).equals(DealStatusEnum.DEAD)) {
      return CompanyStatusEnum.DEAD;

    } else if (dealStatusValues.size() == 1 && dealStatusValues.get(0)
        .equals(DealStatusEnum.EXITED)) {
      return CompanyStatusEnum.EXITED;

    } else {
      return CompanyStatusEnum.PIPELINE;
    }
  }

  @Override
  public void goToAndBackFromDeadStatus(Long dealId, boolean action, String reasonOfRejection,
                                        List<OtherTeamDto> teams) throws DealNotFoundException, OperationNotPermittedException {

    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    DealStatus dealStatus = deal.getProcess().getCurrentStatus();
    if (dealStatus.getName().ordinal() >= DealStatusEnum.IN_PORTFOLIO.ordinal()) {
      throw new OperationNotPermittedException();
    }
    dealStatus.setDead(action);
    if (reasonOfRejection != null) {
      deal.setReasonOfRejection(reasonOfRejection);
    }
    dealStatusRepository.save(dealStatus);

  }

  @Override
  @Transactional
  public void exitDeadStatus(Long dealId)
      throws DealNotFoundException, OperationNotPermittedException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    DealLifeCycle process = deal.getProcess();
    dealLifeCycleRepository.deleteHistoryExceptFirstStatus(process.getId());
    checkListRepository.deleteByDeal(deal);
    validationRequestRepository.deleteByProcess(process.getId());
    statusModificationRepository.deleteByDeal(deal);
    DealStatus dealStatus = process.getCurrentStatus();
    dealStatus.setDead(false);
    dealStatus.setName(DealStatusEnum.IDENTIFIED);
    dealStatusRepository.save(dealStatus);

  }

}
