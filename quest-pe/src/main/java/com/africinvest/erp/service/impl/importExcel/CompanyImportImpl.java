package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.deal.DealSourceDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.importExcel.*;
import com.africinvest.erp.dto.importExcel.company.CompanyAndDeal;
import com.africinvest.erp.dto.importExcel.company.CompanyAndDealDto;
import com.africinvest.erp.dto.importExcel.company.DealAndWorkflow;
import com.africinvest.erp.dto.importExcel.company.ExtractedCompanyDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.dealAndCompany.ICompanyAndDealsService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.impl.exportExcelCSV.DataValidationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.ICompanyImport;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanyImportImpl implements ICompanyImport {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.COMPANY;
  public static final Integer MAX_ROWS = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  final TagRepository tagRepository;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final Integer headerRow = (Integer) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.TEMPLATE_HEADERS_ROW);
  private final ICompanyParameterService companyParameterService;
  private final CompanyImportParameters companyImportParameters;
  private final DealImportParameters dealImportParameters;
  private final ImportNotificationUtilService notificationUtil;
  private final IDynamicErrorHandling errorHandler;
  private final IImportService importService;
  private final ICompanyService companyService;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final ICompanyAndDealsService companyAndDealsService;
  private final CompanySaveImpl companySave;
  private final ImportParameters importParameters;
  private final ImportParameters importParams;
  private final CompanyMapper companyMapper;
  private final CurrencyMapper currencyMapper;
  private final AIUserMapper aiUserMapper;
  private final ParameterMapper parameterMapper;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final CustomFieldImportParameters customFieldImportParameters;
  private final DataValidationServiceImpl dataValidationService;
  private final ISubmittedFormService submittedFormService;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final AllGeneralImportParameters allGeneralImportParameters;
  @Value("${application.client}")
  private String client;

  @Transactional
  public void importCompanies(File file, AIUser user) throws IOException {
    try {
      LinkedHashMap<CompanyAndDeal, ImportInfoDto> generatedCompanies = sheetToCompanies(new FileInputStream(file), user,
          false);
      List<CompanyAndDeal> companiesToImport = generatedCompanies.keySet().stream().toList();
      if (!companiesToImport.isEmpty()) {
        for (CompanyAndDeal companyAndDeal : companiesToImport) {
          Company company = companyAndDeal.getCompany();
          CompanyAndDealDto companyAndDealDto =
              company.getCategory().equals(AfricinvestEntityCategoryEnum.DEAL) ? this.setCompanyAndDealDto(
                  companyAndDeal) : null;
          this.saveCompanyWithRelatedEntities(companyAndDealDto, company);
        }
        this.notificationUtil.sendSuccessNotification(file.getName(), importTypeEnum, user);
      } else {
        notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException |
             MandatoryFieldException | IOException | BooleanException | IncorrectException |
             AlreadyExistException | AccessRightsException e) {
      logger.error("An error occurred", e);
    } catch (WorkflowDefinitionNotFoundException | IllegalStatementException | GlobalFundException |
             AfricinvestEntitySummaryNotFoundException | FundNotFoundException e) {
      throw new RuntimeException(e);
    } catch (InvalidFormatException e) {
      throw new RuntimeException(e);
    }
    Files.deleteIfExists(file.toPath());
  }

  @Transactional
  public List<EnabledEntity> saveCompaniesDynamic(Long templateId, Long fileId,
      List<ExtractedCompanyDto> companiesInfo, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException, AfricinvestEntitySummaryNotFoundException, FundNotFoundException {
    Workbook templateWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(templateId));
    Workbook fileWorkbook = ImportUtils.getWorkbook(importService.getFileInputStream(fileId));
    Sheet templateSheet = templateWorkbook.getSheetAt(1);
    ArrayList<Integer> deletedRows = new ArrayList<>();
    for (ExtractedCompanyDto info : companiesInfo) {
      this.saveCompanyWithRelatedEntities(info.getEntity(), null);
      deletedRows.add(info.getRow());
    }
    ImportUtils.removeRowsAndShift(templateSheet, fileWorkbook, selectedSheets, selectedColumns,
        deletedRows, enabledEntities);
    importService.writeWorkbooks(templateId, fileId, templateWorkbook, fileWorkbook);
    this.notificationUtil.sendImportNotification(companiesInfo.isEmpty(), importTypeEnum, user);
    return enabledEntities;
  }

  @Transactional
  public void saveCompanyWithRelatedEntities(CompanyAndDealDto companyAndDealDto, Company company)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException, AfricinvestEntitySummaryNotFoundException, FundNotFoundException {
    if (companyAndDealDto != null && companyAndDealDto.getCompany().getCategory()
        .equals(AfricinvestEntityCategoryEnum.DEAL)) {
      if (companyAndDealDto.getCompany().getSubmittedForm() != null) {
        companyAndDealDto.getCompany()
            .setSubmittedForm(submittedFormService.saveSubmittedForm(companyAndDealDto.getCompany().getSubmittedForm()));
      }
      companyAndDealsService.saveCompanyAndDeal(this.getCompanyDealTeamWrapper(companyAndDealDto));
    } else {
      Company savedCompany = company != null ? companySave.saveCompany(companyMapper.companyToCompanyDetailsDto(company))
          : companySave.saveCompany(companyAndDealDto.getCompany());
      companyService.createRelatedEntitiesFromCompany(savedCompany, null);
    }
  }

  public List<ExtractedCompanyDto> getCompaniesDynamic(Long id, AIUser user) {
    InputStream fileInputStream = importService.getFileInputStream(id);
    LinkedHashMap<CompanyAndDeal, ImportInfoDto> generatedCompanies;
    List<ExtractedCompanyDto> companiesToImport = new ArrayList<>();
    try {
      generatedCompanies = this.sheetToCompanies(fileInputStream, user, true);
      for (Map.Entry<CompanyAndDeal, ImportInfoDto> entry : generatedCompanies.entrySet()) {
        ExtractedCompanyDto extractedCompanyDto = new ExtractedCompanyDto(
            this.setCompanyAndDealDto(entry.getKey()), entry.getValue().getRow(),
            entry.getValue().getErrors());
        companiesToImport.add(extractedCompanyDto);
      }
    } catch (SecurityException | NotUniqueResultException | InvalidContentException |
             ResultNotFoundException | MandatoryFieldException | IOException | BooleanException |
             IncorrectException | AlreadyExistException | WorkflowDefinitionNotFoundException |
             InvalidFormatException | AccessRightsException e) {
      logger.error("An error occurred", e);
    }
    return companiesToImport;
  }

  private CompanyAndDealDto setCompanyAndDealDto(CompanyAndDeal companyAndDeal) {
    CompanyDetailsDto companyDetailsDto =
        companyMapper.companyToCompanyDetailsDto(companyAndDeal.getCompany());
    DealDto dealDto = companyAndDeal.getDeal();
    CustomWorkflowDto workflowDto = workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
        companyAndDeal.getWorkflow());
    return new CompanyAndDealDto(companyDetailsDto, dealDto, workflowDto);
  }

  private CompanyDealTeamWrapperDto getCompanyDealTeamWrapper(CompanyAndDealDto companyAndDeal) {
    Company company = companyMapper.companyDetailsDtoToCompany(companyAndDeal.getCompany());
    return new CompanyDealTeamWrapperDto(companyMapper.companyToCompanyDto(company),
        companyMapper.companyToCompanySummaryDto(company),
        companyMapper.companyToCompanyDetailsDto(company), companyAndDeal.getDeal(), null,
        new ArrayList<>(), companyAndDeal.getWorkflow());
  }

  private LinkedHashMap<CompanyAndDeal, ImportInfoDto> sheetToCompanies(InputStream fileInputStream, AIUser user,
      boolean isDynamic)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, SecurityException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, WorkflowDefinitionNotFoundException, InvalidFormatException, AccessRightsException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    Sheet sheet = ImportUtils.getSheet(workbook, (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    fileInputStream.close();
    workbook.close();
    if (sheet == null) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.WRONG_TEMPLATE, user);
      return new LinkedHashMap<>();
    } else {
      return getAllCompaniesFromSheet(sheet, user, isDynamic);
    }
  }

  private LinkedHashMap<CompanyAndDeal, ImportInfoDto> getAllCompaniesFromSheet(Sheet sheet,
      AIUser user, boolean isDynamic)
      throws SecurityException, IOException, MandatoryFieldException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    int colNumber = sheet.getRow(headerRow).getLastCellNum();
    List<CompanyKeyDateParameterDto> companyKeyDateParameters = companyParameterService.getCompanyKeyDate();
    List<String> keyDateParametersLabel = new ArrayList<>();
    for (CompanyKeyDateParameterDto param : companyKeyDateParameters) {
      keyDateParametersLabel.add(param.getValue());
    }
    LinkedHashMap<CompanyAndDeal, ImportInfoDto> companiesAndDeals = new LinkedHashMap<>();
    if (ImportUtils.isSheetEmpty(sheet)) {
      notificationUtil.fileErrorNotification(importTypeEnum, ImportErrorType.EMPTYSHEET, user);
    } else {
      Map<String, Set<String>> namesAndShortNames = new HashMap<>(
          Map.of("name", new HashSet<>(), "shortName", new HashSet<>()));
      List<TemplateHeader> companyHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
      List<TemplateHeader> companyDealHeaders = TemplateExportHeaderUtils.getCompanyDealHeaders(client);
      List<String> companyRequiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(companyHeaders);
      List<String> dealRequiredHeaders = TemplateExportHeaderUtils.getRequiredHeaders(companyDealHeaders);
      List<CustomFieldDto> customFieldDtos = templateGenerationService.getCustomFieldsByImportType(importTypeEnum);
      DealSourceDto dealSource = new DealSourceDto();
      for (int i = headerRow + 1; i <= MAX_ROWS + headerRow + 1; i++) {
        if (!ImportUtils.isRowEmpty(sheet.getRow(i))) {
          getCompanyAndDeal(sheet, user, isDynamic, i, customFieldDtos, companyHeaders, companyRequiredHeaders, keyDateParametersLabel,
              namesAndShortNames,
              colNumber, dealSource, dealRequiredHeaders, companiesAndDeals);
        }
      }
    }
    return companiesAndDeals;
  }

  public void getCompanyAndDeal(Sheet sheet, AIUser user, boolean isDynamic, int i, List<CustomFieldDto> customFieldDtos,
      List<TemplateHeader> companyHeaders, List<String> companyRequiredHeaders, List<String> keyDateParametersLabel,
      Map<String, Set<String>> namesAndShortNames, int colNumber, DealSourceDto dealSource, List<String> dealRequiredHeaders,
      LinkedHashMap<CompanyAndDeal, ImportInfoDto> companiesAndDeals)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    Row row = sheet.getRow(i);
    List<ImportErrorDto> errorsList = new ArrayList<>();
    List<CustomField> customFields = templateGenerationService.customFieldDtosToCustomFields(customFieldDtos);
    SubmittedForm submittedForm = new SubmittedForm();
    List<CustomFieldValue> customFieldValues = new ArrayList<>();
    Company company = new Company();
    DealAndWorkflow dealAndWorkflow = new DealAndWorkflow(new DealDto(),
        new CustomWorkflow());
    InvestmentEntityDto investment = new InvestmentEntityDto();
    List<GICSParticipation> sectors = new ArrayList<>();
    Address fullAddress = new Address();
    int companyHeadersSize = companyHeaders.size();
    //get sector percentage in that row: all sector percentages are equal
    float sectorPercentage = companyImportParameters.getSectorsPercentage(sheet, row,
        companyHeadersSize);
    for (int j = 0; j < companyHeadersSize; j++) {
      ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
      this.setCompanyFieldFromCell(sheet, info, company, companyRequiredHeaders,
          fullAddress, sectorPercentage, sectors, keyDateParametersLabel, namesAndShortNames, customFields, customFieldValues);
    }
    if (company.getCategory() != null && company.getCategory()
        .equals(AfricinvestEntityCategoryEnum.DEAL)) {
      for (int j = companyHeadersSize + 1; j < colNumber; j++) {
        ImportInfo info = new ImportInfo(importTypeEnum, isDynamic, errorsList, i, j, user);
        this.setDealFieldFromCell(sheet, info, company, dealAndWorkflow, dealSource, dealRequiredHeaders,
            investment);
      }
    }
    if (company.getName() != null) {
      namesAndShortNames.get("name").add(company.getName());
    }
    if (company.getShortName() != null) {
      namesAndShortNames.get("shortName").add(company.getShortName());
    }
    ImportInfoDto importInfo = new ImportInfoDto(i, errorsList);
    submittedForm.setCustomFieldValues(customFieldValues);
    company.setSubmittedForm(submittedForm);
    company.setFullAddress(fullAddress);
    company.setSectorsParticipation(sectors);
    for (GICSParticipation GICParticipation : sectors) {
      company.getSectors().add(GICParticipation.getSector());
    }
    DealDto deal = dealAndWorkflow.getDeal();
    deal.setConfidential(false);
    CustomWorkflow workflow = dealAndWorkflow.getWorkflow();
    deal.getInvestments().setFirstInvestment(investment);
    if (dealSource.getSource() != null) {
      deal.getDealSources().add(dealSource);
    }
    CompanyAndDeal companyAndDeal = new CompanyAndDeal(company, deal, workflow);
    companiesAndDeals.put(companyAndDeal, importInfo);
  }

  public void setCompanyFieldFromCell(Sheet sheet, ImportInfo importInfo, Company company,
      List<String> requiredHeaders, Address fullAddress, float sectorPercentage,
      List<GICSParticipation> sectors, List<String> keyDateParametersLabel,
      Map<String, Set<String>> namesAndShortNames, List<CustomField> customFields, List<CustomFieldValue> customFieldValues)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String colName = sheet.getRow(headerRow).getCell(importInfo.getCellNum()).getStringCellValue()
        .trim().replace(" (*)", "");
    String cellValue = ImportUtils.getCellValue(cell);
    Double cellNumberValue = ImportUtils.getNumericValue(cell);
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    if (!colName.equalsIgnoreCase("Type")) {
      importParameters.checkRequiredFields(errorInfo, requiredHeaders);
    }
    if (colName.equalsIgnoreCase("Type") || !cellValue.trim().isEmpty()) {
      setCompanyOwners(company, colName, errorInfo);

      setCompanySectors(importInfo, company, sectorPercentage, sectors, colName, errorInfo, row);

      setFullAddress(fullAddress, colName, cellValue, errorInfo);

      setCompanyMainFinancials(company, colName, cellNumberValue, errorInfo, cell);

      if (colName.equalsIgnoreCase("Name")) {
        company.setName(
            companyImportParameters.getCompanyName(errorInfo, namesAndShortNames.get("name")));
      } else if (colName.equalsIgnoreCase("Short Name")) {
        company.setShortName(companyImportParameters.getCompanyShortName(errorInfo,
            namesAndShortNames.get("shortName")));
      } else if (colName.equalsIgnoreCase("Category")) {
        company.setCategory(companyImportParameters.getCategory(errorInfo));
      } else if (colName.equalsIgnoreCase("Type")) {
        setCompanyType(importInfo, company, row, cellValue, errorInfo);
      } else if (colName.equalsIgnoreCase("Parent Group")) {
        company.setParentGroup(companyImportParameters.getParentGroup(errorInfo));
      } else if (colName.equalsIgnoreCase("Main Contact")) {
        AfricinvestEntity contact = accessRightsImportParameters.getContact(errorInfo);
        if (contact != null) {
          company.setContacts(Stream.of(contact).collect(Collectors.toSet()));
        }
      } else if (colName.equalsIgnoreCase("Tags")) {
        AfricinvestEntitySummary tag = companyImportParameters.getTag(cellValue);
        if (tag != null) {
          company.setTags(Stream.of(tag).collect(Collectors.toSet()));
        }
      } else if (colName.equalsIgnoreCase("Phone")) {
        company.setPhone(cellValue);
      } else if (colName.equalsIgnoreCase("Office in charge")) {
        company.setOffice(companyImportParameters.getOfficeInCharge(errorInfo));
      } else if (colName.equalsIgnoreCase("Business Description")) {
        company.setBusinessDescription(cellValue);
      } else if (keyDateParametersLabel.contains(colName)) {
        CompanyKeyDate companyKeyDate = companyImportParameters.getCompanyKeyDate(errorInfo, cell);
        company.getCompanyKeyDates().add(companyKeyDate);
      } else if (colName.equalsIgnoreCase("Website")) {
        company.setWebsite(cellValue);
      } else if (colName.equalsIgnoreCase("Legal form")) {
        company.setLegalForm(companyImportParameters.getLegalFom(errorInfo));
      } else if (colName.equalsIgnoreCase("E&S category")) {
        company.setEAndgCategory(companyImportParameters.getESCategory(errorInfo));
      } else if (colName.equalsIgnoreCase("Monitoring Category")) {
        company.setMonitoringCategory(companyImportParameters.getMonitoringCategory(errorInfo));
      } else if (colName.equalsIgnoreCase("Currency")) {
        company.setCurrency(companyImportParameters.getCurrency(errorInfo));
      } else if (colName.equalsIgnoreCase("Financials Currency")) {
        company.setFinancialsCurrency(companyImportParameters.getCurrency(errorInfo));
      } else if (colName.equalsIgnoreCase("key Stakeholders")) {
        company.setKeyStakeholders(cellValue);
      } else if (colName.equalsIgnoreCase("Indicative Shareholding")) {
        company.setShareholdingText(cellValue);
      } else if (colName.equalsIgnoreCase("Confidential")) {
        company.setConfidential(cellValue.equalsIgnoreCase("Yes"));
      }
    }
    customFieldImportParameters.setCustomFieldsValuesFromCell(colName, cell, customFieldValues, customFields, errorInfo);
  }

  private void setCompanyMainFinancials(Company company, String colName, Double cellNumberValue, ImportErrorInfo errorInfo, Cell cell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (colName.equalsIgnoreCase("Number of employees")) {
      company.setNumberOfEmployees(cellNumberValue != null ? cellNumberValue.longValue() : null);
    } else if (colName.equalsIgnoreCase("Turnover")) {
      company.setTurnover(cellNumberValue);
    } else if (colName.equalsIgnoreCase("Net income")) {
      company.setNetIncome(cellNumberValue);
    } else if (colName.equalsIgnoreCase("Total assets")) {
      company.setTotalAssets(cellNumberValue);
    } else if (colName.equalsIgnoreCase("As of date")) {
      company.setAsOfYear(companyImportParameters.getAsOfYear(errorInfo, cell));
    } else if (colName.equalsIgnoreCase("Ebitda")) {
      company.setEbitda(cellNumberValue);
    } else if (colName.equalsIgnoreCase("Equity")) {
      company.setEquity(cellNumberValue);
    }
  }

  public void setFullAddress(Address fullAddress, String colName, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (colName.equalsIgnoreCase("City")) {
      fullAddress.setCity(cellValue);
    } else if (colName.equalsIgnoreCase("Country")) {
      fullAddress.setCountry(companyImportParameters.getCountry(errorInfo));
    } else if (colName.equalsIgnoreCase("State")) {
      fullAddress.setState(cellValue);
    } else if (colName.equalsIgnoreCase("Zip code")) {
      fullAddress.setZip(cellValue);
    } else if (colName.equalsIgnoreCase("Address")) {
      fullAddress.setAddress(cellValue);
    }
  }

  private void setCompanySectors(ImportInfo importInfo, Company company, float sectorPercentage, List<GICSParticipation> sectors,
      String colName,
      ImportErrorInfo errorInfo, Row row)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (colName.startsWith("Sector")) {
      companyImportParameters.setSectors(errorInfo, sectors, sectorPercentage);
    } else if (colName.equalsIgnoreCase("Internal Sector")) {
      company.setAfricinvestSector(companyImportParameters.getInternalSector(errorInfo));
    } else if (colName.equalsIgnoreCase("Primary Sector")) {
      GICS primarySector = companyImportParameters.getPrimarySector(errorInfo);
      if (primarySector != null) {
        company.setCompanySector(Collections.singletonList(primarySector));
      }
    } else if (colName.equalsIgnoreCase("Secondary Sector")) {
      String primarySector = ImportUtils.getCellValue(row.getCell(importInfo.getCellNum() - 1));
      GICS secondarySector = companyImportParameters.getSecondarySector(errorInfo, primarySector);
      if (secondarySector != null) {
        company.setCompanyGroupIndustry(Collections.singletonList(secondarySector));
      }
    }
  }

  public void setCompanyOwners(Company company, String colName, ImportErrorInfo errorInfo)
      throws MandatoryFieldException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    if (colName.equalsIgnoreCase("Company Owner 1")) {
      AIUser aiUser1 = allGeneralImportParameters.getOwner(errorInfo);
      if (aiUser1 != null) {
        company.getCompanyOwners().add(aiUser1);
      }
    } else if (colName.equalsIgnoreCase("Company Owner 2")) {
      AIUser aiUser2 = allGeneralImportParameters.getOwner(errorInfo);
      if (aiUser2 != null) {
        if (company.getCompanyOwners().contains(aiUser2)) {
          errorInfo.setErrorType(ImportErrorType.DUPLICATED);
          errorHandler.handleError(errorInfo);
        }
        company.getCompanyOwners().add(aiUser2);
      }
    } else if (colName.equalsIgnoreCase("Company Owner 3")) {
      AIUser aiUser3 = allGeneralImportParameters.getOwner(errorInfo);
      if (aiUser3 != null) {
        if (company.getCompanyOwners().contains(aiUser3)) {
          errorInfo.setErrorType(ImportErrorType.DUPLICATED);
          errorHandler.handleError(errorInfo);
        }
        company.getCompanyOwners().add(aiUser3);
      }
    }
  }

  public void setCompanyType(ImportInfo importInfo, Company company, Row row, String cellValue, ImportErrorInfo errorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Cell categoryCell = row.getCell(importInfo.getCellNum() - 1);
    if (categoryCell != null && !Objects.equals(categoryCell.getStringCellValue(), "Deal")) {
      if (cellValue.trim().isEmpty()) {
        errorInfo.setErrorType(ImportErrorType.REQUIRED);
        errorHandler.handleError(errorInfo);
      } else {
        company.setType(companyImportParameters.getType(errorInfo, categoryCell));
      }
    }
  }

  private void setDealFieldFromCell(Sheet sheet, ImportInfo importInfo, Company company,
      DealAndWorkflow dealAndWorkFlow, DealSourceDto dealSource, List<String> requiredHeaders, InvestmentEntityDto investment)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, WorkflowDefinitionNotFoundException, AccessRightsException {
    Row row = sheet.getRow(importInfo.getRowNum());
    Cell cell = row.getCell(importInfo.getCellNum());
    String colName = sheet.getRow(1).getCell(importInfo.getCellNum()).getStringCellValue().trim()
        .replace(" (*)", "");
    String cellValue = ImportUtils.getCellValue(cell);
    Double cellNumberValue = ImportUtils.getNumericValue(cell);
    ImportErrorInfo errorInfo = ImportErrorInfo.builder()
        .importInfo(importInfo).colName(colName).cellValue(cellValue)
        .build();
    importParameters.checkRequiredFields(errorInfo, requiredHeaders);
    if (!cellValue.trim().isEmpty()) {
      if (colName.equalsIgnoreCase("Deal Type") || colName.equalsIgnoreCase("Investment Type")) {
        dealAndWorkFlow.getDeal()
            .setInvestmentType(companyImportParameters.getDealInvestementType(errorInfo));
      } else if (colName.equalsIgnoreCase("Fund in charge")) {
        investment.setInvestmentEntity(companyImportParameters.getDealFund(errorInfo));
      } else if (colName.equalsIgnoreCase("Deal Owner")) {
        AIUser dealOwner = allGeneralImportParameters.getOwner(errorInfo);
        if (dealOwner != null) {
          dealAndWorkFlow.getDeal().getDealOwners().add(aiUserMapper.aiUserToSimpleAIUserDto(dealOwner));
        }
      } else if (colName.equalsIgnoreCase("Workflow")) {
        dealAndWorkFlow.setWorkflow(companyImportParameters.getDealWorkflow(errorInfo));
      } else if (colName.equalsIgnoreCase("Ticket Size (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        investment.setInvestmentSize(doubleVal);
      } else if (colName.equalsIgnoreCase("Total Transaction Size (In FCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        investment.setInitialTicket(doubleVal);
      } else if (colName.equalsIgnoreCase("Ticket Size (In LCY)")) {
        Double doubleVal = importParams.getNumValue(errorInfo, ImportUtils.getNumericValue(cell));
        investment.setInvestmentSizeLcy(doubleVal);
      } else if (colName.equalsIgnoreCase("Source Name")) {
        Cell type = row.getCell(importInfo.getCellNum() - 1);
        if (type == null || type.getStringCellValue().trim().isEmpty()) {
          errorInfo.setErrorType(ImportErrorType.REQUIRED);
          errorInfo.setColName(errorInfo.getColName() + " type");
          errorHandler.handleError(errorInfo);
        } else {
          String typeValue = type.getStringCellValue().trim();
          AfricinvestEntityDto sourceName = accessRightsImportParameters.getUserContactCompany(errorInfo,
              typeValue);
          dealSource.setSource(sourceName);
        }
      } else if (colName.equalsIgnoreCase("Source Type")) {
        Cell type = row.getCell(importInfo.getCellNum() - 1);
        if (type == null || type.getStringCellValue().trim().isEmpty()) {
          errorInfo.setErrorType(ImportErrorType.REQUIRED);
          errorInfo.setColName(errorInfo.getColName() + " name");
          errorHandler.handleError(errorInfo);
        } else {
          Parameter sourceType = importParams.getParameter(ParameterTypeEnum.DEAL_SOURCE_TYPE, errorInfo);
          if (sourceType != null) {
            dealSource.setSourceType(parameterMapper.parameterToParameterDto(sourceType));
          }
        }
      } else if (colName.equalsIgnoreCase("Deal currency")) {
        Currency currency = companyImportParameters.getCurrency(errorInfo);
        if (currency != null) {
          dealAndWorkFlow.getDeal().setCurrency(currencyMapper.currencyToCurrencyDto(currency));
        }
      } else if (colName.equalsIgnoreCase("Auditors")) {
        company.setAuditors(accessRightsImportParameters.getContactCompany(errorInfo,
            row.getCell(importInfo.getCellNum() - 1)));
      }
    }
  }
}
