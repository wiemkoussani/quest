package com.africinvest.erp.service.impl.exportExcelCSV.cashflow;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.lang.reflect.Field;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CashflowCellBuilder implements ICellBuilder<FundCashflow> {


  public static final String CompanyKey = "CASHFLOW.TABLE.COMPANY";
    public static final String SubFundKey = "CASHFLOW.TABLE.SUBFUND";
    public static final String CommitteeKey = "CASHFLOW.TABLE.COMMITTEE";
    public static final String SectorKey = "CASHFLOW.TABLE.SECTOR";
    public static final String InvestmentscopeKey = "CASHFLOW.TABLE.INVESTMENTSCOPE";
    public static final String FundKey = "CASHFLOW.TABLE.FUND";
  public static final String InstrumentKey = "CASHFLOW.TABLE.INSTRUMENT";
  public static final String TransactionNatureKey = "CASHFLOW.TABLE.TRANSACTION_NATURE";
  public static final String AttachmentKey = "CASHFLOW.TABLE.ATTACHMENT";
  public static final String Date = "CASHFLOW.TABLE.DATE";
  public static final String Description = "CASHFLOW.TABLE.DESCRIPTION";


  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final IExportBuilder csvExportBuilder;
  private final CashflowFieldsRepository cashflowFieldsRepository;
  DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



    @Transactional
  @Override
  public List<String> createCellsValue(
      FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    HashMap<String, ExportVisibilityDto> exportVisibilityMap = new HashMap<>();
    exportVisibilityListDto.
        forEach(exportVisibilityDto ->
            exportVisibilityMap.put(exportVisibilityDto.getHeaderKey(), exportVisibilityDto));

    HashMap<String, CashflowFieldSingularValue> cashflowFieldsValuesMap = new HashMap<>();
    entity.getCashflowFieldValues().forEach(fieldValue -> {
      if (fieldValue.getCashflowField().isActive()&& !fieldValue.getCashflowField().isPrincipalField()) {
        String key = fieldValue.getCashflowField().getLabelKey();
        CashflowFieldSingularValue value = new CashflowFieldSingularValue();
        if (fieldValue.getValues() != null && !fieldValue.getValues().isEmpty()) {
          value = fieldValue.getValues().get(0);
        }
        cashflowFieldsValuesMap.put(key, value);
      }


    });
    createCellForCompany(entity, exportVisibilityListDto);
    createCellForFund(entity, exportVisibilityListDto);
    createCellForInstrument(entity, exportVisibilityListDto);
    createCellForTransactionNature(entity, exportVisibilityListDto);
    createCellForAttachment(entity, exportVisibilityListDto);
    createCellForDate(entity, exportVisibilityListDto);
    createCellForDescription(entity, exportVisibilityListDto);
    createCellForCommittee(entity, exportVisibilityListDto);
    createCellForSubFund(entity, exportVisibilityListDto);
    createCellForInvestmentscope(entity, exportVisibilityListDto);
    createCellForSector(entity, exportVisibilityListDto);

      List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
      cashflowFieldsList.forEach(field -> {

      String key = field.getLabelKey();
      String fieldName = null;

      if (field.isStaticField() && exportVisibilityMap.get(key) != null) {
        fieldName = exportVisibilityMap.get(key).getFieldName();
      }
      if (!CashflowFieldTypeEnum.FILE.equals(field.getFieldType())) {
        createCellForCashflowField(entity, cashflowFieldsValuesMap, fieldName, key, field, exportVisibilityListDto);
      }

    });

    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }


  private Object getFieldValue(FundCashflow entity,
      HashMap<String, CashflowFieldSingularValue> cashflowFieldsValuesMap,
      String fieldName,
      String fieldKey,
      CashflowFields cashflowField) {
    Object value = "";

    if (cashflowField.isStaticField()) {
      try {
        Field field = FundCashflow.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        value = field.get(entity);
      } catch (NoSuchFieldException | IllegalAccessException e) {
        logger.error("An error occurred", e);
      }

    } else {
      CashflowFieldSingularValue singularValue = cashflowFieldsValuesMap.get(fieldKey);

      if (cashflowField.getFieldType()!=null &&cashflowField.getFieldType().equals(CashflowFieldTypeEnum.NUMBER)) {
        try {
          value = (singularValue != null && singularValue.getValue() != null)
              ? String.valueOf(Double.parseDouble(singularValue.getValue()))
              : "";
        } catch (NumberFormatException e) {
          value = "";
        }

      } else if (cashflowField.getFieldType()!=null && cashflowField.getFieldType().equals(CashflowFieldTypeEnum.MULTICURRENCY)) {
        value = singularValue != null ? singularValue.getAmountValue() : new MultiCurrencyAmount();
      } else {
        value = singularValue != null ? singularValue.getValue() : "";
      }

    }
    return value;
  }

  private String getFormattedValue(Object valueObj) {
    String formattedValue = "";
    if (valueObj == null) {
      return "";
    } else if (valueObj instanceof Number number) {

      formattedValue = df.format(number).replace('\u202F', ' ')
          .replace('\u00A0', ' ');
    } else if (valueObj instanceof java.util.Date date) {
      SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      formattedValue = format.format(date);


    } else if (valueObj instanceof Parameter parameter) {
      formattedValue = parameter.getValue();
    } else if (valueObj instanceof Currency currency) {
      formattedValue = currency.getName();
    } else if (valueObj instanceof CalculationMethodEnum calculationmethodenum) {
      formattedValue = calculationmethodenum.name();
    } else if (valueObj instanceof String str) {

      formattedValue = str;


    }
    return formattedValue;
  }

  private void createCellForCashflowField(
      FundCashflow entity,
      HashMap<String, CashflowFieldSingularValue> cashflowFieldsValuesMap,
      String fieldName,
      String fieldKey,
      CashflowFields field,
      List<ExportVisibilityDto> exportVisibilityListDto
  ) {
    Object value = getFieldValue(entity, cashflowFieldsValuesMap, fieldName, fieldKey, field);
    String formattedValue = "";
    if (CashflowFieldTypeEnum.MULTICURRENCY.equals(field.getFieldType())) {
      value = (MultiCurrencyAmount) value;
      String formattedValueIc = value != null ? getFormattedValue(((MultiCurrencyAmount) value).getAmountIC()) : "0";
      String formattedValueCc = value != null ? getFormattedValue(((MultiCurrencyAmount) value).getAmountCC()) : "0";
      String formattedValueFc = value != null ? getFormattedValue(((MultiCurrencyAmount) value).getAmountFC()) : "0";
      this.csvExportBuilder.AddCellValue(formattedValueIc, fieldKey + "_ICY", exportVisibilityListDto);
      this.csvExportBuilder.AddCellValue(formattedValueCc, fieldKey + "_CCY", exportVisibilityListDto);
      this.csvExportBuilder.AddCellValue(formattedValueFc, fieldKey + "_FCY", exportVisibilityListDto);
    } else {
      formattedValue = getFormattedValue(value);
      this.csvExportBuilder.AddCellValue(formattedValue, fieldKey, exportVisibilityListDto);
    }

  }

  private void createCellForCompany(
      FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getCompany() == null
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getCompany().getShortName());
    this.csvExportBuilder.AddCellValue(value, CompanyKey, exportVisibilityListDto);
  }
    private void createCellForSubFund(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value =
                entity.getSubFund() == null
                        ? ""
                        : ExportUtils.csvInjectionProtection(String.valueOf(entity.getSubFund().getReleaseYear()));
        this.csvExportBuilder.AddCellValue(value, SubFundKey, exportVisibilityListDto);
    }
    private void createCellForInvestmentscope(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value =
                entity.getInvestmentScope() == null
                        ? ""
                        : ExportUtils.csvInjectionProtection(entity.getInvestmentScope().name());
        this.csvExportBuilder.AddCellValue(value, InvestmentscopeKey, exportVisibilityListDto);
    }
    private void createCellForCommittee(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        String formattedValue = "";
        if(entity.getCommitteeMeeting() !=null && entity.getCommitteeMeeting().getDate()!= null
        && entity.getCommitteeMeeting().getCommitteeMemberType()!= null)
        {
            formattedValue = entity.getCommitteeMeeting().getCommitteeMemberType().getValue()+"-"+
                    format.format( entity.getDate());
        }

        this.csvExportBuilder.AddCellValue(formattedValue, CommitteeKey, exportVisibilityListDto);
    }
    private void createCellForSector(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = getSector(entity.getCompany())!=null
                ? getSector(entity.getCompany()) : "";

        this.csvExportBuilder.AddCellValue( ExportUtils.csvInjectionProtection(value), SectorKey, exportVisibilityListDto);
    }

  private void createCellForFund(
      FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFund() == null
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getFund().getShortName());
    this.csvExportBuilder.AddCellValue(value, FundKey, exportVisibilityListDto);
  }

  private void createCellForInstrument(FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getInstrument() == null
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getInstrument().getName());
    this.csvExportBuilder.AddCellValue(value, InstrumentKey, exportVisibilityListDto);
  }


  private void createCellForTransactionNature(
      FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        (entity.getTransactionNature() == null || entity.getTransactionNature().getType() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getTransactionNature().getCode());
    this.csvExportBuilder.AddCellValue(value, TransactionNatureKey, exportVisibilityListDto);
  }

  private void createCellForAttachment(
      FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getDocuments().stream().map(Document::getName).collect(Collectors.joining(","));
    this.csvExportBuilder.AddCellValue(value, AttachmentKey, exportVisibilityListDto);
  }
    private void createCellForDate(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        String formattedValue = format.format( entity.getDate());
        this.csvExportBuilder.AddCellValue(formattedValue, Date, exportVisibilityListDto);
    }
    private void createCellForDescription(
            FundCashflow entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value=entity.getDescription();
        String formattedValue  = value != null ? Jsoup.parse(value).text() : "";
        this.csvExportBuilder.AddCellValue(formattedValue, Description, exportVisibilityListDto);
    }
    private String getSector(Company company) {
        if (company == null) {
            return "";
        }

        List<GICS> companyGroupIndustry = company.getCompanyGroupIndustry();
        Long predominantSecondarySectorId = company.getPredominantSecondarySectorId();

        if (companyGroupIndustry == null || companyGroupIndustry.isEmpty()) {
            return "";
        }

        if (companyGroupIndustry.size() == 1) {
            GroupIndustry industry=(GroupIndustry)companyGroupIndustry.get(0);
            return industry.getName();
        }

        if (predominantSecondarySectorId != null) {
            for (GICS gics : companyGroupIndustry) {
                GroupIndustry industry=(GroupIndustry)gics;
                if (predominantSecondarySectorId.equals(industry.getId())) {
                    return industry.getName();
                }
            }
        }

        return "";
    }
}
