package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CurrencyEnum;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.impl.position.FieldValueHandlerService;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import com.africinvest.utils.DateUtileService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class FundCashFlowImportParameters {

  private final InvestementCashflowTypeRepository investementCashflowTypeRepository;
  private final CashflowParametersConfigurationRepository cashflowParametersConfigurationRepository;
  private final ImportCheckDataService importCheckDataservice;
  private final ParameterRepository parameterRepository;
  private final IDynamicErrorHandling errorHandler;
  private final LoanRepository loanRepository;
  private final IFundCashflowService fundCashflowService;
  private final AccessRightsImportParameters accessRightsImportParameters;
  private final SubFundRepository subFundRepository;
  private final InstrumentInfoRepository instrumentInfoRepository;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final DealRepository dealRepository;
  private final DateUtileService dateUtileService;
  private final FieldValueHandlerService fieldValueHandlerService;








  public InvestementCashflowType getInvestementCashFlowType(ImportErrorInfo errorInfo)
      throws SecurityException, IOException, ResultNotFoundException, NotUniqueResultException, InvalidContentException, MandatoryFieldException, BooleanException, IncorrectException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (!cellValue.trim().isEmpty()) {
      List<InvestementCashflowType> types = investementCashflowTypeRepository.findByCode(cellValue);
      return importCheckDataservice.checkArraySize(errorInfo, types.size()) ? types.get(0) : null;
    } else {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
      return null;
    }
  }

  public List<String> getRequiredCashFlowFields(String transactionNature) {
    List<CashflowParametersConfiguration> cashFlowFieldsStatusConfigurations = cashflowParametersConfigurationRepository.findByTransactionNature_CodeAndMandatoryIsTrue(
        transactionNature);
    List<String> requiredCashFlowFields = new ArrayList<>();
    for (CashflowParametersConfiguration config : cashFlowFieldsStatusConfigurations) {
        if(config.getAssociatedField().isActive()&& !config.getAssociatedField().isPrincipalField())
        {
            requiredCashFlowFields.add(config.getAssociatedField().getLabel());
        }

    }
    return requiredCashFlowFields;
  }

  public List<String> getDisplayedCashFlowFields(String transactionNature) {
    List<CashflowParametersConfiguration> cashFlowFieldsStatusConfigurations = cashflowParametersConfigurationRepository.findByTransactionNature_CodeAndDisplayedIsTrue(
        transactionNature);
    List<String> displayedCashFlowFields = new ArrayList<>();
    for (CashflowParametersConfiguration config : cashFlowFieldsStatusConfigurations) {
        if(config.getAssociatedField().isActive()&& !config.getAssociatedField().isPrincipalField())
        {
            displayedCashFlowFields.add(config.getAssociatedField().getLabel());
        }

    }
    return displayedCashFlowFields;
  }

  public Company getCompany(ImportErrorInfo errorInfo, Fund fund)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Company company = accessRightsImportParameters.getCompany(errorInfo, false);
    if (company != null) {
      Map<String, Boolean> map = fundCashflowService.fundAndCompanyValidation(fund.getId(),
          company.getId());
      if (map.containsKey("result") && Boolean.FALSE.equals(map.get("result"))) {
        errorInfo.setErrorType(ImportErrorType.FUNDCOMPANYINCOMPATIBLE);
        errorHandler.handleError(errorInfo);
      }
      if (!map.containsKey("loanAndCashflowEnabled") || Boolean.FALSE.equals(
          map.get("loanAndCashflowEnabled"))) {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
      }
    }
    return company;
  }
  public SubFund getSubFund(ImportErrorInfo errorInfo, Fund fund) throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    int releaseYear;

    try {
      releaseYear = Integer.parseInt(errorInfo.getCellValue());
        return subFundRepository.findByFundAndActiveTrueAndReleaseYear(fund,releaseYear);
    } catch (Exception  e) {
      if(!errorInfo.getCellValue().trim().isEmpty())
      {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
      }

      return null;
    }
  }
  public CommitteeMeeting getCommitteeMeeting(ImportErrorInfo errorInfo, Fund fund, Company company) throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    try {
      String typeAndDate = errorInfo.getCellValue();
      String[] parts = typeAndDate.split("_");

      if (parts.length != 2) {
        if(!errorInfo.getCellValue().trim().isEmpty())
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
        return null;
      }

      String type = parts[0].trim();
      String dateStr = parts[1].trim();
      Date date;

      SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
      sdf.setLenient(false);
      date = sdf.parse(dateStr);

      Deal deal =dealRepository.findDealByFundIdAndCompanyId(fund.getId(), company.getId());
      if(deal==null)
        throw new ResultNotFoundException("committee not found");

      return committeeMeetingRepository.findByDealAndCommitteeMemberType_ValueAndDate(deal,type,date);
    } catch (Exception e) {
      if(!errorInfo.getCellValue().trim().isEmpty())
      {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
      }
      return null;
    }
  }
  public InstrumentInfo getInstrument(ImportErrorInfo errorInfo, Company company) throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    try {
      String name = errorInfo.getCellValue();
      return instrumentInfoRepository.findByNameAndCompany_ShortName(name, company.getShortName());
    } catch (Exception e) {
      if(!errorInfo.getCellValue().trim().isEmpty())
      {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
      }
      return null;
    }
  }
  public InvestmentScopeEnum getInvestmentScope(ImportErrorInfo errorInfo) throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    String scope = errorInfo.getCellValue();
      return switch (scope) {
          case "Catalogue" -> InvestmentScopeEnum.CATALOGUE;
          case "Hors Catalogue" -> InvestmentScopeEnum.HORS_CATALOGUE;
          case "Libre" -> InvestmentScopeEnum.LIBRE;
          default -> {
              if (!errorInfo.getCellValue().trim().isEmpty()) {
                  errorInfo.setErrorType(ImportErrorType.INVALID);
                  errorHandler.handleError(errorInfo);
              }
              yield null;
          }
      };

  }
  public CalculationMethodEnum getCalculationMethod(ImportErrorInfo errorInfo) throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    String method = errorInfo.getCellValue();
    return switch (method) {
      case "Average Acquisition Method" -> CalculationMethodEnum.AVERAGE_ACQUISITION_METHOD;
      case "Share Price – Acquisition Price Method" -> CalculationMethodEnum.SHARE_PRICE_ACQUISITION_PRICE_METHOD;
      default -> {
        if (!errorInfo.getCellValue().trim().isEmpty()) {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
        yield null;
      }
    };
  }

  public Parameter getCashFlowStage(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> stages = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(),
        ParameterTypeEnum.CASHFLOW_STAGE);
    return importCheckDataservice.checkArraySize(errorInfo, stages.size()) ? stages.get(0) : null;
  }

  public Double getFundCashFlowNumValue(ImportErrorInfo errorInfo, Double cellNumberValue,
      boolean required, boolean displayed)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (required && (cellValue == null || cellValue.trim().isEmpty())) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    } else if (displayed && !cellValue.trim().isEmpty() && cellNumberValue == null) {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
    }
    return (displayed && cellNumberValue != null) ? cellNumberValue : 0;
  }

  public Parameter getExitType(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> params = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.EXIT_TYPE);
    return importCheckDataservice.checkArraySize(errorInfo, params.size()) ? params.get(0) : null;
  }
  public Parameter getOptions(ImportErrorInfo errorInfo)
          throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> params = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
            errorInfo.getCellValue(), ParameterTypeEnum.OPTIONS_CASHFLOW);
    return importCheckDataservice.checkArraySize(errorInfo, params.size()) ? params.get(0) : null;
  }

  public Parameter getValMethod(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> params = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), ParameterTypeEnum.VALUATION_METHOD);
    return importCheckDataservice.checkArraySize(errorInfo, params.size()) ? params.get(0) : null;
  }

  public Loan getLoan(ImportErrorInfo errorInfo, Company company)
      throws NotUniqueResultException, ResultNotFoundException, MandatoryFieldException, IOException, InvalidContentException, IncorrectException, BooleanException, AlreadyExistException, AccessRightsException {
    errorInfo.setColName("Loan for " + company.getName());
    List<Loan> loans = loanRepository.findAllByBeneficiary(company).stream()
        .filter((loan -> loan.getName().equals(errorInfo.getCellValue()))).toList();
    return importCheckDataservice.checkArraySize(errorInfo, loans.size()) ? loans.get(0) : null;
  }


  public void setFundCashflowValue(FundCashflow fundCashflow, ImportErrorInfo errorInfo, boolean required,
                                   boolean displayed, CashflowFields cashflowFields,
                                   Map<String,List<CashflowFieldSingularValue>> fundCashflowValuesMap,
                                   CurrencyEnum currency, Cell cell, List<FundCashflow> allFundCashflows,
                                   Map<String, CashflowFields> cashflowFieldsMapWithLabelKey )
          throws InvalidContentException, AccessRightsException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException {
    String cellValue = errorInfo.getCellValue();
    CashflowFieldSingularValue cashflowFieldSingularValue =new CashflowFieldSingularValue();
    if (required && (cellValue == null || cellValue.trim().isEmpty())) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    } else if (displayed ) {
      if(CashflowFieldTypeEnum.NUMBER.equals(cashflowFields.getFieldType()))
      {
        try
        {
          if (cellValue != null && !cellValue.trim().isEmpty())
          {
            Double doubleValue=Double.parseDouble(cellValue.replace(",", "."));
          }

          cashflowFieldSingularValue.setValue(cellValue);
        }
        catch (Exception e)
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
      }
      else if(CashflowFieldTypeEnum.MULTICURRENCY.equals(cashflowFields.getFieldType()))
      {
        if(fundCashflowValuesMap.containsKey(cashflowFields.getLabel())&& !fundCashflowValuesMap.get(cashflowFields.getLabel()).isEmpty())
        {
          cashflowFieldSingularValue=fundCashflowValuesMap.get(cashflowFields.getLabel()).get(0);
        }
        else
        {
          cashflowFieldSingularValue.setAmountValue(new MultiCurrencyAmount());
        }
        try
        {
          BigDecimal bigDecimalValue=(cellValue != null && !cellValue.trim().isEmpty())?new BigDecimal(cellValue.replace(",", ".")):BigDecimal.ZERO;
          if(CurrencyEnum.INSTRUMENT.equals(currency))
          {
            cashflowFieldSingularValue.getAmountValue().setAmountIC(bigDecimalValue);
          }
          else if(CurrencyEnum.FUND.equals(currency))
          {
            cashflowFieldSingularValue.getAmountValue().setAmountFC(bigDecimalValue);

          }
          else if(CurrencyEnum.COMPANY.equals(currency))
          {
            cashflowFieldSingularValue.getAmountValue().setAmountCC(bigDecimalValue);

          }
        }
        catch (Exception e)
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
      }
      else if(CashflowFieldTypeEnum.DATE.equals(cashflowFields.getFieldType())&& cellValue != null && !cellValue.trim().isEmpty())
      {
        Date date = dateUtileService.getDateValueAndHandleError(errorInfo, cell);
        if(date!=null)
        {
          cashflowFieldSingularValue.setValue(formatDate(date));

        }

      }
      else if(CashflowFieldTypeEnum.RADIO.equals(cashflowFields.getFieldType()))
      {
        Set<String> options= cashflowFields.getOptions().stream().map(CashflowFieldOption::getOptionName).collect(Collectors.toSet());

        if(options.contains(cellValue)|| (cellValue == null || cellValue.trim().isEmpty()))
        {
          cashflowFieldSingularValue.setValue(cellValue);
        }
       else
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
      }
      else if(CashflowFieldTypeEnum.SEARCH.equals(cashflowFields.getFieldType()))
      {
        Set<String> options= cashflowFields.getOptions().stream().map(CashflowFieldOption::getOptionName).collect(Collectors.toSet());

        if(options.contains(cellValue)||(cellValue == null || cellValue.trim().isEmpty()))
        {
          cashflowFieldSingularValue.setValue(cellValue);
        }
        else
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
      }
      else if(CashflowFieldTypeEnum.TEXT.equals(cashflowFields.getFieldType()))
      {
        cashflowFieldSingularValue.setValue(cellValue);
      }
      else if(CashflowFieldTypeEnum.CASHFLOW_LIST.equals(cashflowFields.getFieldType()))
      {
        Map<String,List<FundCashflow>> displayLabelToCashflowsMap=new HashMap<>();
        allFundCashflows.forEach(cashflow->{
          if(fundCashflow.getFund().equals(cashflow.getFund()) && fundCashflow.getCompany().equals(cashflow.getCompany()))
          {
            String displayLabel =fieldValueHandlerService.getCashflowDisplayLabel(cashflowFields.getDisplayLabel(),cashflow,cashflowFieldsMapWithLabelKey);
            if(!displayLabelToCashflowsMap.containsKey(displayLabel))
            {
              displayLabelToCashflowsMap.put(displayLabel,new ArrayList<>());
            }
            displayLabelToCashflowsMap.get(displayLabel).add(cashflow);
          }


        });

        if(displayLabelToCashflowsMap.containsKey(cellValue) && displayLabelToCashflowsMap.get(cellValue).size() == 1 ||
                cellValue.trim().isEmpty())
        {
          FundCashflow cashflow=displayLabelToCashflowsMap.get(cellValue).get(0);
          cashflowFieldSingularValue.setValue(String.valueOf(cashflow.getId()));
        }
        else
        {
          errorInfo.setErrorType(ImportErrorType.INVALID);
          errorHandler.handleError(errorInfo);
        }
      }
      fundCashflowValuesMap.put(cashflowFields.getLabel(),List.of(cashflowFieldSingularValue));

    }

  }
  public String formatDate(Date date) {
    if (date == null) {
      return null;
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
    return sdf.format(date);
  }


}
