package com.africinvest.erp.service.impl.exportExcelCSV;

import static com.africinvest.utils.ExportUtils.getCustomFieldUniqueConstraintName;
import static com.africinvest.utils.ExportUtils.sort;

import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.FatcaStatusEnum;
import com.africinvest.erp.enumerations.InvestorTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.service.Parameter.IInvestorCashflowTypeService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.exportExcelCSV.ExportParamsRepoListService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.impl.Company.CompanyParameterServiceImpl;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.CellRange;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.ss.usermodel.DataValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DataValidationServiceImpl implements IDataValidationService {

  public static final int MIN_ROWS = 500;
  public static final String REGION_SUFFIX = " (r)";
  public static final String SUBREGION_SUFFIX = " (sr)";
  public static final List<String> InvestmentTypes = new ArrayList<>() {
    {
      add("Initial Investment");
      add("Cross Investment");
      add("Coinvestment");
    }
  };
  public static final List<String> ONHOLD_DEAD_STATUS = new ArrayList<>() {
    {
      add("on hold");
      add("dead");
    }
  };
  public static final List<String> APPROVAL = new ArrayList<>() {
    {
      add("oui");
      add("non");
    }
  };
  public static final List<String> APPROVAL_YN = new ArrayList<>() {
    {
      add("Yes");
      add("No");
    }
  };
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  public static final String specialCharRegex = "[^a-zA-Z0-9_]";
  private static final CalculationKey sectorsCalculationKey = CalculationKey.SECTORS_MODE;
  private final ParameterRepository parameterRepository;
  private final CurrencyRepository currencyRepository;
  private final CompanyRepository companyRepository;
  private final OfficeRepository officeRepository;
  private final CountryRepository countryRepository;
  private final SubRegionRepository subRegionRepository;
  private final RegionRepository regionRepository;
  private final FinancialTypeRepository financialTypeRepository;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepository;
  private final SubIndustryRepository subIndustryRepository;
  private final ITransitionWorkflowService transitionWorkflowService;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final IInvestorCashflowTypeService investorCashflowTypeService;
  private final CompanyParameterServiceImpl companyParameterService;
  @Lazy
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final IQuestConfigService questConfigService;
  private final CalculationKey headersCalculationKey = CalculationKey.COMPANY_DEAL_HEADERS_MODE;
  private final IFundCashFlowValuationImport fundCashFlowValuationImport;
  private final ExportParamsRepoListService exportParamsRepoListService;
  @Value("${application.client}")
  private String client;


  public Map<String, String> getCustomFieldsWithAddressList(ImportTypeEnum importType) {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    List<CustomFieldDto> customFields = templateGenerationService.getCustomFieldsByImportType(importType);
    Map<String, Integer> fieldNameOccurrences = new HashMap<>();
    for (CustomFieldDto customField : customFields) {
      if (customField.getFieldName() != null && (customField.getFieldType().equals(CustomFieldTypeEnum.search) || (
          customField.getOptions() != null && !customField.getOptions().isEmpty()))) {
        String fieldNameConstraint = getCustomFieldUniqueConstraintName(fieldNameOccurrences, customField.getFieldName());
        String fieldName = this.getFieldNameWithOccurences(fieldNameOccurrences, customField.getFieldName());
        paramsMap.put(fieldName, fieldNameConstraint);
      } else if (customField.getFieldType().equals(CustomFieldTypeEnum.checkbox)) {
        getCustomFieldUniqueConstraintName(fieldNameOccurrences, customField.getFieldName());
        String fieldName = this.getFieldNameWithOccurences(fieldNameOccurrences, customField.getFieldName());
        paramsMap.put(fieldName, "YesNo");
      }
    }
    return paramsMap;
  }

  public Map<String, List<String>> getCustomFieldsWithIndirectAddressList(ImportTypeEnum importType) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    return paramsMap;
  }


  private String getFieldNameWithOccurences(Map<String, Integer> fieldNameOccurrences, String fieldName) {
    int count = fieldNameOccurrences.get(fieldName);
    if (count > 1) {
      fieldName = fieldName + "~".repeat(count);
    }
    return fieldName;
  }


  public Map<String, String> getFundDropdownHeadersWithAddressList() {
    String regions = "countries";
    String user = "user";
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Fund Type", "fundType");
    paramsMap.put("Fund Status", "fundStatus");
    paramsMap.put("Currency", "currency");
    paramsMap.put("Region 1", regions);
    paramsMap.put("Region 2", regions);
    paramsMap.put("Region 3", regions);
    paramsMap.put("Fund Owner 1", user);
    paramsMap.put("Fund Owner 2", user);
    paramsMap.put("Fund Owner 3", user);
    paramsMap.put("Legal Form", "legalForm");
    paramsMap.put("Legal Representative Type", "userContact");
    paramsMap.put("Management Company", "company");
    return paramsMap;
  }

  public Map<String, List<String>> getFundDropdownHeadersWithIndirectAddressList() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Legal Representative(s)", List.of("Legal Representative Type"));
    return paramsMap;
  }


  public Map<String, String> getContactDropdownHeadersWithAddressList() {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    String user = "user";
    paramsMap.put("Job Title", "jobTitle");
    paramsMap.put("Pep", "YesNo");
    paramsMap.put("Have Reputation Issues", "YesNo");
    paramsMap.put("Fatca Status", "facta");
    paramsMap.put("Employed by", "company");
    paramsMap.put("Introduced by type", "userContact");
    paramsMap.put("Country", "countries");
    paramsMap.put("Contact owner 1", user);
    paramsMap.put("Contact owner 2", user);
    paramsMap.put("Contact owner 3", user);
    return paramsMap;
  }

  public Map<String, List<String>> getContactDropdownHeadersWithIndirectAddressList() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Introduced by", List.of("Introduced by type"));
    return paramsMap;
  }


  public Map<String, String> getCompanyDropdownHeadersWithAddressList(final String client) {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    //Company
    String sectors = "sectors";
    String user = "user";
    paramsMap.put("Category", "category");
    paramsMap.put("Company Owner 1", user);
    paramsMap.put("Company Owner 2", user);
    paramsMap.put("Company Owner 3", user);
    paramsMap.put("Main Contact", "contact");
    paramsMap.put("Parent Group", "company");
    paramsMap.put("Tags", "tags");
    if (questConfigService.isApplicableValue(
        sectorsCalculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      paramsMap.put("Primary Sector", "primarySectors");
    } else if (questConfigService.isApplicableValue(sectorsCalculationKey, CalculationMode.GICS_SECTOR)) {
      paramsMap.put("Sector 1", sectors);
      paramsMap.put("Sector 2", sectors);
      paramsMap.put("Sector 3", sectors);
      paramsMap.put("Internal Sector", "africinvestSectors");
    }
    paramsMap.put("Country", "countries");
    paramsMap.put("Office in charge", "officeInCharge");
    paramsMap.put("Legal form", "legalForm");
    paramsMap.put("E&S category", "esCategory");
    paramsMap.put("Monitoring Category", "monitoringCategory");
    paramsMap.put("Currency", "currency");
    paramsMap.put("Financials Currency", "currency");
    paramsMap.put("Auditors type", "AuditorsTypes");
    paramsMap.put("Confidential", "YesNo");
    // Deal
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      paramsMap.put("Deal Type", "investmentType");
      paramsMap.put("Fund in charge", "InvestmentEntity");
    } else {
      paramsMap.put("Investment Type", "investmentType");
      paramsMap.put("Investment Entity", "InvestmentEntity");
    }
    paramsMap.put("Deal Owner", "user");
    paramsMap.put("Source Name Type", "sourceNameType");
    paramsMap.put("Source Type", "sourceType");
    paramsMap.put("Deal currency", "currency");
    paramsMap.put("Workflow", "workflow");
    return paramsMap;
  }

  public Map<String, List<String>> getCompanyDropdownHeadersWithIndirectAddressList(final String client) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Type", List.of("Category"));
    paramsMap.put("Auditors",  List.of("Auditors type"));
    paramsMap.put("Source Name",  List.of("Source Name Type"));
    if (questConfigService.isApplicableValue(
        sectorsCalculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      paramsMap.put("Secondary Sector",  List.of("Primary Sector"));
    }
    return paramsMap;
  }

  public Map<String, String> getFundCashFlowDropdownHeadersWithAddressList() {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Fund Name", "funds");
    paramsMap.put("Transaction Nature", "transactionNature");
    paramsMap.put("Investment scope", "investmentScope");
    paramsMap.put("Calculation method", "calculationMethod");
    paramsMap.put("Stage", "stage");
    paramsMap.put("Exit Type", "exitType");
    paramsMap.put("Valuation Method", "valuationMethod");
    paramsMap.put("Currency", "currency");
    fundCashFlowValuationImport.getCashFlowFields().forEach(cashflowFields -> {
      if(cashflowFields.isActive() && !cashflowFields.isStaticField() && !cashflowFields.isPrincipalField())
      {
        if(CashflowFieldTypeEnum.RADIO.equals(cashflowFields.getFieldType()) ||
                CashflowFieldTypeEnum.SEARCH.equals(cashflowFields.getFieldType()) )
        {
          paramsMap.put(cashflowFields.getLabel(), cashflowFields.getLabel().replace(" ", "_"));
        }
      }

    });
    return paramsMap;
  }

  public Map<String, List<String>> getFundCashFlowDropdownHeadersWithIndirectAddressList() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Company", List.of( "Fund Name"));
    paramsMap.put("SubFund", List.of( "Fund Name"));
    paramsMap.put("Loan", List.of( "Company"));
    paramsMap.put("Instrument", List.of( "Company"));
    paramsMap.put("Committee", List.of( "Fund Name","Company"));

    fundCashFlowValuationImport.getCashFlowFields().forEach(cashflowFields -> {
      if(cashflowFields.isActive() && !cashflowFields.isStaticField()&& !cashflowFields.isPrincipalField())
      {
        if(CashflowFieldTypeEnum.CASHFLOW_LIST.equals(cashflowFields.getFieldType()) )
        {
          if(!cashflowFields.isDerivedValueFromTheSameInstrument())
          {
            paramsMap.put(cashflowFields.getLabel(),List.of( "Fund Name","Company"));
          }
          else
          {
            paramsMap.put(cashflowFields.getLabel(),List.of( "Instrument"));

          }

        }
      }

    });

    return paramsMap;
  }

  public Map<String, String> getCapitalCallDropdownHeadersWithAddressList() {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Fund Name", "fund");
    paramsMap.put("Investor Name", "investor");
    paramsMap.put("Type CashFlow", "cashFlowType");
    return paramsMap;
  }

  @Override
  public Map<String, String> getLoanDropdownHeadersWithAddressList(ImportTypeEnum importType) {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Currency", "currency");
    paramsMap.put("Type", "type");
    if (ImportTypeEnum.PORTFOLIO_LOAN.equals(importType)) {
      paramsMap.put("Lender", "lender");
    }
    if (ImportTypeEnum.INVESTOR_LOAN.equals(importType)) {
      paramsMap.put("Beneficiary", "beneficiary");
    }
    paramsMap.put("Spv", "spv");
    paramsMap.put("Capitalized Interest", "YesNo");
    paramsMap.put("Convertible Loan", "YesNo");
    paramsMap.put("Generate Cash Flow", "YesNo");
    paramsMap.put("Dates effect on interest repayment calculation", "YesNo");
    return paramsMap;
  }

  @Override
  public Map<String, List<String>> getLoanDropdownHeadersWithIndirectAddressList(ImportTypeEnum importType) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    if (ImportTypeEnum.INVESTOR_LOAN.equals(importType)) {
      paramsMap.put("Lender",  List.of("Beneficiary"));
    } else if (ImportTypeEnum.PORTFOLIO_LOAN.equals(importType)) {
      paramsMap.put("Beneficiary",  List.of("Lender"));
    }
    return paramsMap;
  }


  public Map<String, String> getInvestorDropdownHeadersWithAddressList() {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    String user = "user";
    paramsMap.put("Investor Type", "investorType");
    paramsMap.put("Target countries", "countries");
    paramsMap.put("Investor category", "investorCategory");
    paramsMap.put("Investor Owner 1", user);
    paramsMap.put("Investor Owner 2", user);
    paramsMap.put("Investor Owner 3", user);
    paramsMap.put("Investor", "investor");
    paramsMap.put("Placement agent Type", "placementAgent");
    paramsMap.put("Country", "countries");
    paramsMap.put("Active PE Investor", "YesNoNA");
    paramsMap.put("Impact Investor", "YesNoNA");
    paramsMap.put("Active Debt Investor/Provider", "YesNoNA");
    paramsMap.put("Africa Investor", "YesNoNA");
    paramsMap.put("Active VC Investor", "YesNoNA");
    paramsMap.put("Confidential", "YesNo");
    return paramsMap;
  }

  public Map<String, List<String>> getInvestorDropdownHeadersWithIndirectAddressList() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Investor Name", List.of( "Investor Type"));
    paramsMap.put("Placement agent", List.of( "Placement agent Type"));
    return paramsMap;
  }


  public Map<String, String> getDealDropdownHeadersWithAddressList(String client) {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    String user = "user";
    String sourceType = "sourceType";
    String sourceNameType = "sourceNameType";
    //Info
    paramsMap.put("Company", "company");
    paramsMap.put("Deal Type", "dealType");
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      paramsMap.put("Deal Type", "dealType");
    } else {
      paramsMap.put("Investment Type", "dealType");
    }
    paramsMap.put("Deal Owner 1", user);
    paramsMap.put("Deal Owner 2", user);
    paramsMap.put("Deal Owner 3", user);
    paramsMap.put("Workflow", "workflow");
    //Overview
    if (questConfigService.isApplicableValue(headersCalculationKey, CalculationMode.IANDP)) {
      paramsMap.put("Fund in charge", "fund");
      paramsMap.put("Fund in charge Co-Investment", "fund");
    } else {
      paramsMap.put("Investment Entity", "fund");
      paramsMap.put("Investment Entity Co-Investment", "fund");
    }
    paramsMap.put("Deal Temperature", "dealTemperature");
    paramsMap.put("Deal Sub Status", "subStatus");
//    paramsMap.put("Country", "countries");
    //Main Info
    paramsMap.put("Deal Currency", "currency");
    paramsMap.put("Office in charge", "officeInCharge");
    paramsMap.put("Range", "investmentRange");
    //Key Figures
    paramsMap.put("Financial Currency", "currency");
    //Valuation at entry
    paramsMap.put("Development Stage", "devStage");
    paramsMap.put("Source 1 Name Type", sourceNameType);
    paramsMap.put("Source 1 Type", sourceType);
    paramsMap.put("Source 2 Name Type", sourceNameType);
    paramsMap.put("Source 2 Type", sourceType);
    paramsMap.put("Seller", "company");
    paramsMap.put("Single or Multi country investment", "SM");
    paramsMap.put("SPV", "spv");
    paramsMap.put("Countries of Operation", "countries");
    //Deal Financial structure
    paramsMap.put("IC Approval", "YesNo");
    return paramsMap;
  }

  public Map<String, List<String>> getDealDropdownHeadersWithIndirectAddressList() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    //linking header to header
    paramsMap.put("Status", List.of( "Workflow"));
    paramsMap.put("Source 1 Name", List.of( "Source 1 Name Type"));
    paramsMap.put("Source 2 Name", List.of( "Source 2 Name Type"));
    return paramsMap;
  }

  public Map<String, List<String>> generateNoticeParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("DrawDist", Arrays.asList("Drawdown", "Distribution"));
    paramsMap.put("portionType",
        sort(investorCashflowTypeService.getInvestorCashflowTypes().stream().map(
            InvestorCashflowTypeDto::getCode).toList()));
    paramsMap.put("allocation",
        Arrays.asList("% of commitment", "% of drawn commitment", "% of remaining commitment",
            "Manually")); //AllocationTypeEnum
    paramsMap.put("numbers", Arrays.asList("1", "2", "3", "4", "5", "6", "7", "8", "9", "10"));
    paramsMap.put("company", sort(exportParamsRepoListService.getDealCompaniesShortNames()));
    return paramsMap;
  }

  public Map<String, String> getFundCashFlowgetTargetSuffixMap() {
    LinkedHashMap<String, String> paramsMap = new LinkedHashMap<>();
    paramsMap.put("Company", "_COMPANY");
    paramsMap.put("SubFund", "_SUBFUND");
    paramsMap.put("Loan", "_LOAN");
    paramsMap.put("Instrument", "_INSTRUMENT");
    paramsMap.put("Committee", "_COMMITTEE");

    fundCashFlowValuationImport.getCashFlowFields().forEach(cashflowFields -> {
      if(cashflowFields.isActive() && !cashflowFields.isStaticField()&& !cashflowFields.isPrincipalField())
      {
        if(CashflowFieldTypeEnum.CASHFLOW_LIST.equals(cashflowFields.getFieldType()) )
        {
          paramsMap.put(cashflowFields.getLabel(),"_"+cashflowFields.getLabel());
        }
      }

    });
    return paramsMap;
  }

  @Override
  public DataValidation generateExcelValidationByField(String field, HSSFRow row,
      int targetColumn) {
    DataValidation validation = null;
    List<String> options = new ArrayList<>();
    switch (field) {
      case "Investment type":
        options = InvestmentTypes;
        break;
      case "Status (*)":
        options.addAll(getLastUsedWorkflowStatusList());
        break;
      case "Currency":
        options = sort(currencyRepository.findActiveCurrencyNames());
        break;
      case "Source type":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.DEAL_SOURCE_TYPE);
        break;
      case "On Hold/Dead":
        options = ONHOLD_DEAD_STATUS;
        break;
      case "AfricInvest Sector", "Internal Sector":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.AFRICINVEST_SECTOR);
        break;
      case "Office in charge":
        options = sort(officeRepository.findAllActiveOfficeNames());
        break;
      case "Legal form":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.COMPANY_LEGAL_FORM);
        break;
      case "E&S category":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.ESG_CATEGORY);
        break;
      case "Monitoring Category":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.MONITORING_CATEGORY);
        break;
      case "country/region":
        options = generateCountryNames();
        break;
      case "confirmation letter from auditors":
        options = APPROVAL;
        break;
      case "Confidential":
        options = APPROVAL_YN;
        break;
      case "financial status":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.FINANCIAL_STATUS);
        break;
      case "financial type":
        options = financialTypeRepository.findAllActiveValues();
        break;
      case "investor type":
        options.addAll(Arrays.stream(InvestorTypeEnum.values()).map(Enum::toString).toList());
        break;
      case "transaction nature":
        options = sort(investementCashflowTypeRepository.findAllActiveCodes());
        break;
      case "exit type":
        options = parameterRepository.findParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.EXIT_TYPE);
        break;
      case "Fatca Status":
        Arrays.stream(FatcaStatusEnum.values()).map(Enum::toString).map(this::formatParameter).forEach(options::add);
        break;
      case "Sector":
        options = sort(subIndustryRepository.findAllActiveIndustryNames());
        break;
      case "Countries of Operations":
        options = sort(countryRepository.findAllNames());
        break;
      default:
        break;
    }
    validation = ExportUtils.formatDropDownList(row, options,
        new CellRange(1, MIN_ROWS, targetColumn, targetColumn));
    return validation;
  }

  public List<String> getLastUsedWorkflowStatusList() {
    List<String> statusList = new ArrayList<>();
    WorkflowDefinitionDto workflowDefinitionDto = null;
    try {
      workflowDefinitionDto = transitionWorkflowService.getLastWorkflowDefinition();
    } catch (WorkflowDefinitionNotFoundException e) {
      logger.error("An error occurred", e);
    }
    WorkflowDefinition lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(
        workflowDefinitionDto);
    List<Status> statuses = lastWorkflowDefinition.getStatusGroup().getStatus();
    for (Status status : statuses) {
      statusList.add(status.getLabel());
    }
    return statusList;
  }

  public List<String> generateCountryNames() {
    List<String> countries = new ArrayList<>();
    countries.addAll(sort(countryRepository.findAllNames()));
    for (String subRegion : subRegionRepository.findAllNames()) {
      countries.add(subRegion + SUBREGION_SUFFIX);
    }
    for (String region : regionRepository.findAllNames()) {
      countries.add(region + REGION_SUFFIX);
    }
    java.util.Collections.sort(countries);
    return countries;
  }


  private String formatParameter(String parameter) {
    String res = null;
    String[] words = parameter.split("_");
    for (String word : words) {
      String lowerCaseWord = word.toLowerCase();
      word = lowerCaseWord.substring(0, 1).toUpperCase() + lowerCaseWord.substring(1);
    }
    res = StringUtils.join(words, " ");
    return res;
  }

  public List<String> generateCompanyNames() {
    List<String> companies = new ArrayList<>();
    companies.addAll(sort(companyRepository.findAllShortNames()));
    java.util.Collections.sort(companies);
    return companies;
  }

  @Override
  public List<TemplateHeader> getTemplateHeaders(ImportTypeEnum importTypeEnum) {
    List<TemplateHeader> headers;
    switch (importTypeEnum) {
      case CONTACT -> headers = new ArrayList<>(TemplateExportHeaderUtils.getContactHeaders());
      case FUND -> headers = new ArrayList<>(TemplateExportHeaderUtils.getFundHeaders());
      case COMPANY ->
          headers = new ArrayList<>(TemplateExportHeaderUtils.getCompanyHeaders(client, companyParameterService.getCompanyKeyDate()));
      case FUNDCASHFLOW, VALUATION ->
          headers = new ArrayList<>(TemplateExportHeaderUtils.getCashFlowsHeaders(fundCashFlowValuationImport.getCashFlowFields()));
      case CAPITALCALL -> headers = new ArrayList<>(TemplateExportHeaderUtils.getCapitalCallsHeaders());
      case PORTFOLIO_LOAN -> headers = new ArrayList<>(TemplateExportHeaderUtils.getLoansInfoHeaders(ImportTypeEnum.PORTFOLIO_LOAN));
      case INVESTOR_LOAN -> headers = new ArrayList<>(TemplateExportHeaderUtils.getLoansInfoHeaders(ImportTypeEnum.INVESTOR_LOAN));
      case INVESTOR -> headers = new ArrayList<>(TemplateExportHeaderUtils.getInvestorHeaders());
      default -> headers = new ArrayList<>();
    }
    headers.addAll(templateGenerationService.getCustomFieldsHeadersByType(importTypeEnum));
    return headers;
  }

  @Override
  public Map<String, String> getDropdownHeadersWithAddressList(ImportTypeEnum importTypeEnum,
      String client) {
    LinkedHashMap<String, String> paramsMap;
    switch (importTypeEnum) {
      case CONTACT -> paramsMap = new LinkedHashMap<>(this.getContactDropdownHeadersWithAddressList());
      case FUND -> paramsMap = new LinkedHashMap<>(this.getFundDropdownHeadersWithAddressList());
      case COMPANY -> paramsMap = new LinkedHashMap<>(this.getCompanyDropdownHeadersWithAddressList(client));
      case FUNDCASHFLOW, VALUATION -> paramsMap = new LinkedHashMap<>(this.getFundCashFlowDropdownHeadersWithAddressList());
      case CAPITALCALL -> paramsMap = new LinkedHashMap<>(this.getCapitalCallDropdownHeadersWithAddressList());
      case PORTFOLIO_LOAN -> paramsMap = new LinkedHashMap<>(this.getLoanDropdownHeadersWithAddressList(ImportTypeEnum.PORTFOLIO_LOAN));
      case INVESTOR_LOAN -> paramsMap = new LinkedHashMap<>(this.getLoanDropdownHeadersWithAddressList(ImportTypeEnum.INVESTOR_LOAN));
      case INVESTOR -> paramsMap = new LinkedHashMap<>(this.getInvestorDropdownHeadersWithAddressList());
      case DEAL -> paramsMap = new LinkedHashMap<>(this.getDealDropdownHeadersWithAddressList(client));
      default -> paramsMap = new LinkedHashMap<>();
    }
    List<String> standardHeaders = getStandardHeaders(importTypeEnum, client);

    this.getCustomFieldsWithAddressList(importTypeEnum).entrySet().stream()
            .filter(e -> !standardHeaders.contains(e.getKey().replace("~", "")))
            .forEach(e -> paramsMap.put(e.getKey(), e.getValue()));
    return paramsMap;
  }

  @Override
  public Map<String, List<String>> getDropdownHeadersWithIndirectAddressList(
      ImportTypeEnum importTypeEnum, String client) {
    LinkedHashMap<String, List<String>> paramsMap;
    switch (importTypeEnum) {
      case CONTACT -> paramsMap = new LinkedHashMap<>(this.getContactDropdownHeadersWithIndirectAddressList());
      case FUND -> paramsMap = new LinkedHashMap<>(this.getFundDropdownHeadersWithIndirectAddressList());
      case COMPANY -> paramsMap = new LinkedHashMap<>(this.getCompanyDropdownHeadersWithIndirectAddressList(client));
      case FUNDCASHFLOW, VALUATION -> paramsMap = new LinkedHashMap<>(this.getFundCashFlowDropdownHeadersWithIndirectAddressList());
      case INVESTOR -> paramsMap = new LinkedHashMap<>(this.getInvestorDropdownHeadersWithIndirectAddressList());
      case DEAL -> paramsMap = new LinkedHashMap<>(this.getDealDropdownHeadersWithIndirectAddressList());
      case PORTFOLIO_LOAN ->
          paramsMap = new LinkedHashMap<>(this.getLoanDropdownHeadersWithIndirectAddressList(ImportTypeEnum.PORTFOLIO_LOAN));
      case INVESTOR_LOAN ->
          paramsMap = new LinkedHashMap<>(this.getLoanDropdownHeadersWithIndirectAddressList(ImportTypeEnum.INVESTOR_LOAN));
      default -> paramsMap = new LinkedHashMap<>();
    }
    List<String> standardHeaders = getStandardHeaders(importTypeEnum, client);

    this.getCustomFieldsWithIndirectAddressList(importTypeEnum).entrySet().stream()
            .filter(e -> !standardHeaders.contains(e.getKey().replace("~", "")))
            .forEach(e -> paramsMap.put(e.getKey(), e.getValue()));
    return paramsMap;
  }

  @Override
  public List<String> getStandardHeaders(ImportTypeEnum importTypeEnum, String client) {
    List<TemplateHeader> headers = new ArrayList<>();

    switch (importTypeEnum) {
      case CONTACT -> headers.addAll(TemplateExportHeaderUtils.getContactHeaders());
      case FUND -> headers.addAll(TemplateExportHeaderUtils.getFundHeaders());
      case COMPANY -> {
        headers.addAll(TemplateExportHeaderUtils.getCompanyHeaders(
                client,
                companyParameterService.getCompanyKeyDate()
        ));
        headers.addAll(TemplateExportHeaderUtils.getCompanyDealHeaders(client));
      }
      case FUNDCASHFLOW, VALUATION -> headers.addAll(TemplateExportHeaderUtils.getCashFlowsHeaders(
              fundCashFlowValuationImport.getCashFlowFields()
      ));
      case CAPITALCALL -> headers.addAll(TemplateExportHeaderUtils.getCapitalCallsHeaders());
      case PORTFOLIO_LOAN -> headers.addAll(TemplateExportHeaderUtils.getLoansInfoHeaders(
              ImportTypeEnum.PORTFOLIO_LOAN
      ));
      case INVESTOR_LOAN -> headers.addAll(TemplateExportHeaderUtils.getLoansInfoHeaders(
              ImportTypeEnum.INVESTOR_LOAN
      ));
      case INVESTOR -> headers.addAll(TemplateExportHeaderUtils.getInvestorHeaders());
      case DEAL -> {
        headers.addAll(TemplateExportHeaderUtils.getDealInfoHeaders(client));
        headers.addAll(TemplateExportHeaderUtils.getDealOverviewHeaders(client));
        headers.addAll(TemplateExportHeaderUtils.getDealMainInfoHeaders(client));
        headers.addAll(TemplateExportHeaderUtils.getOtherDealInfoHeaders(client, Collections.emptyList()));
      }
      default -> {
        // no standard headers for this import type
      }
    }
    return TemplateExportHeaderUtils.getHeaders(headers)
            .stream()
            .distinct()
            .toList();
  }

  @Override
  public Map<String, String> getTargetSuffixMap(
          ImportTypeEnum importTypeEnum) {
    LinkedHashMap<String, String> paramsMap;
    switch (importTypeEnum) {
      case FUNDCASHFLOW, VALUATION -> paramsMap = new LinkedHashMap<>(this.getFundCashFlowgetTargetSuffixMap());
      default -> paramsMap = new LinkedHashMap<>();
    }
    return paramsMap;
  }
}
