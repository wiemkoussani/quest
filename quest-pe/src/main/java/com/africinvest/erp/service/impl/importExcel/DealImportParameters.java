package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.StatusGroup;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.ImportInfo;
import com.africinvest.erp.dto.importExcel.deal.DealOverviewFields;
import com.africinvest.erp.dto.importExcel.deal.DealParamsHeaders;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Deal.IDealCompanyOverviewService;
import com.africinvest.erp.service.Deal.IDealValidationService;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DealImportParameters {

  public static final int DEFAULT_PERCENTAGE = 100;
  private final ImportCheckDataService importCheckDataservice;
  private final ParameterRepository parameterRepository;
  private final LocationMapper locationMapper;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final IWorkflowService workflowService;
  private final CustomWorkflowRepository customWorkflowRepository;
  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final ITransitionWorkflowService transitionWorkflowService;
  private final IDynamicErrorHandling errorHandler;
  private final IParameterService parameterService;
  private final IOverviewFieldsParameterService overviewFieldsParameterService;
  private final FundMapper fundMapper;
  private final WorkflowDefinitionRepository workflowDefinitionRepository;
  private final SPVMapper spvMapper;
  private final IDealCompanyOverviewService dealCompanyOverviewService;
  private final ParameterMapper parameterMapper;
  private final CompanyMapper companyMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final CurrencyMapper currencyMapper;
  private final IDealValidationService dealValidationService;
  private final ISubmittedFormService submittedFormService;
  private final AllGeneralImportParameters allGeneralImportParameters;
  private final AccessRightsImportParameters accessRightsImportParameters;

  //getCompanySummary
  public CompanySummaryDto getCompany(ImportErrorInfo errorInfo, InvestmentTypeDto dealType)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    Company company = accessRightsImportParameters.getCompany(errorInfo, true);
    CompanySummaryDto companySummary =
        company != null ? companyMapper.companyToCompanySummaryDto(company) : null;
    if (companySummary != null) {
      boolean isCompanyInvestor = company.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR);
      boolean isDealCrossAndCompanyNotPortfolio = dealType != null && dealType.getInvestmentType().
          equals(DealTypeEnum.CROSSINV) && !company.getDynamicCompanyStatus()
          .equals(CompanyDynamicStatusEnum.IN_PORTFOLIO);
      if (isCompanyInvestor) {
        errorInfo.setColName(errorInfo.getColName() + " type investor");
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
        return null;
      } else if (isDealCrossAndCompanyNotPortfolio) {
        errorInfo.setColName(errorInfo.getColName() + " not in portfolio");
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
        return null;
      }
    }
    return companySummary;
  }

  public InvestmentTypeDto getDealInvestementType(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    List<InvestmentTypeParameter> types = investmentTypeParameterRepository.findByValueAndActiveTrue(cellValue);
    return importCheckDataservice.checkArraySize(errorInfo, types.size())
        ? parameterMapper.investmentTypeParameterToInvestmentTypeDto(
        types.get(0)) : null;
  }

  public CustomWorkflowDto getDealWorkflow(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    List<CustomWorkflow> workflows = customWorkflowRepository.findByNameAndActiveTrue(cellValue);
    if (workflows.isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.NOTFOUND);
      errorHandler.handleError(errorInfo);
      return null;
    } else if (workflows.size() > 1) {
      errorInfo.setErrorType(ImportErrorType.NOTUNIQUE);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      WorkflowDefinitionDto workflowDefinitionDto =
          workflows.get(0) == null ? transitionWorkflowService.getLastWorkflowDefinition()
              : workflowService.getLastDefinitionByCustomWorkflow(workflows.get(0).getId());
      WorkflowDefinition lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(
          workflowDefinitionDto);
      if (!workflowService.hasCompleteDefinition(lastWorkflowDefinition)) {
        errorInfo.setErrorType(ImportErrorType.WORKFLOW);
        errorHandler.handleError(errorInfo);
        return null;
      } else {
        return workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(workflows.get(0));
      }
    }
  }

  public String getDealStatus(ImportErrorInfo errorInfo, CustomWorkflowDto workflowDto)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    WorkflowDefinition lastWorkflowDef = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        workflowDto.getId());
    StatusGroup statusGroup = lastWorkflowDef != null ? lastWorkflowDef.getStatusGroup() : null;
    List<Status> enabledStatus = statusGroup != null ? statusGroup.getStatus() : new ArrayList<>();
    List<String> labels = enabledStatus.stream()
        .map(Status::getLabel)
        .filter(label -> label.equals(errorInfo.getCellValue())).toList();
    return importCheckDataservice.checkArraySize(errorInfo, labels.size()) ? labels.get(0) : null;
  }

  public LocationParticipationDto getCountryOfOperation(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Location country = allGeneralImportParameters.getCountry(errorInfo);
    if (country != null) {
      LocationParticipationDto locationParticipationDto = new LocationParticipationDto();
      locationParticipationDto.setLocationDto(locationMapper.locationToLocationDto(country));
      locationParticipationDto.setPercent(DEFAULT_PERCENTAGE);
      return locationParticipationDto;
    }
    return null;
  }

  public CurrencyDto getCurrency(ImportErrorInfo errorInfo)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    return currencyMapper.currencyToCurrencyDto(allGeneralImportParameters.getCurrency(errorInfo));
  }

  public FundNameDto getDealFund(ImportErrorInfo errorInfo, InvestmentTypeDto dealType)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    boolean isFundRequired = dealType != null && (dealType.getInvestmentType().
        equals(DealTypeEnum.COINV) || dealType.getInvestmentType()
        .equals(DealTypeEnum.FOLLOWONINV));
    if (isFundRequired && cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else if (!cellValue.trim().isEmpty()) {
      return fundMapper.fundToFundNameDto(accessRightsImportParameters.getFund(errorInfo, true));
    }
    return null;
  }

  public AfricinvestEntityDto getSeller(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    return africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(accessRightsImportParameters.getCompany(errorInfo, true));
  }

  public Boolean getMultiCountry(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    if (errorInfo.getCellValue().equalsIgnoreCase("Multi")) {
      return false;
    } else if (errorInfo.getCellValue().equalsIgnoreCase("Single")) {
      return true;
    } else {
      errorInfo.setErrorType(ImportErrorType.YESNO);
      errorHandler.handleError(errorInfo);
      return null;
    }
  }

  public SPVNameDto getSpv(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    return spvMapper.spvToSPVNameDto(allGeneralImportParameters.getSpv(errorInfo));
  }

  public void getRequiredAndDisplayedFields(String statusLabel, CustomWorkflowDto workflow,
      DealOverviewFields overviewFieldsLists) {
    if (statusLabel != null && !statusLabel.isEmpty() && workflow != null) {
      List<String> fields = new ArrayList<>();
      List<String> requiredFields = new ArrayList<>();
      List<String> displayedFields = new ArrayList<>();
      List<OverviewFieldsDto> overviewFields = parameterService.getDealOverviewFieldsByWorkflowAndStatus(
          workflow.getId(), statusLabel);
      for (OverviewFieldsDto overviewField : overviewFields) {
        overviewField.getFieldConfigurationByStatus().forEach((s, config) -> {
          String label = this.getOverviewFieldLabel(overviewField.getLabel());
          fields.add(label);
          if (config.isMandatory()) {
            requiredFields.add(label);
          }
          if (config.isDisplayed()) {
            displayedFields.add(label);
          }
        });
      }
      overviewFieldsLists.setFields(fields);
      overviewFieldsLists.setDisplayedFields(displayedFields);
      overviewFieldsLists.setMandatoryFields(requiredFields);
    }
  }

  private String getOverviewFieldLabel(String label) {
    switch (label) {
      case ("Currency") -> {
        return ("Deal Currency");
      }
      case ("Fund Investment Size (In FCY)") -> {
        return ("Ticket Size (In FCY)");
      }
      case ("Fund Investment Size (In LCY)") -> {
        return ("Ticket Size (In LCY)");
      }
      default -> {
        return label;
      }
    }
  }

  public Set<IcApprovalDto> setIcApprovals(List<ICApprovalInstrumentTypeDto> icApprovalInstTypes,
      Set<IcApprovalDto> icApprovals) {
    for (ICApprovalInstrumentTypeDto icApprovalInstType : icApprovalInstTypes) {
      IcApprovalDto icApproval = new IcApprovalDto();
      icApproval.setIcApprovalInstrumentType(icApprovalInstType);
      icApproval.setCoIcApproval(false);
      icApprovals.add(icApproval);
    }
    return icApprovals;
  }

  public IcApprovalDto getIcApprovalByInstrumentType(
      ICApprovalInstrumentTypeDto icApprovalInstType, Set<IcApprovalDto> icApprovals) {
    return icApprovals.stream()
        .filter(icApproval -> icApproval.getIcApprovalInstrumentType().equals(icApprovalInstType))
        .findFirst().orElse(null);
  }

  public ICApprovalInstrumentTypeDto getICApprovalInstType(
      List<ICApprovalInstrumentTypeDto> icApprovalInstTypes, String colName) {
    return icApprovalInstTypes.stream()
        .filter(icApproval -> icApproval.getValue().equals(colName)).findFirst().orElse(null);
  }

  public void checkDealNameExistenceAndFollowOn(CompanyDealTeamWrapperDto wrapper, DealDetailsDto dealDetails,
      Set<String> dealNames, ImportInfo info)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (wrapper != null && wrapper.getCompanySummary() != null && dealDetails != null
        && dealDetails.getInvestmentType() != null) {
      String dealName = null;
      DealTypeEnum dealType = dealDetails.getInvestmentType().getInvestmentType();
      FundNameDto firstInv =
          dealDetails.getFirstInvestmentEntity() != null ?
              dealDetails.getFirstInvestmentEntity().getInvestmentEntity() : null;
      FundNameDto secondInv = dealDetails.getSecondInvestmentEntity() != null ?
          dealDetails.getSecondInvestmentEntity().getInvestmentEntity() : null;
      Long firstId = firstInv != null ? firstInv.getId() : null;
      Long secondId = secondInv != null ? secondInv.getId() : null;
      DealNameCheckDto dealNameCheck = new DealNameCheckDto(wrapper.getCompanySummary().getName(),
          wrapper.getCompanySummary().getShortName(), firstId, secondId,
          dealType.equals(DealTypeEnum.COINV));
      if (firstInv != null) {
        dealName = wrapper.getCompanySummary().getShortName() + "_" + firstInv.getShortName();
      }
      if (dealType.equals(DealTypeEnum.FOLLOWONINV)) {
        if (Boolean.FALSE.equals(dealValidationService.checkFollowOnInvestment(dealNameCheck))) {
          ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info)
              .errorType(ImportErrorType.FOLLOWONINCOMPATIBLE).build();
          errorHandler.handleError(errorInfo);
        }
      } else {
        if (Boolean.TRUE.equals(dealValidationService.checkDealNameExistence(dealNameCheck)) || (
            dealName != null && dealNames.contains(dealName))) {
          ImportErrorInfo errorInfo = ImportErrorInfo.builder().importInfo(info)
              .errorType(ImportErrorType.DEALEXISTS).build();
          errorHandler.handleError(errorInfo);
        } else {
          dealNames.add(dealName);
        }
      }
    }
  }

  public boolean checkFundRequirement(CustomWorkflowDto customWorkflow, String statusLabel,
      ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (customWorkflow != null && statusLabel != null && !statusLabel.isEmpty()) {
      WorkflowDefinition workflowDefinition = workflowDefinitionRepository
          .findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(customWorkflow.getId());
      if (workflowDefinition != null && workflowDefinition.getCashflowStatusList() != null) {
        for (Status status : workflowDefinition.getCashflowStatusList()) {
          if (statusLabel.equals(status.getLabel()) && errorInfo.getCellValue().isEmpty()) {
            errorInfo.setErrorType(ImportErrorType.REQUIRED);
            errorHandler.handleError(errorInfo);
            return true;
          }
        }
      }
    }
    return false;
  }

  public CompanySizeDto getCompanySizeFromDealDetails(DealDetailsDto details) {
    CompanySizeDto companySize = new CompanySizeDto();
    if (details.getAsOfDate() != null) {
      companySize.setAsOfDate(details.getAsOfDate());
    }
//        if (details.getRevenue() != null) {
//            companySize.setRevenue(details.getRevenue());
//        }
    if (details.getEbitda() != null) {
      companySize.setEbitda(details.getEbitda());
    }
    if (details.getNetIncome() != null) {
      companySize.setNetIncome(details.getNetIncome());
    }
    if (details.getNetEquity() != null) {
      companySize.setNetEquity(details.getNetEquity());
    }
    if (details.getNetDebt() != null) {
      companySize.setNetDebt(details.getNetDebt());
    }
    if (details.getTotalAssets() != null) {
      companySize.setTotalAssets(details.getTotalAssets());
    }
//        if (details.getSalaries() != null) {
//            companySize.setSalaries(details.getSalaries());
//        }
    if (details.getKeyFigures() != null) {
      companySize.setKeyFigures(details.getKeyFigures());
    }
    return companySize;
  }

  public CashInOutDto getCashInOutFromDealDetails(DealDetailsDto details) {
    CashInOutDto cashInOut = new CashInOutDto();
    if (details.isCashIn()) {
      cashInOut.setCashIn(true);
    }
    if (details.isCashOut()) {
      cashInOut.setCashOut(true);
    }
    if (details.getCashInAmount() != null) {
      cashInOut.setCashInAmount(details.getCashInAmount());
    }
    if (details.getCashOutAmount() != null) {
      cashInOut.setCashOutAmount(details.getCashOutAmount());
    }
//    if (details.getAnticipatedOwnership() != null) {
//      cashInOut.setAnticipatedOwnership(details.getAnticipatedOwnership());
//    }
    return cashInOut;
  }

  public MultiplesDto getMultiplesFromDealDetails(DealDetailsDto details) {
    MultiplesDto multiples = new MultiplesDto();
    if (details.getPriceEarning() != null) {
      multiples.setPriceEarning(details.getPriceEarning());
    }
    if (details.getPriceToBook() != null) {
      multiples.setPriceToBook(details.getPriceToBook());
    }
    if (details.getComments() != null) {
      multiples.setComments(details.getComments());
    }
    if (details.getPremoneyEval() != null) {
      multiples.setPremoneyEval(details.getPremoneyEval());
    }
    if (details.getPostmoneyEval() != null) {
      multiples.setPostmoneyEval(details.getPostmoneyEval());
    }
    if (details.getValuationAtEntry() != null) {
      multiples.setValuationAtEntry(details.getValuationAtEntry());
    }
    return multiples;
  }

  public OverviewMainTermsDto getMainTermsFromDealDetails(DealDetailsDto details,
      String businessDescription) {
    OverviewMainTermsDto mainTerms = new OverviewMainTermsDto();
    mainTerms.setBusinessDescription(businessDescription);
    if (details.getInvestmentThesis() != null) {
      mainTerms.setInvestmentThesis(details.getInvestmentThesis());
    }
    if (details.getImpactThesis() != null) {
      mainTerms.setImpactThesis(details.getImpactThesis());
    }
    if (details.getUseOfFunds() != null) {
      mainTerms.setUseOfFunds(details.getUseOfFunds());
    }
    if (details.getIdentifiedRisk() != null) {
      mainTerms.setIdentifiedRisk(details.getIdentifiedRisk());
    }
    if (details.getMainTerms() != null) {
      mainTerms.setMainTerms(details.getMainTerms());
    }
    return mainTerms;
  }

  public OverviewIcApprovalDto getIcApprovalFromDealDetails(DealDetailsDto details) {
    OverviewIcApprovalDto icApproval = new OverviewIcApprovalDto();
    if (details.getIcApproval() != null) {
      icApproval.setIcApproval(details.getIcApproval());
    }
    if (details.getIcApprovals() != null) {
      icApproval.setIcApprovals(details.getIcApprovals());
    }
    return icApproval;
  }

  public DealParamsHeaders getParamsHeaders() {
    List<String> keyFigures = parameterRepository.findParameterValuesByTypeAndActiveTrue(
        ParameterTypeEnum.KEY_FIGURES);
    List<String> cashInOut = new ArrayList<>();
    List<String> valuations = parameterRepository.findParameterValuesByTypeAndActiveTrue(
        ParameterTypeEnum.VALUATION_AT_ENTRY);
    List<String> otherInfo = new ArrayList<>();
    List<String> mainTerms = parameterRepository.findParameterValuesByTypeAndActiveTrue(
        ParameterTypeEnum.MAIN_TERMS);
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypes = overviewFieldsParameterService.getICApprovalInstrumentType();
    return new DealParamsHeaders(keyFigures, cashInOut, valuations, otherInfo, mainTerms,
        icApprovalInstrumentTypes);
  }

  public ParameterDto getStructureParameter(ParameterTypeEnum parameterTypeEnum,
      ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> internalSectors = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getColName(), parameterTypeEnum);
    return importCheckDataservice.checkArraySize(errorInfo, internalSectors.size())
        ? parameterMapper.parameterToParameterDto(internalSectors.get(0)) : null;
  }

  public void setOverviewFields(CompanyDealTeamWrapperDto companyAndDeal, Deal deal,
      Company company) {
    DealDetailsDto details = companyAndDeal.getDealExcelImportDetails();
    CompanySizeDto companySizeDto = this.getCompanySizeFromDealDetails(details);
    CashInOutDto cashInOutDto = this.getCashInOutFromDealDetails(details);
    MultiplesDto multiplesDto = this.getMultiplesFromDealDetails(details);

    OverviewMainTermsDto mainTermsDto = this.getMainTermsFromDealDetails(details,
        company.getBusinessDescription());
    OverviewIcApprovalDto icApprovalDto = this.getIcApprovalFromDealDetails(
        details);
    this.setCompanySize(deal, companySizeDto);
    this.saveCustomValuationAtEntry(multiplesDto, details.getCustomValuationAtEntry());
    dealCompanyOverviewService.saveCompanySize(deal.getId(), companySizeDto);
    dealCompanyOverviewService.saveOverviewCashInCashOut(deal.getId(), cashInOutDto, Boolean.TRUE);
    dealCompanyOverviewService.saveOverviewMultiples(deal.getId(), multiplesDto);
    dealCompanyOverviewService.saveOverviewMainTerms(company.getId(), deal.getId(), mainTermsDto);
    dealCompanyOverviewService.saveOverviewIcApproval(deal.getId(), icApprovalDto);
  }

  //Not import related
  @Transactional
  public void setOverviewFields(TaskOpportunityDto opportunity, Deal deal,
      Company company) {
    DealDetailsDto details = opportunity.getDealDetails();
    CompanySizeDto companySizeDto = this.getCompanySizeFromDealDetails(details);
    CashInOutDto cashInOutDto = this.getCashInOutFromDealDetails(details);
    cashInOutDto.setAnticipatedOwnership(company.getAnticipatedOwnership());
    MultiplesDto multiplesDto = this.getMultiplesFromDealDetails(details);

    OverviewMainTermsDto mainTermsDto = this.getMainTermsFromDealDetails(details,
        company.getBusinessDescription());
    OverviewIcApprovalDto icApprovalDto = this.getIcApprovalFromDealDetails(
        details);
    this.setCompanySize(deal, companySizeDto);
    this.saveCustomValuationAtEntry(multiplesDto, details.getCustomValuationAtEntry());
    dealCompanyOverviewService.saveCompanySize(deal.getId(), companySizeDto);
    dealCompanyOverviewService.saveOverviewCashInCashOut(deal.getId(), cashInOutDto);
    dealCompanyOverviewService.saveOverviewMultiples(deal.getId(), multiplesDto);
    dealCompanyOverviewService.saveOverviewMainTerms(company.getId(), deal.getId(), mainTermsDto);
    dealCompanyOverviewService.saveOverviewIcApproval(deal.getId(), icApprovalDto);
  }

  private void saveCustomValuationAtEntry(MultiplesDto multiplesDto, SubmittedFormDto submittedFormDto) {
    if (submittedFormDto != null) {
      multiplesDto.setCustomValuationAtEntry(submittedFormService.saveSubmittedForm(submittedFormDto));
    }
  }

  //When keyFigures related to company are not present in the template get them from the company so they are not set to null
  private void setCompanySize(Deal deal, CompanySizeDto dto) {
    Company company = deal.getCompany();
    if (company != null) {
      if (dto.getNetEquity() == null) {
        dto.setNetEquity(company.getNetEquity());
      }
      if (dto.getAsOfYear() == null) {
        dto.setAsOfYear(company.getAsOfYear());
      }
      if (dto.getEbitda() == null) {
        dto.setEbitda(company.getEbitda());
      }
      if (dto.getNetIncome() == null) {
        dto.setNetIncome(company.getNetIncome());
      }
      if (dto.getTotalAssets() == null) {
        dto.setTotalAssets(company.getTotalAssets());
      }
      if (dto.getNetDebt() == null) {
        dto.setNetDebt(company.getNetDebt());
      }
      if (dto.getNumberOfEmployees() == null) {
        dto.setNumberOfEmployees(company.getNumberOfEmployees());
      }
      if (dto.getTurnover() == null) {
        dto.setTurnover(company.getTurnover());
      }
      if (dto.getFinancialsCurrency() == null && company.getFinancialsCurrency() != null) {
        dto.setFinancialsCurrency(
            currencyMapper.currencyToCurrencyDto(company.getFinancialsCurrency()));
      }
      if (dto.getRevenue() == null) {
        dto.setRevenue(company.getRevenue());
      }
      if (dto.getSalaries() == null) {
        dto.setSalaries(company.getSalaries());
      }
    }
  }
}
