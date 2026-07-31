package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.deal.DealStatus;
import com.africinvest.erp.domain.deal.FollowOnDeal;
import com.africinvest.erp.domain.task.MoreInformationRequest;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.domain.workflow.StatusModificationRequest;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.RequestInformationType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealLifeCycleRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealStatusRepository;
import com.africinvest.erp.repository.deal.InvestmentEntityRepository;
import com.africinvest.erp.repository.task.MoreInformationRequestRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.DynamicValidationRequestRepository;
import com.africinvest.erp.repository.workflow.StatusModificationRequestRepository;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealProcessRequestService;
import com.africinvest.erp.service.Deal.IDealProcessStatusService;
import java.security.Principal;
import java.util.Date;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealProcessRequestServiceImpl implements IDealProcessRequestService {

  private final DealRepository dealRepository;

  private final IDealLifeCycleMailSenderFacadeService iMailSender;

  private final InvestmentEntityRepository investmentEntityRepository;

  private final DealLifeCycleRepository dealLifeCycleRepository;

  private final CompanyRepository companyRepository;

  private final AIUserRepository aiuserRepository;

  private final StatusModificationRequestRepository requestRepository;

  private final ValidationRequestRepository validationRequestRepository;

  private final MoreInformationRequestRepository moreInformationRequestRepository;

  private final DealStatusRepository dealStatusRepository;

  private final IDealProcessStatusService dealProcessStatusService;

  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;

  private final DynamicDealLifeCycleServiceImpl dynamicDealLifeCycleService;

  @Override
  @Transactional
  public void validateRequest(Long id, Principal principal)
      throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    ValidationRequest valReq = validationRequestRepository.findById(id).orElse(null);
    if (valReq == null) {
      throw new ValidationRequestNotFoundException();
    }
    if (valReq.getStatusModificationRequest().getValidated() != null) {
      throw new OperationNotPermittedException();
    }
    if (!user.equals(valReq.getValidator())) {
      throw new OperationNotAuthorizedException();
    }
    if (valReq.getValidated() != null) {
      throw new OperationNotPermittedException();
    }
    valReq.setValidated(true);
    valReq = validationRequestRepository.save(valReq);
    boolean dontCalculateCompanyStatus = false;
    StatusModificationRequest statusModifRequest = valReq.getStatusModificationRequest();
    Deal deal = statusModifRequest.getDeal();
    if (validationRequestRepository.countByStatusModificationRequestIdAndValidatedIsNull(
        valReq.getStatusModificationRequest().getId()) == 0) {
      DealStatus dealStatus = valReq.getProcess().getCurrentStatus();
      if (valReq.getRequestedStatus().equals(DealStatusEnum.DEAD)) {
        dealStatus.setDead(true);
      } else {
        DealStatusEnum targetStatus = valReq.getRequestedStatus();
        dealStatus.setName(targetStatus);
      }
      dealStatusRepository.save(dealStatus);

      statusModifRequest.setValidated(true);
      requestRepository.save(statusModifRequest);
      DealLifeCycle process = deal.getProcess();
      process.getHistory().put(valReq.getRequestedStatus(), new Date());
      dealLifeCycleRepository.save(process);
      dynamicDealLifeCycleService.manageCoinvDeal(deal, deal.getDynamicLifeCycle().getWorkflowInstance());
      if (deal.getInvestmentTypeParameter().getInvestmentType()
          .equals(DealTypeEnum.FOLLOWONINV)) {
        dontCalculateCompanyStatus = true;
        FollowOnDeal followOn = (FollowOnDeal) deal;
        if (followOn != null
            && followOn.getProcess().getCurrentStatus().getName()
            .equals(DealStatusEnum.IN_PORTFOLIO)) {
          updateParentDeal(followOn);
        }
      }
      // recalculate Company Status
      if (!dontCalculateCompanyStatus) {
        Company dealCompany = deal.getCompany();
        CompanyStatusEnum companyStauts = dealProcessStatusService.getCompanyStaus(dealCompany.getId());
        dealCompany.setCompanyStatus(companyStauts);
        companyRepository.save(dealCompany);
      }
    }
    /** send email **/
    iMailSender.sendEmailValidateRequest(valReq.getId());
  }

  public void updateParentDeal(FollowOnDeal followOn) {
    Deal parentDeal = followOn.getParentDeal();
    if (followOn.getEqLcy() != null) {
      double parentDealEqLcy = parentDeal.getEqLcy();
      parentDeal.setEqLcy(parentDealEqLcy + followOn.getEqLcy());
    }
    if (followOn.getEqFcy() != null) {
      double parentDealEqFcy = parentDeal.getEqFcy();
      parentDeal.setEqFcy(parentDealEqFcy + followOn.getEqFcy());
    }
    if (followOn.getQuasiEqLcy() != null) {
      double parentDealQuasiEqLcy = parentDeal.getQuasiEqLcy();
      parentDeal.setQuasiEqLcy(parentDealQuasiEqLcy + followOn.getQuasiEqLcy());
    }
    if (followOn.getQuasiEqFcy() != null) {
      double parentDealQuasiEqFcy = parentDeal.getQuasiEqFcy();
      parentDeal.setQuasiEqFcy(parentDealQuasiEqFcy + followOn.getQuasiEqFcy());
    }
    parentDeal.setCurrentFollowOnDeal(null);
    dealRepository.save(parentDeal);
  }

  @Override
  @Transactional
  public void rejectRequest(Long id, String message, Principal principal)
      throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    ValidationRequest valReq = validationRequestRepository.findById(id).orElse(null);
    if (valReq == null) {
      throw new ValidationRequestNotFoundException();
    }
    if (!user.equals(valReq.getValidator())) {
      throw new OperationNotAuthorizedException();
    }
    if (valReq.getValidated() != null) {
      throw new OperationNotPermittedException();
    }
    valReq.setValidated(false);
    valReq.setRejectionMessage(message);
    valReq = validationRequestRepository.save(valReq);

    // delete related validation Request
    StatusModificationRequest statusModificationRequest = valReq.getStatusModificationRequest();
    moreInformationRequestRepository.deleteByValidationRequestStatusModificationRequest(
        statusModificationRequest);
    validationRequestRepository.deleteByStatusModificationRequest(statusModificationRequest);

    StatusModificationRequest statusModReq = valReq.getStatusModificationRequest();
    statusModReq.setValidated(false);
    requestRepository.save(statusModReq);
    DynamicValidationRequest dynValReq = dynamicValidationRequestRepository.findById(valReq.getId())
        .orElse(null);
    /**  send email **/
    iMailSender.sendEmailRejectRequest(dynValReq);

  }

  @Override
  @Transactional
  public void archiveValidationRequestAndMoreInformationRequest(Long id,
      RequestInformationType requestType,
      Boolean changeToRequestedTasks)
      throws ValidationRequestNotFoundException, MoreInformationRequestNotFoundException {

    if (requestType.equals(RequestInformationType.ANSWERED_INFORMATION_REQUEST)
        || requestType.equals(RequestInformationType.INFORMATION_REQUEST)) {
      MoreInformationRequest mir = moreInformationRequestRepository.findById(id).orElse(null);
      if (mir == null) {
        throw new MoreInformationRequestNotFoundException();
      }
      mir.setArchived(changeToRequestedTasks);
      moreInformationRequestRepository.save(mir);
    }
    if (requestType.equals(RequestInformationType.VALIDATION_REQUEST)) {
      ValidationRequest validationRequest = validationRequestRepository.findById(id).orElse(null);
      if (validationRequest == null) {
        throw new ValidationRequestNotFoundException();
      }
      validationRequest.setArchived(changeToRequestedTasks);
      validationRequestRepository.save(validationRequest);
    }

  }

  @Override
  @Transactional
  public Long getCurrentTasks(Principal principal) throws UserNotFoundException {
    AIUser user = aiuserRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException();
    }
    Long sizeVR = validationRequestRepository
        .countByValidatorAndValidatedIsNullAndHasMoreInformationRequestFalseAndArchivedFalseOrderByDateDesc(
            user);
    Long sizeMIR = moreInformationRequestRepository
        .countByApplicantAndCurrentMoreInformationRequestTrueAndValidationRequestValidatedIsNullAndArchivedFalseOrderByDateDesc(
            user);
    return sizeMIR + sizeVR;

  }
}
