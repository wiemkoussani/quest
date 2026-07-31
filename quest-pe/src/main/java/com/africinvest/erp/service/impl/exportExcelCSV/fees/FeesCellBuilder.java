package com.africinvest.erp.service.impl.exportExcelCSV.fees;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.commons.FeesDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeesCellBuilder implements ICellBuilder<Fees> {
  public static final String COMPANY_NAME = "FEES.TABLE.COMPANY_NAME";
  public static final String FUND_NAME = "FEES.TABLE.FUND_NAME";
  public static final String ADVISOR_NAME = "FEES.TABLE.ADVISOR_NAME";
  public static final String SCOPE_OF_SERVICES = "FEES.TABLE.SCOPE_OF_SERVICES";
  public static final String CLASSIFICATION = "FEES.TABLE.CLASSIFICATION";
  public static final String APPROVED_BUDGET = "FEES.TABLE.APPROVED_BUDGET";
  public static final String INVOICED_LCY = "FEES.TABLE.INVOICED_LCY";
  public static final String PAID_LCY = "FEES.TABLE.PAID_LCY";
  public static final String PAID_FCY = "FEES.TABLE.PAID_FCY";
  public static final String AMOUNT_TO_BE_RE_INVOICED = "FEES.TABLE.AMOUNT_TO_BE_RE_INVOICED";
  public static final String TO = "FEES.TABLE.TO";
  public static final String LOCAL_CURRENCY = "FEES.TABLE.LOCAL_CURRENCY";
  public static final String EQUIVALENT_IN_EURO = "FEES.TABLE.EQUIVALENT_IN_EURO";

  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IExportBuilder csvExportBuilder;
  private final IForexService forexService;

  DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForCompany(entity, exportVisibilityListDto);
    createCellForFund(entity, exportVisibilityListDto);
    createCellForAdvisorName(entity, exportVisibilityListDto);
    createCellForScopeOfService(entity, exportVisibilityListDto);
    createCellForClassification(entity, exportVisibilityListDto);
    createCellForApprovedBudget(entity, exportVisibilityListDto);
    createCellForInvoicedLcy(entity, exportVisibilityListDto);
    createCellForPaiedLcy(entity, exportVisibilityListDto);
    createCellForPaiedFcy(entity, exportVisibilityListDto);
    createCellForAmountTobeReEnvoiced(entity, exportVisibilityListDto);
    createCellForTo(entity, exportVisibilityListDto);
    createCellForLocalCurrency(entity, exportVisibilityListDto);
    createCellForEquivalentInEuro(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForEquivalentInEuro(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    if (entity.getCurrency()==null){
      this.csvExportBuilder.AddCellValue("", EQUIVALENT_IN_EURO, exportVisibilityListDto);
      return;
    }
    double euroRate = lastFxRates.get("EUR");
    Double equivalentInEuro = this.convertApprovedBudgetCurrency(
        entity.getApprovedBudgetInLcy(),
        euroRate,
        lastFxRates.get(entity.getCurrency().getName())
    );
    this.csvExportBuilder.AddCellValue(String.valueOf(equivalentInEuro), EQUIVALENT_IN_EURO, exportVisibilityListDto);
  }
  private Double convertApprovedBudgetCurrency(
      Double originalBudget,
      Double originalRate,
      Double currencyRate
  ) {
    Double newRateCoeff = originalRate / currencyRate;
    return Double.isFinite(newRateCoeff)
        ? originalBudget * newRateCoeff
        : 0.0;
  }
  private void createCellForLocalCurrency(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    Currency currency = entity.getCurrency();
    String value = currency == null ? "" : currency.getName();
    this.csvExportBuilder.AddCellValue(value, LOCAL_CURRENCY, exportVisibilityListDto);
  }

  private void createCellForTo(Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        (entity.getProvider() == null)
            ? ""
            : africinvestEntityMapper
                .africinvestEntityToAfricinvestEntityDto(entity.getProvider())
                .getName();
    this.csvExportBuilder.AddCellValue(value, TO, exportVisibilityListDto);
  }

  private void createCellForAmountTobeReEnvoiced(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        (entity.getAmountToBeReInvoiced()) == null
            ? ""
            : entity.getAmountToBeReInvoiced().toString();
    this.csvExportBuilder.AddCellValue(value, AMOUNT_TO_BE_RE_INVOICED, exportVisibilityListDto);
  }

  private void createCellForPaiedFcy(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    FeesDto feesDto = calculateHistoryPaidIn(entity);
    String value = df.format(feesDto.getPaidFcy());
    this.csvExportBuilder.AddCellValue(value, PAID_FCY, exportVisibilityListDto);
  }

  private void createCellForPaiedLcy(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    FeesDto feesDto = calculateHistoryPaidIn(entity);
    String value = df.format(feesDto.getPaid());
    this.csvExportBuilder.AddCellValue(value, PAID_LCY, exportVisibilityListDto);
  }

  private void createCellForInvoicedLcy(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    FeesDto feesDto = calculateHistoryPaidIn(entity);
    String value = df.format(feesDto.getInvoiced());
    this.csvExportBuilder.AddCellValue(value, INVOICED_LCY, exportVisibilityListDto);
  }

  private void createCellForApprovedBudget(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = df.format(entity.getApprovedBudgetInLcy());
    this.csvExportBuilder.AddCellValue(value, APPROVED_BUDGET, exportVisibilityListDto);
  }

  private void createCellForClassification(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        (entity.getClassification() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getClassification().getValue());
    this.csvExportBuilder.AddCellValue(value, CLASSIFICATION, exportVisibilityListDto);
  }

  private void createCellForScopeOfService(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        (entity.getScopeOfServices() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getScopeOfServices());
    this.csvExportBuilder.AddCellValue(value, SCOPE_OF_SERVICES, exportVisibilityListDto);
  }

  private void createCellForAdvisorName(
      Fees entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getAdvisor() == null
            ? ""
            : ExportUtils.csvInjectionProtection(
                africinvestEntityMapper
                    .africinvestEntityToAfricinvestEntityDto(entity.getAdvisor())
                    .getName());
    this.csvExportBuilder.AddCellValue(value, ADVISOR_NAME, exportVisibilityListDto);
  }

  private void createCellForFund(Fees fee, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        fee.getDeal().getFirstInvestment().getInvestmentEntity() == null
            ? ""
            : ExportUtils.csvInjectionProtection(
                fee.getDeal().getFirstInvestment().getInvestmentEntity().getShortName());
    this.csvExportBuilder.AddCellValue(value, FUND_NAME, exportVisibilityListDto);
  }

  private void createCellForCompany(Fees fee, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        fee.getDeal().getCompany() == null
            ? ""
            : ExportUtils.csvInjectionProtection(fee.getDeal().getCompany().getShortName());
    this.csvExportBuilder.AddCellValue(value, COMPANY_NAME, exportVisibilityListDto);
  }

  @Transactional
  public FeesDto calculateHistoryPaidIn(Fees fees) {
    FeesDto feesDto = new FeesDto();
    if (fees.getHistory() != null) {
      List<FeesHistory> histories = fees.getHistory();
      Double paid = 0.0;
      Double paidFcy = 0.0;
      Double invoiced = 0.0;
      for (FeesHistory history : histories) {
        if (history.getPaidInLcy() != null) {
          paid += history.getPaidInLcy();
        }
        if (history.getPaidInFcy() != null) {
          paidFcy += history.getPaidInFcy();
        }
        if (history.getInvoicedInLcy() != null) {
          invoiced += history.getInvoicedInLcy();
        }
      }
      feesDto.setPaid(paid);
      feesDto.setPaidFcy(paidFcy);
      feesDto.setInvoiced(invoiced);
    }
    return feesDto;
  }
}
