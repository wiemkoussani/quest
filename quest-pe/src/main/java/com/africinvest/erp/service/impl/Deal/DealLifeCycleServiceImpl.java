package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.CheckListMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.checklist.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.CheckListTypeEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.task.MoreInformationRequestRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealLifeCycleService;
import com.africinvest.erp.service.Workflow.IWorkflowValidatorService;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealLifeCycleServiceImpl implements IDealLifeCycleService {

  private final DealRepository dealRepository;

  private final IDealLifeCycleMailSenderFacadeService iMailSender;

  private final CompanyRepository companyRepository;

  private final AIUserRepository aiuserRepository;

  private final StatusModificationRequestRepository requestRepository;

  private final ValidationRequestRepository validationRequestRepository;

  private final ComplianceCheckListRepository complianceCheckListRepository;

  private final SigingCheckListRepository sigingCheckListRepository;

  private final DisbursementCheckListRepository disbursementCheckListRepository;

  private final ExitCheckListRepository exitCheckListRepository;

  private final MoreInformationRequestRepository moreInformationRequestRepository;

  private final IWorkflowValidatorService workflowValidatorService;

  private final CheckListMapper checkListMapper;

  private final DocumentMapper documentMapper;

  private final GICSMapper gICSMapper;

  private final LocationMapper locationMapper;

  @Override
  public boolean isTransitionPermitted(Deal deal, DealStatusEnum status) {

    DealLifeCycle process = deal.getProcess();
    if (status.ordinal() == process.getCurrentStatus().getName().ordinal()) {
      return false;
    }
    if (deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.FOLLOWONINV)) {
      if (status.equals(DealStatusEnum.IN_PORTFOLIO)) {
        return true;
      } else {
        return false;
      }
    } else {
      if (process.getCurrentStatus().getName().ordinal() < DealStatusEnum.IN_PORTFOLIO.ordinal()
          && status.equals(DealStatusEnum.DEAD)) {
        return true;
      } else if (status.ordinal() == process.getCurrentStatus().getName().ordinal() + 1) {
        return true;
      } else {
        return false;
      }
    }

  }


  @Override
  @Transactional
  public void submitComplianceCheckList(Long dealId, DealStatusEnum requestedStatus,
      ComplianceCheckListDto complianceCheckList, Principal principal) throws DealNotFoundException,
      UserNotFoundException, StatusNotPermittedException, DealTeamNotDefinedException {

    Deal deal = null;
    if (dealId > 0) {
      deal = dealRepository.findById(dealId).orElse(null);
    } else if (dealId < 0 && complianceCheckList.getId() != null) {
      ComplianceCheckList checklist = complianceCheckListRepository.findById(
          complianceCheckList.getId()).orElse(null);
      deal = dealRepository.findById(checklist.getDeal().getId()).orElse(null);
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
      // save check list
      ComplianceCheckList tosaveChecklist =
          checkListMapper.complianceCheckListDtoToComplianceCheckList(complianceCheckList);
      tosaveChecklist.setType(CheckListTypeEnum.COMPLIANCECHECKLIST);
      tosaveChecklist.setDeal(deal);

      tosaveChecklist.getDocuments().clear();
      if (complianceCheckList.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : complianceCheckList.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        tosaveChecklist.getDocuments().addAll(documents);

      }
      ComplianceCheckList result = complianceCheckListRepository.save(tosaveChecklist);

      // save status modification request
      if (complianceCheckList.getId() == null) {
        if (!isTransitionPermitted(deal, requestedStatus)) {
          throw new StatusNotPermittedException();
        }
        request.setApplicant(user);
        request.setDate(new Date());
        request.setRequestedStatus(requestedStatus);
        request.setCheckList(result);
        request.setDeal(deal);
        request = requestRepository.save(request);
        // save validation request
        List<AIUser> validators = workflowValidatorService.getValidatorsByDealAndRequestedStatus(
            deal,
            requestedStatus);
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

      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public void submitSigingCheckList(Long dealId, DealStatusEnum requestedStatus,
      SigingCheckListDto sigingCheckList,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException {
    Deal deal = null;
    if (dealId > 0) {
      deal = dealRepository.findById(dealId).orElse(null);
    } else if (dealId < 0 && sigingCheckList.getId() != null) {
      SigingCheckList checklist = sigingCheckListRepository.findById(sigingCheckList.getId())
          .orElse(null);
      deal = dealRepository.findById(checklist.getDeal().getId()).orElse(null);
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
      SigingCheckList tosaveChecklist = checkListMapper.sigingCheckListDtoToSigingCheckList(
          sigingCheckList);
      tosaveChecklist.setType(CheckListTypeEnum.SIGINGCHECKLIST);
      tosaveChecklist.setDeal(deal);

      tosaveChecklist.getDocuments().clear();
      if (sigingCheckList.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : sigingCheckList.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        tosaveChecklist.getDocuments().addAll(documents);

      }
      SigingCheckList result = sigingCheckListRepository.save(tosaveChecklist);

      if (sigingCheckList.getId() == null) {
        if (!isTransitionPermitted(deal, requestedStatus)) {
          throw new StatusNotPermittedException();
        }
        request.setApplicant(user);
        request.setDate(new Date());
        request.setRequestedStatus(requestedStatus);
        request.setCheckList(result);
        request.setDeal(deal);
        requestRepository.save(request);
        // save validation request
        List<AIUser> validators = workflowValidatorService.getValidatorsByDealAndRequestedStatus(
            deal,
            requestedStatus);
        List<ValidationRequest> validationRequests = new ArrayList<ValidationRequest>();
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

      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public void submitDisbursementCheckList(Long dealId, DealStatusEnum requestedStatus,
      DisbursementCheckListDto disbursementCheckList, Principal principal)
      throws DealNotFoundException,
      UserNotFoundException, StatusNotPermittedException, DealTeamNotDefinedException {
    Deal deal = null;
    if (dealId > 0) {
      deal = dealRepository.findById(dealId).orElse(null);
    } else if (dealId < 0 && disbursementCheckList.getId() != null) {
      DisbursementCheckList checklist = disbursementCheckListRepository.findById(
          disbursementCheckList.getId()).orElse(null);
      deal = dealRepository.findById(checklist.getDeal().getId()).orElse(null);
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
      // save check list*
      DisbursementCheckList tosaveChecklist =
          checkListMapper.disbursementCheckListDtoToDisbursementCheckList(disbursementCheckList);
      tosaveChecklist.setType(CheckListTypeEnum.DISBURSEMENTCHECKLIST);
      tosaveChecklist.setDeal(deal);

      tosaveChecklist.getDocuments().clear();
      if (disbursementCheckList.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : disbursementCheckList.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        tosaveChecklist.getDocuments().addAll(documents);

      }
      DisbursementCheckList result = disbursementCheckListRepository.save(tosaveChecklist);

      // save status modification request
      if (disbursementCheckList.getId() == null) {
        if (!isTransitionPermitted(deal, requestedStatus)) {
          throw new StatusNotPermittedException();
        }
        request.setApplicant(user);
        request.setDate(new Date());
        request.setRequestedStatus(requestedStatus);
        request.setCheckList(result);
        request.setDeal(deal);
        request = requestRepository.save(request);

        // save validation request
        List<AIUser> validators = workflowValidatorService.getValidatorsByDealAndRequestedStatus(
            deal,
            requestedStatus);
        List<ValidationRequest> validationRequests = new ArrayList<>();
        DealLifeCycle process = deal.getProcess();
        for (AIUser validator : validators) {
          ValidationRequest validation = new ValidationRequest();
          validation.setValidator(validator);
          validation.setDate(new Date());
          validation.setRequestedStatus(requestedStatus);
          validation.setApplicant(user);
          validation.setProcess(process);
          validation.setStatusModificationRequest(request);
          validationRequests.add(validation);
        }
        validationRequestRepository.saveAll(validationRequests);

      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public void submitExitCheckList(Long dealId, DealStatusEnum requestedStatus,
      ExitCheckListDto exitCheckList,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException {
    Deal deal = null;
    if (dealId > 0) {
      deal = dealRepository.findById(dealId).orElse(null);
    } else if (dealId < 0 && exitCheckList.getId() != null) {
      ExitCheckList checklist = exitCheckListRepository.findById(exitCheckList.getId())
          .orElse(null);
      deal = dealRepository.findById(checklist.getDeal().getId()).orElse(null);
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
      // save check list
      ExitCheckList tosaveChecklist = checkListMapper.exitCheckListDtoToExitCheckList(
          exitCheckList);
      tosaveChecklist.setType(CheckListTypeEnum.EXITCHECKLIST);
      tosaveChecklist.setDeal(deal);
      tosaveChecklist.getDocuments().clear();
      if (exitCheckList.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : exitCheckList.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        tosaveChecklist.getDocuments().addAll(documents);

      }

      ExitCheckList result = exitCheckListRepository.save(tosaveChecklist);

      // save status modification request
      if (exitCheckList.getId() == null) {
        if (!isTransitionPermitted(deal, requestedStatus)) {
          throw new StatusNotPermittedException();
        }
        request.setApplicant(user);
        request.setDate(new Date());
        request.setRequestedStatus(requestedStatus);
        request.setCheckList(result);
        request.setDeal(deal);
        request = requestRepository.save(request);
        // save validation request
        List<AIUser> validators = workflowValidatorService.getValidatorsByDealAndRequestedStatus(
            deal,
            requestedStatus);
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

      }
    } else {
      throw new DealNotFoundException();
    }
  }

  /*********************************************************************/
  @Override
  @Transactional
  public ComplianceCheckListDto getComplianceCheckList(Long checkListId)
      throws CheckListNotFoundException {
    ComplianceCheckList foundCheckList = complianceCheckListRepository.findById(checkListId)
        .orElse(null);
    if (foundCheckList == null) {
      throw new CheckListNotFoundException();
    } else {
      return checkListMapper.complianceCheckListToComplianceCheckListDto(foundCheckList);
    }
  }

  @Override
  @Transactional
  public SigingCheckListDto getSigingCheckList(Long checkListId) throws CheckListNotFoundException {
    SigingCheckList foundCheckList = sigingCheckListRepository.findById(checkListId).orElse(null);
    if (foundCheckList == null) {
      throw new CheckListNotFoundException();
    } else {
      return checkListMapper.sigingCheckListToSigingCheckListDto(foundCheckList);
    }
  }

  @Override
  @Transactional
  public DisbursementCheckListDto getDisbursementCheckList(Long checkListId)
      throws CheckListNotFoundException {
    DisbursementCheckList foundCheckList = disbursementCheckListRepository.findById(checkListId)
        .orElse(null);
    if (foundCheckList == null) {
      throw new CheckListNotFoundException();
    } else {
      return checkListMapper.disbursementCheckListToDisbursementCheckListDto(foundCheckList);
    }
  }

  @Override
  @Transactional
  public ExitCheckListDto getExitCheckList(Long checkListId) throws CheckListNotFoundException {
    ExitCheckList foundCheckList = exitCheckListRepository.findById(checkListId).orElse(null);
    if (foundCheckList == null) {
      throw new CheckListNotFoundException();
    } else {

      return checkListMapper.exitCheckListToExitCheckListDto(foundCheckList);
    }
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
  @Transactional
  public CheckListParametersDto getCheckListParametersByRequestId(Long requestId)
      throws ValidationRequestNotFoundException, DealNotFoundException {
    ValidationRequest validationRequest = validationRequestRepository.findById(requestId)
        .orElse(null);
    if (validationRequest != null) {
      if (validationRequest.getStatusModificationRequest().getDeal() != null) {
        return getCheckListParameters(
            validationRequest.getStatusModificationRequest().getDeal().getId());
      } else {
        throw new DealNotFoundException();
      }
    } else {
      throw new ValidationRequestNotFoundException();
    }
  }


}
