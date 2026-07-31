package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.deal.MainTermDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.custom.UserNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.Deal.IDealDetailsService;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderFacadeService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.CollectionUtils;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealDetailsServiceImpl implements IDealDetailsService {

  public static final int YEAR_ADJUSTMENT = 1900;
  private final CompanyRepository companyRepository;
  private final DealRepository dealRepository;
  private final AIUserRepository userRepository;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final DealLifeCycleRepository dealLifeCycleRepository;
  private final SPVRepository spvRepository;
  private final IDealLifeCycleMailSenderFacadeService iMailSender;
  private final FundRepository fundRepository;
  private final ParameterMapper parameterMapper;
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  private final IWorkflowService workflowService;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final IcApprovalRepository icApprovalRepository;
  private final ICompanyUpdateService companyUpdateService;
  private final ICApprovalMapper icApprovalMapper;
  private final MainTermsRepository mainTermsRepository;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final ISubmittedFormService submittedFormService;
  private final CompanyMapper companyMapper;
  private final InvestmentEntityMapper investmentEntityMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DealMapper dealMapper;
  private final DealSourceMapper dealSourceMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DocumentMapper documentMapper;
  private final IDealService dealService;

  @Override
  @Transactional
  public DealDetailsDto saveDealDetails(DealDetailsDto dto) {
    Deal dealDom = dealMapper.dealDetailsDtoToDeal(dto);

    if (dto.getId() != null) {
      Deal originalDeal = dealRepository.findById(dto.getId()).orElse(null);

      if (originalDeal != null) {
        dealDom.setCompany(originalDeal.getCompany());

        dealDom.setProcess(originalDeal.getProcess());
        dealDom.setDynamicLifeCycle(originalDeal.getDynamicLifeCycle());
        if (dto.getFirstInvestmentEntity() != null) {
          InvestmentEntity firstInvestment = saveFirstInvestmentEntity(dto, originalDeal);
          dealDom.setFirstInvestment(firstInvestment);

        }
        // save second investment entity
        if (originalDeal.getCoInvestments() != null) {
          dealDom.setCoInvestments(updateCoInvestments(dto, originalDeal));
        }
        // save DynamicDealTeam
        dealDom.setDynamicDealTeam(originalDeal.getDynamicDealTeam());
        dealDom.setTeam(originalDeal.getTeam());
        dealDom.setCreationDate(originalDeal.getCreationDate());
        dealDom.setConfidential(originalDeal.getConfidential());
        if (dto.getDealSources() != null && !dto.getDealSources().isEmpty()) {
          dealDom.setDealSources(dealSourceMapper.dealSourceDtosToDealSources(dto.getDealSources()));
        }
      }

      // save follow on investments if exists
      FollowOnDeal foDeal = null;
      if (dealDom.getCurrentFollowOnDeal() != null) {
        saveFollowOnDeal(dealDom, originalDeal);
      }

    }

    dealDom.setAllctCrit(dto.getAllocationCriteria());
    if (dto.getInvestmentRange() != null) {
      dealDom.setInvestmentRange(parameterMapper.parameterDtoToParameter(dto.getInvestmentRange()));
    }
    dealDom.setSingleCountryInvest(dto.getSingleCountryInvest());
    dealDom.setTicketSizeLCY(dto.getFirstInvestmentEntity().getInvestmentSizeLcy());

    saveCustomFields(dto, dealDom);
    // TODO throw deal deal not found exception
    Deal savedDeal = dealRepository.save(dealDom);
    savedDeal.getDocuments().clear();
    if (savedDeal.getDocuments() != null) {
      saveDocuments(dto, savedDeal);

    }
    if (dto.getSellers() != null && !dto.getSellers().isEmpty()) {
      savedDeal.setSellers(
          dto.getSellers().stream()
              .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
              .collect(Collectors.toSet()));
    }

    savedDeal.getIcApprovals().clear();
    List<IcApproval> icApprovals = new ArrayList<>();
    if (savedDeal.getIcApprovals() != null) {
      for (IcApprovalDto icApproval : dto.getIcApprovals()) {
        IcApproval icApproval1 = icApprovalMapper.icApprovalDtoToIcApproval(icApproval);
        icApproval1.setDeal(savedDeal);
        icApprovals.add(icApproval1);
      }
      savedDeal.getIcApprovals()
          .addAll((List<IcApproval>) icApprovalRepository.saveAll(icApprovals));
    }

    if (dto.getOverviewMainTerms() != null && dto.getOverviewMainTerms().getMainTerms() != null
        && dto.getOverviewMainTerms().getMainTerms().size() > 0) {
      saveMainTerms(dto, savedDeal);

    }
    savedDeal = dealRepository.save(savedDeal);
    if (dto.getSpv() != null) {
      SPV spv = spvRepository.findById(dto.getSpv().getId()).orElse(null);
      if (spv != null) {
        spv.getDeals().add(savedDeal);
      }
    }
    updateDealCompany(dto, savedDeal);
    return dealOverviewMapper.dealToDealDetailsDto(savedDeal);

  }

  public void saveMainTerms(DealDetailsDto dto, Deal savedDeal) {
    List<MainTerm> mainTerms = new ArrayList<>();
    for (MainTermDto mainTerm1 : dto.getOverviewMainTerms().getMainTerms()) {
      MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
      mainTerm.setDeal(savedDeal);
      mainTerms.add(mainTerm);
    }
    savedDeal.getMainTerms().clear();
    savedDeal.getMainTerms()
        .addAll(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));
  }

  public void saveDocuments(DealDetailsDto dto, Deal savedDeal) {
    List<Document> documents = new ArrayList<>();
    Document document;
    for (DocumentDto documentDto : dto.getDocuments()) {
      document = documentMapper.documentDtoToDocument(documentDto);
      documents.add(document);
    }
    savedDeal.getDocuments().addAll(documents);
  }

  public void saveCustomFields(DealDetailsDto dto, Deal dealDom) {
    if (dto.getCustomKeyFigures() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dto.getCustomKeyFigures());
      dealDom.setCustomKeyFigures(submittedForm);
    }
    if (dto.getCustomValuationAtEntry() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dto.getCustomValuationAtEntry());
      dealDom.setCustomValuationAtEntry(submittedForm);
    }
    if (dto.getCustomDealInfo() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dto.getCustomDealInfo());
      dealDom.setCustomDealInfo(submittedForm);
    }
    if (dto.getCustomDealOverview() != null) {
      SubmittedForm submittedForm = submittedFormService
          .saveSubmittedFormWithoutConversion(dto.getCustomDealOverview());
      dealDom.setSubmittedForm(submittedForm);
    }
  }

  public void updateDealCompany(DealDetailsDto dto, Deal savedDeal) {
    Company company = companyRepository.findById(savedDeal.getCompany().getId()).get();
    if (dto.getAsOfDate() != null) {
      company.setAsOfYear(Math.toIntExact(new Date(dto.getAsOfDate()).getYear() + YEAR_ADJUSTMENT));
    }
    if (dto.getTurnover() != null) {
      company.setTurnover(dto.getTurnover());
    }
    if (dto.getEbitda() != null) {
      company.setEbitda(dto.getEbitda());
    }
    if (dto.getNetIncome() != null) {
      company.setNetIncome(dto.getNetIncome());
    }
    if (dto.getTotalAssets() != null) {
      company.setTotalAssets(dto.getTotalAssets());
    }
    if (dto.getOverviewMainTerms() != null
        && dto.getOverviewMainTerms().getShareholdingText() != null) {
      company.setShareholdingText(dto.getOverviewMainTerms().getShareholdingText());
    }
    if (dto.getNetDebt() != null) {
      company.setNetDebt(dto.getNetDebt());
    }
    if (dto.getNetEquity() != null) {
      company.setNetEquity(dto.getNetDebt());
    }
    if (dto.getCountriesOfOperations() != null && !dto.getCountriesOfOperations().isEmpty()) {
      companyUpdateService.updateCompanyCountriesParticipation(company,
          dto.getCountriesOfOperations());
    }
    companyRepository.save(company);
  }

  public void saveFollowOnDeal(Deal dealDom, Deal originalDeal) {
    FollowOnDeal foDeal;
    if (dealDom.getCurrentFollowOnDeal().getId() == null) {
      foDeal = dealDom.getCurrentFollowOnDeal();
      foDeal.setInvestmentTypeParameter(
          investmentTypeParameterRepository.findInvestmentTypeParameterByInvestmentType(
              DealTypeEnum.FOLLOWONINV));
      foDeal.setTeam(dealDom.getTeam());
      foDeal.setCompany(dealDom.getCompany());
      foDeal.setParentDeal(originalDeal);
      foDeal = dealRepository.save(foDeal);
      DealLifeCycle process = new DealLifeCycle();
      process.setDeal(foDeal);
      process.setDefaultStaus();
      dealLifeCycleRepository.save(process);
    } else {
      FollowOnDeal originalFollowOn = originalDeal.getCurrentFollowOnDeal();
      foDeal = dealDom.getCurrentFollowOnDeal();
      foDeal.setInvestmentTypeParameter(
          investmentTypeParameterRepository.findInvestmentTypeParameterByInvestmentType(
              DealTypeEnum.FOLLOWONINV));
      foDeal.setTeam(originalFollowOn.getTeam());
      foDeal.setCompany(originalFollowOn.getCompany());
      foDeal.setParentDeal(originalDeal);
      foDeal = dealRepository.save(foDeal);

    }
  }

  public InvestmentEntity saveFirstInvestmentEntity(DealDetailsDto dto, Deal originalDeal) {
    InvestmentEntity firstInvestment = investmentEntityMapper.investmentEntityDtoToInvestmentEntity(
        dto.getFirstInvestmentEntity());
    firstInvestment = investmentEntityRepository.save(firstInvestment);
    if (dto.getFirstInvestmentEntity().getInvestmentEntity() != null
        && !Objects.equals(
        dto.getFirstInvestmentEntity().getInvestmentEntity().getId(), originalDeal
            .getFirstInvestment().getInvestmentEntity().getId())) {
      Fund fund = fundRepository.findById(
              firstInvestment.getInvestmentEntity().getId())
          .orElse(null);
      List<String> emails = new ArrayList<>();
      if (fund.getTeam() != null) {
        emails.add(fund.getTeam().getEmail());

        iMailSender.sendEmailCreationDeal(
            companyMapper.companyToCompanyDto(originalDeal.getCompany()),
            fund.getShortName(), emails);
      }
      investmentEntityRepository.deleteById(
          originalDeal.getFirstInvestment().getId());
    }
    return firstInvestment;
  }

  public List<InvestmentEntity> updateCoInvestments(DealDetailsDto dealDetails, Deal deal) {
    if (!dealDetails.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)) {
      return deal.getCoInvestments();
    }
    deal.getCoInvestments().forEach(coInvestment -> {
      InvestmentEntityDto investmentEntitydto = dealDetails.getCoInvestmentEntities().stream()
          .filter(investmentEntityDto -> investmentEntityDto.getId().equals(coInvestment.getId())).findFirst().orElse(null);

      if (investmentEntitydto != null) {
        coInvestment.setInvestmentSizeLcy(investmentEntitydto.getInvestmentSizeLcy());
        coInvestment.setInvestmentSize(investmentEntitydto.getInvestmentSize());
        coInvestment.setInitialTicket(investmentEntitydto.getInitialTicket());
        coInvestment.setInitialTicketLcy(investmentEntitydto.getInitialTicketLcy());
        coInvestment.setPotentialFollowOnInvestment(investmentEntitydto.getPotentialFollowOnInvestment());
      }
    });
    return deal.getCoInvestments();
  }

  @SuppressWarnings("Duplicates")
//  @Override
//  @Transactional
//  public DealDetailsDto getDealDetails(Long id, Principal principal){
//    Deal deal = dealRepository.findById(id).orElse(null);
//    if (deal == null) {
//      throw new DealNotFoundException("Deal can't be null");
//    }
//
//    if (principal == null) {
//      throw new UserNotFoundException("Principle can't be null");
//    }
//    AIUser user = userRepository.findByLogin(principal.getName());
//    if (user == null) {
//      throw new UserNotFoundException("User can't be null");
//    }
//
//    DealDetailsDto dealDetails = dealOverviewMapper.dealToDealDetailsDto(deal);
//
//    // Set Requested Status
//    Long dealId;
//    if (deal.getCurrentFollowOnDeal() != null) {
//      dealId = deal.getCurrentFollowOnDeal().getId();
//    } else {
//      dealId = deal.getId();
//    }
//
//    DynamicStatusModificationRequest request = dynamicStatusModificationRequestRepository
//        .findFirstByDealIdAndValidatedIsNullOrderByDateDesc(dealId);
//    if (request != null) {
//      dealDetails.setRequestedStatus(
//          workflowDefinitionMapper.statusToStatusDto(request.getRequestedStatus()));
//    }
//
//    List<Status> portfolioStatusList = workflowService.getPortfolioStatusListByWorkflowDefinitionId(
//        deal.getDynamicLifeCycle().getWorkflowDefinition().getId());
//    if (portfolioStatusList.contains(
//        deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())) {
//      dealDetails.setInPortfolio(true);
//    }
//    return dealDetails;
//  }

  @Override
  @Transactional
  public DealDetailsDto getDealDetails(Long id, Principal principal) {
    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException("Deal can't be null");
    }
    if (principal == null) {
      throw new UserNotFoundException("Principle can't be null");
    }
    AIUser user = userRepository.findByLogin(principal.getName());
    if (user == null) {
      throw new UserNotFoundException("User can't be null");
    }
    DealDetailsDto dealDetails = dealOverviewMapper.dealToDealDetailsDto(deal);
    Long dealId;
    if (deal.getCurrentFollowOnDeal() != null) {
      dealId = deal.getCurrentFollowOnDeal().getId();
    } else {
      dealId = deal.getId();
    }
    DynamicStatusModificationRequest request = dynamicStatusModificationRequestRepository
            .findFirstByDealIdAndValidatedIsNullOrderByDateDesc(dealId);
    if (request != null) {
      dealDetails.setRequestedStatus(
              workflowDefinitionMapper.statusToStatusDto(request.getRequestedStatus()));
    }
    List<Status> portfolioStatusList = workflowService
            .getPortfolioStatusListByWorkflowDefinitionId(
                    deal.getDynamicLifeCycle().getWorkflowDefinition().getId());
    if (portfolioStatusList.contains(
            deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus())) {
      dealDetails.setInPortfolio(true);
    }
    return dealDetails;
  }

}
