package com.africinvest.erp.service.impl.loan;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.AfricInvestEntityCommonDetailsMapper;
import com.africinvest.erp.converters.mappers.CurrencyMapper;
import com.africinvest.erp.converters.mappers.LoanMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanConfiguration;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.*;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.ReceivableRelatedCashflowException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.loan.LoanConfigurationRepository;
import com.africinvest.erp.repository.loan.LoanPortionRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.specification.LoanSpecification;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import com.africinvest.erp.service.Parameter.IInvestorCashflowTypeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.loan.ILoanService;
import com.africinvest.erp.service.loan.ILoansSimulationService;
import com.africinvest.erp.service.spv.ISPVService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements ILoanService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final LoanUtilsService loanUtilsService;
  private final LoanRepository loanRepository;
  private final LoanMapper loanMapper;
  private final CompanyRepository companyRepository;
  private final LoanPortionRepository loanPortionRepository;
  private final FundRepository fundRepository;
  private final ReceivableRepository receivableRepository;
  private final IParameterService parameterService;
  private final ICashFlowParameterService cashFlowParameterService;
  private final ParameterMapper parameterMapper;
  private final IReceivableService receivableService;
  private final LoanConfigurationRepository loanConfigurationRepository;
  private final ISPVService spvService;
  private final IFundService fundService;
  private final IFundCashflowService fundCashflowService;
  private final DealRepository dealRepository;
  private final CurrencyMapper currencyMapper;
  private final ILoansSimulationService loansSimulationService;
  private final IParameterTypesService parameterTypesService;
  private final InvestorRepository investorRepository;
  private final SubmittedFormMapper submittedFormMapper;
  private final ISubmittedFormService submittedFormService;
  private final IInvestorCashflowTypeService investorCashflowTypeService;
  private final AfricInvestEntityCommonDetailsMapper africInvestEntityCommonDetailsMapper;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private List<String> loanSearchFields = new ArrayList<>(
      Arrays.asList("name", "company.name", "company.shortName", "amount", "duration",
          "ratePercentage", "periodicity"));

  @Override
  @Transactional
  public ResultListWrapper<LoanDto> getLoansPage(LoanFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    List<LoanDto> loanDtos = new ArrayList<>();
    specificationConfig.setSearchFields(loanSearchFields);
    Specification<Loan> specification = Specification.where(
            new EntitySpecification<>(getLoanSpecification(filter), specificationConfig))
        .and(accessRightsSpecificationService.getLoanSpecifications());
    List<Loan> loans = loanRepository.findAll(specification, pageRequest).getContent();
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMapLoan(loans,
        AccessRightsStaticSectionEnum.PIPELINE_LOANS, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
    for (Loan loan : loans) {
      LoanDto loanDto = loanMapper.loanToLoanDto(loan);
      loanDto.setPermissionLevel(privilegeMap.getOrDefault(loan.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      loanDtos.add(loanDto);
    }
    Long count = loanRepository.count(specification);
    return new ResultListWrapper<>(count, loanDtos);
  }

  private LoanSpecification getLoanSpecification(LoanFilterDto filter) {
    List<Long> beneficiaries = new ArrayList<>();
    List<Long> lenders = new ArrayList<>();
    LoanCategoryEnum loanCategory = filter.getLoanCategory();
    filter.getBeneficiaries().forEach(beneficiary -> beneficiaries.add(beneficiary.getId()));
    filter.getLenders().forEach(lender -> lenders.add(lender.getId()));

    return new LoanSpecification(beneficiaries, lenders, loanCategory);
  }

  @Override
  @Transactional
  public LoanDto saveLoan(LoanSimulationVariationDto simulationDto) {
    Loan loan;

    if (!simulationDto.getDeletedPortions().isEmpty()) {
      this.manageDeletedPortions(simulationDto.getDeletedPortions());
    }

    if (simulationDto.getLoan().getId() != null) {
      loan = this.updateLoan(simulationDto);
    } else {
      loan = this.saveNewLoan(simulationDto);
    }

    this.saveLoanSubmittedForm(simulationDto, loan);
    this.saveLoanPortions(simulationDto, loan);
    return loanMapper.loanToLoanDto(loanRepository.save(loan));
  }

  @Override
  @Transactional
  public Boolean checkLoanPortionsChanges(LoanSimulationVariationDto simulationDto) {
    if (simulationDto.getLoan() == null || simulationDto.getLoan().getId() == null) {
      return false;
    }
    List<LoanPortion> loanPortionToCheckList = loanMapper.loanPortionDtoListToLoanPortionList(simulationDto.getPortions());
    List<LoanPortion> existingPortions = loanPortionRepository.findByLoan_Id(simulationDto.getLoan().getId());
    return this.hasLoanPortionsChanged(existingPortions, loanPortionToCheckList);
  }

  public boolean hasLoanPortionsChanged(List<LoanPortion> existingPortions, List<LoanPortion> newPortions) {
    if (newPortions == null || existingPortions == null) {
      return newPortions != existingPortions;
    }
    if (newPortions.size() != existingPortions.size()) {
      return true;
    }

    for (int i = 0; i < newPortions.size(); i++) {
      LoanPortion newPortion = newPortions.get(i);
      LoanPortion existingPortion = existingPortions.get(i);

      if (hasLoanPortionChanged(newPortion, existingPortion)) {
        return true;
      }
    }

    return false;
  }

  public boolean hasLoanPortionChanged(LoanPortion newPortion, LoanPortion existingPortion) {
    if (newPortion == null || existingPortion == null) {
      return newPortion != existingPortion;
    }
    return !Objects.equals(newPortion.getRepaymentDate(), existingPortion.getRepaymentDate()) ||
        !Objects.equals(newPortion.getPrincipal(), existingPortion.getPrincipal()) ||
        !Objects.equals(newPortion.getInterestRate(), existingPortion.getInterestRate()) ||
        !Objects.equals(newPortion.getInterests(), existingPortion.getInterests()) ||
        !Objects.equals(newPortion.getInterestsCapitalization(), existingPortion.getInterestsCapitalization());
  }

  private void saveLoanSubmittedForm(LoanSimulationVariationDto simulationDto, Loan loan) {
    if (simulationDto.getLoan().getSubmittedForm() != null) {
      SubmittedFormDto submittedFormDto = submittedFormService.saveSubmittedForm(
          simulationDto.getLoan().getSubmittedForm());
      SubmittedForm submittedForm = submittedFormMapper.submittedFormDtoToSubmittedForm(
          submittedFormDto);
      loan.setSubmittedForm(submittedForm);
    }
  }

  private void saveLoanPortions(LoanSimulationVariationDto simulationDto, Loan loan) {
    Double totalInterests = 0.0;
    boolean hasLoanChanged = loanUtilsService.loanHasChanged(loan, simulationDto.getLoan());
    List<LoanPortionDto> portions =
        (simulationDto.getPortions().isEmpty() || hasLoanChanged) ? loansSimulationService.getLoanSimulation(
            simulationDto.getLoan()) : simulationDto.getPortions();
    if ("fcy".equals(simulationDto.getSelectedCurrency())) {
      loansSimulationService.convertLoanPortionsValues(portions, loan.getCurrency().getId(), getLoanRelatedFundId(loan), "lcy");
    }
    if (!portions.isEmpty()) {
      loan.setMaturityDate(portions.get(portions.size() - 1).getRepaymentDate());
    }
    for (LoanPortionDto portionDto : portions) {
      LoanPortion portion = loanMapper.loanPortionDtoToLoanPortion(portionDto);
      if (portionDto.getReceivableDto() != null) {
        ReceivableDto linkedReceivable = generateLinkedReceivable(portionDto, simulationDto);
        linkedReceivable.setType(this.getReceivableDefaultTypeByLoanCategory(loan.getCategory()));
        try {
          Long savedReceivableId;
          savedReceivableId = receivableService.savePortfolioReceivableAndNotifyDealTeam(
              linkedReceivable).getId();
          portion.setReceivable(
              receivableRepository.findById(savedReceivableId).orElse(null));
        } catch (DealNotFoundException e) {
          logger.error("An error occurred", e);
        }
      }
      portion.setLoan(loan);
      loan.getPortions().add(loanPortionRepository.save(portion));
      totalInterests += portionDto.getInterests() != null ? portionDto.getInterests() : 0.0;
    }
    loan.setTotalInterests(totalInterests);
  }

  private Long getLoanRelatedFundId(Loan loan) {
    if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
      return loan.getLender().getId();
    } else {
      return loan.getBeneficiary().getId();
    }
  }

  private ParameterDto getReceivableDefaultTypeByLoanCategory(LoanCategoryEnum category) {
    LoanConfiguration config = loanConfigurationRepository.findTopByLoanCategoryOrderByIdDesc(category);

    if (config != null) {
      if (category.equals(LoanCategoryEnum.PORTFOLIO)) {
        return parameterMapper.parameterToParameterDto(config.getReceivableDefaultType());
      } else if (category.equals(LoanCategoryEnum.INVESTORS)) {
        return parameterMapper.parameterToParameterDto(config.getPayableDefaultType());
      }
    }

    return null;
  }

  private Loan saveNewLoan(LoanSimulationVariationDto simulationDto) {
    Loan loan = loanMapper.loanDtoToLoan(simulationDto.getLoan());
    if (loan.getCategory() != null) {
      if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        this.setBeneficiaryAndLenderAndDealForPortfolioLoans(simulationDto, loan);
      } else {
        this.setBeneficiaryAndLenderForInvestorsLoans(simulationDto, loan);
      }
      this.setFundForLoans(simulationDto, loan);
    }
    return loanRepository.save(loan);
  }

  private void setFundForLoans(LoanSimulationVariationDto simulationDto, Loan loanToSave) {
    if (simulationDto.getLoan().getBeneficiary() != null) {
      Fund fund = fundRepository.findById(simulationDto.getLoan().getBeneficiary().getId()).orElse(null);
      if (fund != null) {
        loanToSave.setBeneficiary(fund);
      }
    }
  }

  private Loan updateLoan(LoanSimulationVariationDto simulationDto) {
    Loan loanToSave;
    Loan loan = loanRepository.findById(simulationDto.getLoan().getId()).orElseThrow();
    this.deleteRelatedReceivables(loan);
    this.deletePortionsByLoan(loan);
    loanToSave = loanUtilsService.loanHasChanged(loan, simulationDto.getLoan())
        ? updateChangedLoan(simulationDto)
        : updateUnchangedLoan(simulationDto, loan);

    return loanRepository.save(loanToSave);
  }


  private Loan updateUnchangedLoan(LoanSimulationVariationDto simulationDto, Loan loan) {
    if (simulationDto.getLoan().getName() != null) {
      loan.setName(simulationDto.getLoan().getName());
    }
    if (simulationDto.getLoan().getComment() != null) {
      loan.setComment(simulationDto.getLoan().getComment());
    }
    if (loan.getCategory() != null) {
      if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        this.setBeneficiaryAndLenderAndDealForPortfolioLoans(simulationDto, loan);
      } else {
        this.setBeneficiaryAndLenderForInvestorsLoans(simulationDto, loan);
      }
    }
    loan.setConvertible(simulationDto.getLoan().isConvertible());
    return loan;
  }

  private Loan updateChangedLoan(LoanSimulationVariationDto simulationDto) {
    Loan loanToSave = loanMapper.loanDtoToLoan(simulationDto.getLoan());

    if (loanToSave.getCategory() != null) {
      if (loanToSave.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        this.setBeneficiaryAndLenderAndDealForPortfolioLoans(simulationDto, loanToSave);
      } else {
        this.setBeneficiaryAndLenderForInvestorsLoans(simulationDto, loanToSave);
      }
    }
    if (simulationDto.getLoan().getCurrency() != null) {
      loanToSave.setCurrency(
          currencyMapper.currencyDtoToCurrency(simulationDto.getLoan().getCurrency()));
    }
    return loanToSave;
  }

  private void setBeneficiaryAndLenderAndDealForPortfolioLoans(LoanSimulationVariationDto simulationDto, Loan loanToSave) {
    if (simulationDto.getLoan().getBeneficiary() != null) {
      loanToSave.setBeneficiary(
          companyRepository.findById(simulationDto.getLoan().getBeneficiary().getId())
              .orElse(null));
    }
    if (simulationDto.getLoan().getLender() != null) {
      loanToSave.setLender(
          fundRepository.findById(simulationDto.getLoan().getLender().getId()).orElse(null));
    }
    if (simulationDto.getLoan().getLender() != null && simulationDto.getLoan().getBeneficiary() != null) {
      Deal deal = dealRepository.findDealByFundIdAndCompanyId(simulationDto.getLoan().getLender().getId(),
          simulationDto.getLoan().getBeneficiary().getId());
      loanToSave.setDeal(deal);
    }
  }

  private void setBeneficiaryAndLenderForInvestorsLoans(LoanSimulationVariationDto simulationDto, Loan loanToSave) {
    if (simulationDto.getLoan().getBeneficiary() != null) {
      loanToSave.setBeneficiary(
          fundRepository.findById(simulationDto.getLoan().getBeneficiary().getId())
              .orElse(null));
    }
    if (simulationDto.getLoan().getLender() != null) {
      loanToSave.setLender(
          investorRepository.findById(simulationDto.getLoan().getLender().getId()).orElse(null));
    }
  }

  @Transactional
  public void manageDeletedPortions(List<Long> deletedPortions) {
    List<LoanPortion> removedPortions = new ArrayList<>();
    LoanPortion portion;
    for (Long id : deletedPortions) {
      portion = loanPortionRepository.findById(id).orElse(null);
      if (portion != null) {
        if (portion.getReceivable() != null) {
          receivableService.deleteReceivable(portion.getReceivable().getId(), null);
          portion.setReceivable(null);
        }
        portion.setLoan(null);
        portion = loanPortionRepository.save(portion);
        removedPortions.add(portion);
      }
    }
  }

  private void deleteRelatedReceivables(Loan loan) {
    loanPortionRepository.findByLoan(loan).stream().map(LoanPortion::getReceivable)
        .filter(Objects::nonNull)
        .forEach(receivable -> receivableService.deleteReceivable(receivable.getId(), loan));

  }

  private void deletePortionsByLoan(Loan loan) {
    loanPortionRepository.deleteByLoan(loan.getId());
  }

  private ReceivableDto generateLinkedReceivable(LoanPortionDto portionDto,
      LoanSimulationVariationDto simulationDto) {
    portionDto.getReceivableDto().setAmount(portionDto.getTotalRepayment());
    portionDto.getReceivableDto().setPaymentDate(portionDto.getRepaymentDate().getTime());
    if (simulationDto.getLoan().getCategory().equals(LoanCategoryEnum.INVESTORS)) {
      portionDto.getReceivableDto().setPayable(true);
    }
    portionDto.getReceivableDto().setBeneficiary(simulationDto.getLoan().getLender());
    portionDto.getReceivableDto().setPayer(simulationDto.getLoan().getBeneficiary());

    if (portionDto.getReceivableDto().getValidated() == null) {
      portionDto.getReceivableDto().setValidated(false);
    }
    if (portionDto.getReceivableDto().getPaid() == null) {
      portionDto.getReceivableDto().setPaid(false);
    }
    return portionDto.getReceivableDto();
  }


  @Override
  @Transactional
  public void deleteLoan(Long loanId) {
    Loan loan = loanRepository.findById(loanId).orElse(null);
    if (loan != null) {
      //audit related
      Deal deal = null;
      if (loan.getCategory().equals(LoanCategoryEnum.PORTFOLIO)) {
        deal = dealRepository.findDealByFundIdAndCompanyId(loan.getLender().getId(),
            loan.getBeneficiary().getId());
      }
      if (deal != null) {
        deal.setAuditField(!deal.isAuditField());
      }
      List<Receivable> deletedReceivables = new ArrayList<>();
      for (LoanPortion portion : loan.getPortions()) {
        if (portion.getReceivable() != null) {
          deletedReceivables.add(portion.getReceivable());
        }
      }
      if (!loan.getPortions().isEmpty()) {
        loanPortionRepository.deleteAll(loan.getPortions());
      }
      List<FundCashflow> fundCashflows = fundCashflowService.findAllByLoanId(loanId);
      receivableRepository.deleteAll(deletedReceivables);
      fundCashflows.forEach(fundCashflow -> {
        try {
          fundCashflowService.deleteFundCashflow(fundCashflow.getId());
        } catch (ReceivableRelatedCashflowException e) {
          logger.error("An error occurred", e);
        }
      });
      loanRepository.delete(loan);
    }
  }

  @Override
  public ResultListWrapper<LoanDto> getAllLoansByCompany(Long companyId) {
    Company company = companyRepository.findById(companyId).orElse(null);
    List<LoanDto> loanDtos = new ArrayList<>();
    List<Loan> loans = loanRepository.findAllByBeneficiary(company);
    for (Loan loan : loans) {
      loanDtos.add(loanMapper.loanToLoanDto(loan));
    }
    Long count = loanRepository.count();

    return new ResultListWrapper<>(count, loanDtos);
  }

  @Override
  public Double valuateLoan(LoanValuationDto valuationDto) {
    if (valuationDto.getNextPortion() == null) {
      return valuationDto.getPreviousPortion().getRestCapital() + valuationDto.getPreviousPortion()
          .getInterests() + valuationDto.getPreviousPortion().getInterestsCapitalization();
    } else {
      long previousDiffInMillies = Math.abs(
          valuationDto.getNextPortion().getRepaymentDate().getTime()
              - valuationDto.getValuationDate().getTime());
      long previousDiff = TimeUnit.DAYS.convert(previousDiffInMillies, TimeUnit.MILLISECONDS);
      long nextDiffInMillies = Math.abs(valuationDto.getNextPortion().getRepaymentDate().getTime()
          - valuationDto.getPreviousPortion().getRepaymentDate().getTime());
      long nextDiff = TimeUnit.DAYS.convert(nextDiffInMillies, TimeUnit.MILLISECONDS);
      double coeff = ((double) previousDiff / nextDiff);
      double totalInterests =
          (valuationDto.getNextPortion().getInterests() + valuationDto.getNextPortion()
              .getInterestsCapitalization()) * (1 - coeff);
      return valuationDto.getNextPortion().getRestCapital() + totalInterests;
    }
  }


  @Override
  public LoanDto getLoanById(Long id) {
    Loan loan = loanRepository.findById(id).orElse(null);
    List<Loan> loanList = new ArrayList<>();
    if (loan != null) {
      loanList.add(loan);
    }
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMapLoan(loanList,
        AccessRightsStaticSectionEnum.PIPELINE_LOANS, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
    LoanDto loanDto = loanMapper.loanToLoanDto(loan);
    loanDto.setPermissionLevel(privilegeMap.getOrDefault(id, PrivilegeLevelsConstants.NO_ACCESS));
    return loanDto;
  }

  @Override
  public LoanParametersDto getLoanParameters() {
    LoanParametersDto dto = new LoanParametersDto();
    dto.setCurrencies(parameterService.getCurrencies());
    dto.setSpvs(spvService.getSpvList());
    dto.setFunds(fundService.getFundListNoAccessRights(""));
    dto.setReceivableTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.RECEIVABLE_TYPE));
    dto.setPayableTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.PAYABLE_TYPE));
    dto.setInvestorCashflowTypes(investorCashflowTypeService.getInvestorCashflowTypes());
    dto.setInvestementCashflowTypes(cashFlowParameterService.getInvestementCashflowType());
    return dto;
  }


  @Override
  public List<String> getLoanNames() {
    return loanRepository.findLoanNames();
  }

}
