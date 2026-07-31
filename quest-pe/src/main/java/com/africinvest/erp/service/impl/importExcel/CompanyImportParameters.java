package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.GrantManagement.DuplicatedParameterException;
import com.africinvest.erp.exception.GrantManagement.ParameterNotFoundException;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.service.Company.ICompanyCheckService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.DateUtileService;
import com.africinvest.utils.ImportUtils;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanyImportParameters {

  public static final float SECTOR_PERCENTAGE_BASE = 100F;
  public static final int SECTOR_COUNT_LIMIT = 3;
  private final ParameterRepository parameterRepository;

  private final OfficeRepository officeRepository;

  private final CurrencyRepository currencyRepository;

  private final ICompanyCheckService companyCheckService;

  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;

  private final CountryRepository countryRepository;

  private final CompanyRepository companyRepository;

  private final SubIndustryRepository subIndustryRepository;

  private final TagRepository tagRepository;

  private final DateUtileService dateUtileService;

  private final ImportCheckDataService importCheckDataservice;

  private final IDynamicErrorHandling errorHandler;

  private final CustomWorkflowRepository customWorkflowRepository;

  private final FundMapper fundMapper;

  private final ParameterMapper parameterMapper;

  private final IWorkflowService workflowService;

  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final ITransitionWorkflowService transitionWorkflowService;

  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;

  private final SectorRepository sectorRepository;

  private final GICSMapper gICSMapper;

  private final AccessRightsImportParameters accessRightsImportParameters;

  public String getCompanyName(ImportErrorInfo errorInfo, Set<String> names)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    boolean exists = Boolean.TRUE.equals(companyCheckService.checkNameExistence(cellValue));
    if (exists || names.contains(cellValue)) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    return cellValue;
  }

  public String getCompanyShortName(ImportErrorInfo errorInfo, Set<String> names)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    boolean exists = Boolean.TRUE.equals(companyCheckService.checkShortNameExistence(cellValue));
    if (exists || names.contains(cellValue)) {
      errorInfo.setErrorType(ImportErrorType.DUPLICATED);
      errorHandler.handleError(errorInfo);
    }
    return cellValue;
  }

  public AfricinvestEntityCategoryEnum getCategory(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    AfricinvestEntityCategoryEnum category = null;
    String cellValue = errorInfo.getCellValue();
    errorInfo.setErrorType(ImportErrorType.INVALID);
    switch (cellValue) {
      case ("Deal") -> category = AfricinvestEntityCategoryEnum.DEAL;
      case ("Investor") -> category = AfricinvestEntityCategoryEnum.INVESTOR;
      case ("Other") -> category = AfricinvestEntityCategoryEnum.OTHER;
      default -> errorHandler.handleError(errorInfo);
    }
    return category;
  }

  public Parameter getType(ImportErrorInfo errorInfo, Cell previousCell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Parameter type = null;
    String cellValue = errorInfo.getCellValue();
    if (previousCell == null || previousCell.getStringCellValue().isEmpty()) {
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    } else {
      String category = previousCell.getStringCellValue().trim();
      switch (category) {
        case "Investor" -> {
          List<Parameter> investorTypes = parameterRepository.findParameterByValueAndType(cellValue,
              ParameterTypeEnum.INVESTOR_CATEGORY);
          type = importCheckDataservice.checkArraySize(errorInfo, investorTypes.size())
              ? investorTypes.get(0) : null;
        }
        case "Other" -> {
          List<Parameter> otherTypes = parameterRepository.findParameterByValueAndType(cellValue,
              ParameterTypeEnum.OTHER_COMPANY_TYPE);
          type = importCheckDataservice.checkArraySize(errorInfo, otherTypes.size())
              ? otherTypes.get(0) : null;
        }
        default -> {
          System.out.println("Unsupported category :" + category);
        }
      }
    }
    return type;
  }

  public AfricinvestEntity getParentGroup(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Company> parentGroupCompanyResult = companyRepository.findByShortNameAndActiveIsTrue(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, parentGroupCompanyResult.size())
        ? parentGroupCompanyResult.get(0) : null;
  }

  public AfricinvestEntitySummary getTag(String cellValue) {
    List<Tag> tagsResult = tagRepository.findByWordSearch(cellValue);
    AfricinvestEntitySummary tagSummary = null;
    if (!tagsResult.isEmpty()) {
      tagSummary = new AfricinvestEntitySummary(tagsResult.get(0).getId(),
          tagsResult.get(0).getValue(), AfricinvestEntityEnumType.TAG, "TAG");
    }
    return tagSummary;
  }

  public float getSectorsPercentage(Sheet sheet, Row row, int colNumber) {
    int numberOfSectors = 0;
    for (int j = 0; j < colNumber; j++) {
      String colName = sheet.getRow(1).getCell(j).getStringCellValue().trim().replace(" (*)", "");
      if (colName.equalsIgnoreCase("Sector 1")) {
        for (int k = 0; k < SECTOR_COUNT_LIMIT; k++) {
          String sectorCellValue = ImportUtils.getCellValue(row.getCell(j + k));
          if (!sectorCellValue.trim().isEmpty()) {
            numberOfSectors++;
          }
        }
      }
    }
    return numberOfSectors != 0 ? (SECTOR_PERCENTAGE_BASE) / numberOfSectors : 0;
  }

  public void setSectors(ImportErrorInfo errorInfo, List<GICSParticipation> sectors, float percent)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (percent != 0 && !errorInfo.getCellValue().trim().isEmpty()) {
      sectors.add(this.getSector(errorInfo, percent));
    }
  }

  private GICSParticipation getSector(ImportErrorInfo errorInfo, float percentage)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<SubIndustry> subIndustryList = subIndustryRepository.findByNameAndActiveTrue(
        errorInfo.getCellValue());
    if (importCheckDataservice.checkArraySize(errorInfo, subIndustryList.size())) {
      GICSParticipation sector = new GICSParticipation();
      sector.setPercent(percentage);
      sector.setSector(subIndustryList.get(0));
      return sector;
    } else {
      return null;
    }
  }

  public Parameter getInternalSector(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> internalSectors = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.AFRICINVEST_SECTOR);
    return importCheckDataservice.checkArraySize(errorInfo, internalSectors.size())
        ? internalSectors.get(0) : null;
  }

  public GICS getPrimarySector(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Sector> primarySectors = sectorRepository.findByNameAndActiveTrue(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, primarySectors.size())
        ? gICSMapper.gicsDtoToGICS(gICSMapper.gicsToGICSDto(primarySectors.get(0))) : null;
  }

  public GICS getSecondarySector(ImportErrorInfo errorInfo, String primarySectorName)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Sector> primarySectors = sectorRepository.findByNameAndActiveTrue(primarySectorName);
    Sector primarySector = primarySectors.size() != 1 ? null : primarySectors.get(0);
    if (primarySector == null || primarySectorName.trim().isEmpty()) {
      errorInfo.setColName(errorInfo.getColName() + " type");
      errorInfo.getImportInfo().setCellNum(errorInfo.getImportInfo().getCellNum() - 1);
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    } else {
      List<GroupIndustry> groupIndustries = primarySector.getGroupIdustries().stream()
          .filter(industry -> industry.getName().equals(errorInfo.getCellValue())).toList();
      return importCheckDataservice.checkArraySize(errorInfo, groupIndustries.size())
          ? gICSMapper.gicsDtoToGICS(gICSMapper.gicsToGICSDto(groupIndustries.get(0))) : null;
    }
  }

  public Office getOfficeInCharge(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Office> offices = officeRepository.findByOfficeNameAndActiveTrue(errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, offices.size()) ? offices.get(0) : null;
  }

  public Location getCountry(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Country> countryList = countryRepository.findByName(errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, countryList.size()) ? countryList.get(0)
        : null;
  }

  // dates
  public CompanyKeyDate getCompanyKeyDate(ImportErrorInfo errorInfo, Cell cell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    CompanyKeyDateParameter keyDateParameter = companyKeyDateParameterRepository.findByActiveTrueAndValue(
        errorInfo.getColName());
    CompanyKeyDate companyKeyDate = new CompanyKeyDate();
    companyKeyDate.setCompanyKeyParameter(keyDateParameter);
    String cellValue = ImportUtils.getCellValue(cell);
    Double cellNumberValue = ImportUtils.getNumericValue(cell);
    if (keyDateParameter.isYearDate()) {
      if (cellNumberValue != null && dateUtileService.isYearValid(cellNumberValue.intValue())) {
        Calendar cld = Calendar.getInstance();
        cld.set(Calendar.YEAR, cellNumberValue.intValue());
        companyKeyDate.setDate(cld.getTime());
      } else if (!cellValue.trim().isEmpty()) {
        errorInfo.setErrorType(ImportErrorType.INVALIDDATE);
        errorHandler.handleError(errorInfo);
      }
    } else if (!cellValue.trim().isEmpty()) {
      Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
      companyKeyDate.setDate(date);
    }
    return companyKeyDate;
  }

  public Parameter getLegalFom(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> legalForms = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.COMPANY_LEGAL_FORM);
    return importCheckDataservice.checkArraySize(errorInfo, legalForms.size()) ? legalForms.get(0)
        : null;
  }

  public Parameter getESCategory(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> categories = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.ESG_CATEGORY);
    return importCheckDataservice.checkArraySize(errorInfo, categories.size()) ? categories.get(0)
        : null;
  }

  public Parameter getMonitoringCategory(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> categories = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.MONITORING_CATEGORY);
    return importCheckDataservice.checkArraySize(errorInfo, categories.size()) ? categories.get(0)
        : null;
  }

  public Currency getCurrency(ImportErrorInfo errorInfo)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    List<Currency> currencies = currencyRepository.findByNameAndActiveTrue(
        errorInfo.getCellValue());
    return importCheckDataservice.checkArraySize(errorInfo, currencies.size()) ? currencies.get(0)
        : null;
  }

  public Integer getAsOfYear(ImportErrorInfo errorInfo, Cell cell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Double cellNumberValue = ImportUtils.getNumericValue(cell);
    if (cellNumberValue != null && dateUtileService.isYearValid(cellNumberValue.intValue())) {
      return cellNumberValue.intValue();
    } else {
      errorInfo.setErrorType(ImportErrorType.INVALIDDATE);
      errorHandler.handleError(errorInfo);
      return null;
    }
  }

  public InvestmentTypeDto getDealInvestementType(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    List<InvestmentTypeParameter> types = investmentTypeParameterRepository.findByValue(
        cellValue);
    return importCheckDataservice.checkArraySize(errorInfo, types.size())
        ? parameterMapper.investmentTypeParameterToInvestmentTypeDto(
        types.get(0)) : null;
  }

  public FundNameDto getDealFund(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    return fundMapper.fundToFundNameDto(accessRightsImportParameters.getFund(errorInfo, true));
  }

  public CustomWorkflow getDealWorkflow(ImportErrorInfo errorInfo)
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
        return workflows.get(0);
      }
    }
  }

  public Parameter getLegalFom(String cellValue) {
    List<Parameter> legalForms = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        cellValue, ParameterTypeEnum.COMPANY_LEGAL_FORM);
    if (legalForms.size() == 1) {
      return legalForms.get(0);
    } else if (legalForms.isEmpty()) {
      throw new ParameterNotFoundException("Company Legal Form Parameter Type Not Found");
    } else {
      throw new DuplicatedParameterException("Company Legal Form Parameter Type Duplicated");
    }
  }
}
