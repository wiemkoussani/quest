package com.africinvest.erp.service.impl.exportExcelCSV;

import static com.africinvest.utils.ExportUtils.getCustomFieldUniqueConstraintName;
import static com.africinvest.utils.ExportUtils.sort;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.StatusGroup;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.FieldOptionDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.exportExcelCSV.ExportParamsRepoListService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.impl.position.FieldValueHandlerService;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import com.africinvest.erp.service.questConfig.IQuestConfigService;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExportParametersServiceImpl implements IExportParametersService {

  public static final String specialCharRegex = "[^a-zA-Z0-9_]";
  private final IParameterTypesService parameterTypesService;
  private final TagRepository tagRepository;
  private final InvestorCashflowTypeRepository investorCashflowTypeRepository;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepository;
  private final SubIndustryRepository subIndustryRepository;
  private final IWorkflowService workflowService;
  private final SectorRepository sectorRepository;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final WorkflowDefinitionRepository workflowDefinitionRepository;
  private final FundStatusParameterRepository fundStatusParameterRepository;
  private final ParameterMapper parameterMapper;
  @Lazy
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final ExportParamsRepoListService exportParamsRepoListService;
  private final IQuestConfigService questConfigService;
  private final IFundCashFlowValuationImport fundCashFlowValuationImport;
  private final CalculationKey calculationKey = CalculationKey.SECTORS_MODE;
  private final FieldValueHandlerService fieldValueHandlerService;



  public Map<String, List<String>> generateCustomFieldsParamsMapByType(ImportTypeEnum importType) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    List<CustomFieldDto> customFields = templateGenerationService.getCustomFieldsByImportType(importType);
    Map<String, Integer> fieldNameOccurrences = new HashMap<>();
    for (CustomFieldDto customField : customFields) {
      if (customField.getOptions() != null && !customField.getOptions().isEmpty() && customField.getFieldName() != null) {
        String fieldNameConstraint = getCustomFieldUniqueConstraintName(fieldNameOccurrences, customField.getFieldName());
        paramsMap.put(fieldNameConstraint, customField.getOptions().stream().map(FieldOptionDto::getOptionName).toList());
      } else if (customField.getFieldType().equals(CustomFieldTypeEnum.search)) {
        String fieldNameConstraint = getCustomFieldUniqueConstraintName(fieldNameOccurrences, customField.getFieldName());
        List<String> searchList = new ArrayList<>();
        customField.getRelatedTo().forEach(searchableEntityEnum -> {
          switch (searchableEntityEnum) {
            case INVESTOR:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.INVESTOR));
              break;
            case COMPANY:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.COMPANY));
              break;
            case CONTACT:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.CONTACT));
              break;
            case USER:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.USER));
              break;
            case FUND:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.FUND));
              break;
            case FUNDRAISING:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.FUNDRAISING));
              break;
            case SPV:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.SPV));
              break;
            case TAG:
              searchList.addAll(exportParamsRepoListService.getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType.TAG));
              break;
            default:
              break;
          }
        });
        paramsMap.put(fieldNameConstraint, searchList);
      } else if (customField.getFieldType().equals(CustomFieldTypeEnum.checkbox)) {
        paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
      }
    }
    return paramsMap;
  }

  public Map<String, List<String>> generateContactParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    paramsMap.put("userContact", Arrays.asList("user", "contact"));
    paramsMap.put("facta", Arrays.asList("US", "NON US", "MAY BE US"));
    paramsMap.put("company", exportParamsRepoListService.getCompaniesShortNames());
    paramsMap.put("user", exportParamsRepoListService.getUserNames());
    paramsMap.put("contact", exportParamsRepoListService.getContactNames());
    paramsMap.put("countries", exportParamsRepoListService.getCountryNames());
    paramsMap.put("jobTitle",
        sort(parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_JOB).stream().map(ParameterDto::getValue).toList()));
    return paramsMap;
  }

  public LinkedHashMap<String, List<String>> generateFundParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("userContact", Arrays.asList("user", "contact"));
    paramsMap.put("investor", exportParamsRepoListService.getInvestorShortNames());
    paramsMap.put("company", exportParamsRepoListService.getCompaniesShortNames());
    paramsMap.put("user", exportParamsRepoListService.getUserNames());
    paramsMap.put("contact", exportParamsRepoListService.getContactNames());
    paramsMap.put("countries", exportParamsRepoListService.getCountryNames());
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("legalForm",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.LEGAL_FORM).stream().map(ParameterDto::getValue).toList());
    paramsMap.put("fundStatus", fundStatusParameterRepository.findAll().stream().map(FundStatusParameter::getValue).toList());
    paramsMap.put("fundType",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_TYPE).stream().map(ParameterDto::getValue).toList());
    return paramsMap;
  }

  public LinkedHashMap<String, List<String>> generateCompanyParamsMapByType(final String client) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    // Company
    paramsMap.put("AuditorsTypes", Arrays.asList("contact", "company"));
    paramsMap.put("category", Arrays.asList("Deal", "Other", "Investor"));
    paramsMap.put("Deal",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_COMPANY_TYPE).stream().map(ParameterDto::getValue).toList());
    paramsMap.put("Other",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE).stream().map(ParameterDto::getValue).toList());
    paramsMap.put("Investor",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY).stream().map(ParameterDto::getValue).toList());
    paramsMap.put("company", exportParamsRepoListService.getCompaniesShortNames());
    paramsMap.put("companyOther", exportParamsRepoListService.getCompaniesShortNamesByCategoryOther());
    paramsMap.put("contact", exportParamsRepoListService.getContactNames());
    paramsMap.put("user", exportParamsRepoListService.getUserNames());
    if (questConfigService.isApplicableValue(
        calculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      paramsMap.put("primarySectors", exportParamsRepoListService.getSectorNames());
      for (String sectorName : exportParamsRepoListService.getSectorNames()) {
        if (sectorName != null) {
          List<Sector> sectors = sectorRepository.findByNameAndActiveTrue(sectorName);
          if (!sectors.isEmpty()) {
            List<String> secondarySectors = new ArrayList<>();
            sectors.get(0).getGroupIdustries().forEach(groupIndustry -> secondarySectors.add(groupIndustry.getName()));
            paramsMap.put(sectorName.replaceAll(specialCharRegex, ""), sort(secondarySectors));
            // remove (&, ,-,/,*,',') from indirect cell reference due to rangeName not accepting special characters
          }
        }
      }
    } else if (questConfigService.isApplicableValue(calculationKey, CalculationMode.GICS_SECTOR)) {
      paramsMap.put("sectors", sort(subIndustryRepository.findAllActiveIndustryNames()));
      paramsMap.put("africinvestSectors",
          exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.AFRICINVEST_SECTOR));
    }
    paramsMap.put("countries", exportParamsRepoListService.getCountryNames());
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("officeInCharge", exportParamsRepoListService.getAllActiveOfficeNames());
    paramsMap.put("legalForm", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.COMPANY_LEGAL_FORM));
    paramsMap.put("esCategory", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.ESG_CATEGORY));
    paramsMap.put("monitoringCategory",
        exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.MONITORING_CATEGORY));
    paramsMap.put("tags", tagRepository.findByWordSearch("#").stream().map(Tag::getValue).toList());
    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    // Deal
    paramsMap.put("investmentType", investmentTypeParameterRepository.findByActiveTrueOrderBySortRankAsc().stream()
        .filter(i -> i.getInvestmentType().equals(DealTypeEnum.INITIALINV)).map(InvestmentTypeParameter::getValue).toList());
    paramsMap.put("InvestmentEntity", exportParamsRepoListService.getFundShortNames());
    paramsMap.put("sourceType", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    paramsMap.put("sourceNameType", Arrays.asList("user", "contact", "companyOther"));
    paramsMap.put("workflow", sort(workflowService.getAllCustomWorkflow().stream().map(CustomWorkflowDto::getName).toList()));
    return paramsMap;
  }

  public LinkedHashMap<String, List<String>> generateFundCashFlowOrValuationParamsMapByType(ImportTypeEnum importTypeEnum) {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    List<Deal> deals=new ArrayList<>();
    Map<String, List<String>> fundCompaniesMap;
    Map<String, List<String>> fundSubFundsMap;
    Map<String, List<String>> dealCommittiees;
    Map<String, List<String>> companyInstruments;
    Map<String, List<FundCashflow>> dealCashflows;
    Map<String, List<FundCashflow>> instrumentCashflows;


    if (importTypeEnum.equals(ImportTypeEnum.FUNDCASHFLOW)) {
      paramsMap.put("transactionNature", sort(investementCashflowTypeRepository.findAllActiveCodes()));
      deals=exportParamsRepoListService.getDealsRelatedToCashflowOrValuation(true);

    } else if (importTypeEnum.equals(ImportTypeEnum.VALUATION)) {
      deals=exportParamsRepoListService.getDealsRelatedToCashflowOrValuation(false);
      paramsMap.put("transactionNature", sort(investementCashflowTypeRepository.findAllCodeByActiveAndType(CashflowTypeEnum.VALUATION)));
    }
    fundCompaniesMap = exportParamsRepoListService.generateFundCompaniesRelatedToCashflowOrValuation(deals);
    fundSubFundsMap = exportParamsRepoListService.generateFundSubFundsRelatedToCashflowOrValuation(deals);
    dealCommittiees= exportParamsRepoListService.generateDealCommittieesRelatedToCashflowOrValuation(deals);
    companyInstruments=exportParamsRepoListService.generateCompanyInstrumentsRelatedToCashflowOrValuation(deals);
    dealCashflows= exportParamsRepoListService.generateDealCashflowsRelatedToCashflowOrValuation(deals);
    instrumentCashflows= exportParamsRepoListService.generateInstrumentCashflowsRelatedToCashflowOrValuation(deals);



    paramsMap.put("funds", fundCompaniesMap.keySet().stream().toList());
    paramsMap.put("exitType", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.EXIT_TYPE));
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("valuationMethod", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.VALUATION_METHOD));
    paramsMap.put("stage", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.CASHFLOW_STAGE));
    paramsMap.put("investmentScope",List.of("Catalogue","Hors Catalogue","Libre"));
    paramsMap.put("calculationMethod",List.of("Average Acquisition Method","Share Price – Acquisition Price Method"));

    for (Entry<String, List<String>> fund : fundCompaniesMap.entrySet()) {
      paramsMap.put(fund.getKey().replaceAll(specialCharRegex, "")+"_COMPANY", sort(fund.getValue()));
    }
    for (Entry<String, List<String>> fund : fundSubFundsMap.entrySet()) {
      paramsMap.put(fund.getKey().replaceAll(specialCharRegex, "")+"_SUBFUND" , sort(fund.getValue()));

    }
    for (Entry<String, List<String>> company : exportParamsRepoListService.generateCompanyLoans(
        fundCompaniesMap.values()).entrySet()) {
      paramsMap.put(company.getKey().replaceAll(specialCharRegex, "")+"_LOAN", sort(company.getValue()));
    }
    for (Entry<String, List<String>> company : companyInstruments.entrySet()) {
      paramsMap.put(company.getKey().replaceAll(specialCharRegex, "")+"_INSTRUMENT", sort(company.getValue()));
    }
    for (Entry<String, List<String>> dealCommittiee : dealCommittiees.entrySet()) {
      paramsMap.put(dealCommittiee.getKey().replaceAll(specialCharRegex, "")+"_COMMITTEE", sort(dealCommittiee.getValue()));
    }

    List<CashflowFields> cashflowFieldsList=fundCashFlowValuationImport.getCashFlowFields();
    Map<String, CashflowFields> cashflowFieldsMap= new HashMap<>();
    cashflowFieldsList.forEach(cashflowFields ->
            cashflowFieldsMap.put(cashflowFields.getLabelKey(),cashflowFields));
    cashflowFieldsList.forEach(cashflowFields -> {
      if(cashflowFields.isActive() && !cashflowFields.isStaticField()&& !cashflowFields.isPrincipalField() && cashflowFields.isVisible())
      {
        if(CashflowFieldTypeEnum.RADIO.equals(cashflowFields.getFieldType()) ||
                CashflowFieldTypeEnum.SEARCH.equals(cashflowFields.getFieldType()))
        {
          paramsMap.put(cashflowFields.getLabel().replaceAll(specialCharRegex, ""),cashflowFields.getOptions().stream().map(CashflowFieldOption::getOptionName).toList());
        }
        else if(CashflowFieldTypeEnum.CASHFLOW_LIST.equals(cashflowFields.getFieldType()) )
        {
          if(!cashflowFields.isDerivedValueFromTheSameInstrument())
          {
            for (Entry<String, List<FundCashflow>> dealCashflow : dealCashflows.entrySet()) {
              List<String>dealCashflowValues=dealCashflow.getValue().stream()
                      .filter(fundCashflow ->
                              fundCashflow.getTransactionNature()!=null && cashflowFields.getTransactionTypeFilter()!=null &&
                                      fundCashflow.getTransactionNature().getCode().equals(cashflowFields.getTransactionTypeFilter().getCode()))
                      .map(fundCashflow -> String.valueOf(fieldValueHandlerService.getCashflowDisplayLabel(cashflowFields.getDisplayLabel(),fundCashflow,cashflowFieldsMap))).toList();
              paramsMap.put(dealCashflow.getKey().replaceAll(specialCharRegex, "")+"_"+cashflowFields.getLabel().replaceAll(specialCharRegex, ""), sort(dealCashflowValues));
            }

          }
          else
          {
            for (Entry<String, List<FundCashflow>> instrumentCashflow : instrumentCashflows.entrySet()) {
              List<String>instrumentCashflowValues=instrumentCashflow.getValue().stream()
                      .filter(fundCashflow ->
                              fundCashflow.getTransactionNature()!=null && cashflowFields.getTransactionTypeFilter()!=null &&
                                      fundCashflow.getTransactionNature().getCode().equals(cashflowFields.getTransactionTypeFilter().getCode()))
                      .map(fundCashflow -> String.valueOf(fieldValueHandlerService.getCashflowDisplayLabel(cashflowFields.getDisplayLabel(),fundCashflow,cashflowFieldsMap))).toList();
              paramsMap.put(instrumentCashflow.getKey().replaceAll(specialCharRegex, "")+"_"+cashflowFields.getLabel().replaceAll(specialCharRegex, ""), sort(instrumentCashflowValues));
            }
          }


        }

      }

    });
    return paramsMap;
  }




  public LinkedHashMap<String, List<String>> generateCapitalCallParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("investor", exportParamsRepoListService.getInvestorShortNames());
    paramsMap.put("cashFlowType", sort(investorCashflowTypeRepository.findCodesByActiveTrue()));
    paramsMap.put("fund", this.filterGlobalFundFromDealFunds(exportParamsRepoListService.getFundShortNamesRelatedToCapitallCall()));
    return paramsMap;
  }

  public Map<String, List<String>> generatePortfolioLoanParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    Map<String, List<String>> fundCompaniesMap = exportParamsRepoListService.generateFundCompaniesRelatedToPortfolioLoan();

    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("type", Arrays.asList("Linear", "Constant", "Bullet"));
    paramsMap.put("spv", exportParamsRepoListService.getSpvNames());
    paramsMap.put("lender", fundCompaniesMap.keySet().stream().toList());

    for (Entry<String, List<String>> fund : fundCompaniesMap.entrySet()) {
      paramsMap.put(fund.getKey().replaceAll(specialCharRegex, ""), sort(fund.getValue()));
    }
    for (Entry<String, List<String>> company : exportParamsRepoListService.generateCompanyLoans(
        fundCompaniesMap.values()).entrySet()) {
      paramsMap.put(company.getKey().replaceAll(specialCharRegex, ""), sort(company.getValue()));
    }
    return paramsMap;
  }

  public Map<String, List<String>> generateInvestorLoanParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    Map<String, List<String>> fundInvestorsMap = exportParamsRepoListService.generateFundInvestorsRelatedToInvestorLoan();

    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("type", Arrays.asList("Linear", "Constant", "Bullet"));
    paramsMap.put("spv", exportParamsRepoListService.getSpvNames());
    paramsMap.put("beneficiary", fundInvestorsMap.keySet().stream().toList());

    for (Entry<String, List<String>> fund : fundInvestorsMap.entrySet()) {
      paramsMap.put(fund.getKey().replaceAll(specialCharRegex, ""), sort(fund.getValue()));
    }
    for (Entry<String, List<String>> company : exportParamsRepoListService.generateCompanyLoans(
        fundInvestorsMap.values()).entrySet()) {
      paramsMap.put(company.getKey().replaceAll(specialCharRegex, ""), sort(company.getValue()));
    }
    return paramsMap;
  }

  private List<String> filterGlobalFundFromDealFunds(List<String> funds) {
    return funds.stream().filter(fund -> !fund.equals("Global Fund")).toList();
  }

  public Map<String, List<String>> generateInvestorParamsMapByType() {
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    paramsMap.put("YesNoNA", Arrays.asList("Yes", "No", "N/A"));
    paramsMap.put("investorCategory",
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY).stream().map(ParameterDto::getValue).toList());
    paramsMap.put("user", exportParamsRepoListService.getUserNames());
    paramsMap.put("investor", Arrays.asList("DFI", "Public", "Private"));
    paramsMap.put("investorType", Arrays.asList("contact", "company"));
    paramsMap.put("placementAgent", Arrays.asList("contact", "otherCompany"));
    paramsMap.put("contact", exportParamsRepoListService.getContactNames());
    paramsMap.put("company", exportParamsRepoListService.getCompaniesShortNamesByCategoryInvestor());
    paramsMap.put("otherCompany", exportParamsRepoListService.getCompaniesShortNamesByCategoryOther());
    paramsMap.put("countries", exportParamsRepoListService.getCountryNames());
    return paramsMap;
  }

  public Map<String, List<String>> generateDealParamsMapByType() {
    List<String> investmentTypes = investmentTypeParameterRepository.findByActiveTrueOrderBySortRankAsc().stream()
        .map(type -> parameterMapper.investmentTypeParameterToInvestmentTypeDto(type).getValue()).toList();
    List<CustomWorkflowDto> workflows = workflowService.getAllCustomWorkflow();
    LinkedHashMap<String, List<String>> paramsMap = new LinkedHashMap<>();
    paramsMap.put("YesNo", Arrays.asList("Yes", "No"));
    paramsMap.put("SM", Arrays.asList("Single", "Multi"));
    paramsMap.put("user", exportParamsRepoListService.getUserNames());
    paramsMap.put("contact", exportParamsRepoListService.getContactNames());
    paramsMap.put("company", exportParamsRepoListService.getCompaniesShortNamesByCategoryNotInvestor());
    paramsMap.put("companyOther", exportParamsRepoListService.getCompaniesShortNamesByCategoryOther());
    paramsMap.put("countries", exportParamsRepoListService.getCountryNames());
    paramsMap.put("fund", this.filterGlobalFundFromDealFunds(exportParamsRepoListService.getFundShortNames()));
    paramsMap.put("officeInCharge", exportParamsRepoListService.getAllActiveOfficeNames());
    paramsMap.put("dealType", sort(investmentTypes));
    paramsMap.put("sourceType", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    paramsMap.put("subStatus", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.DEAL_SUB_STATUS));
    paramsMap.put("devStage", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.OPERATION_TYPE));
    paramsMap.put("dealTemperature", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.HOT_DEAL));
    paramsMap.put("investmentRange", exportParamsRepoListService.getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum.INVESTMENT_RANGE));
    paramsMap.put("sourceNameType", Arrays.asList("user", "contact", "companyOther"));
    paramsMap.put("currency", exportParamsRepoListService.getCurrencyNames());
    paramsMap.put("spv", exportParamsRepoListService.getSpvNames());
    paramsMap.put("workflow", sort(workflows.stream().map(CustomWorkflowDto::getName).toList()));
    for (CustomWorkflowDto workflow : workflows) {
      WorkflowDefinition lastWorkflowDef = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
          workflow.getId());
      StatusGroup statusGroup = lastWorkflowDef != null ? lastWorkflowDef.getStatusGroup() : null;
      List<Status> enabledStatus = statusGroup != null ? statusGroup.getStatus() : new ArrayList<>();
      paramsMap.put(workflow.getName().replaceAll(specialCharRegex, ""), enabledStatus.stream().map(Status::getLabel).toList());
    }
    return paramsMap;
  }

  public Map<String, List<String>> generateParamsMapByType(ImportTypeEnum importTypeEnum, String client) {
    LinkedHashMap<String, List<String>> paramsMap;
    switch (importTypeEnum) {
      case CONTACT -> paramsMap = new LinkedHashMap<>(this.generateContactParamsMapByType());
      case FUND -> paramsMap = new LinkedHashMap<>(this.generateFundParamsMapByType());
      case COMPANY -> paramsMap = new LinkedHashMap<>(this.generateCompanyParamsMapByType(client));
      case FUNDCASHFLOW, VALUATION -> paramsMap = new LinkedHashMap<>(this.generateFundCashFlowOrValuationParamsMapByType(importTypeEnum));
      case CAPITALCALL -> paramsMap = new LinkedHashMap<>(this.generateCapitalCallParamsMapByType());
      case PORTFOLIO_LOAN -> paramsMap = new LinkedHashMap<>(this.generatePortfolioLoanParamsMapByType());
      case INVESTOR_LOAN -> paramsMap = new LinkedHashMap<>(this.generateInvestorLoanParamsMapByType());
      case INVESTOR -> paramsMap = new LinkedHashMap<>(this.generateInvestorParamsMapByType());
      case DEAL -> paramsMap = new LinkedHashMap<>(this.generateDealParamsMapByType());
      default -> paramsMap = new LinkedHashMap<>();
    }
    paramsMap.putAll(this.generateCustomFieldsParamsMapByType(importTypeEnum));
    return paramsMap;
  }

}
