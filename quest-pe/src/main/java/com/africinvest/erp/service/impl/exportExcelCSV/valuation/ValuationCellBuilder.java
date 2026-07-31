package com.africinvest.erp.service.impl.exportExcelCSV.valuation;

import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValuationCellBuilder implements ICellBuilder<ValuationHistory> {

  public static final String DATE = "VALUATION.TABLE.DATE";
  public static final String FUND_NAME = "VALUATION.TABLE.FUND";
  public static final String TOTAL_COMMITMENT = "VALUATION.TABLE.TOTAL_COMMITMENT";
  public static final String PAID_IN = "VALUATION.TABLE.PAID_IN";
  public static final String FAIR_VALUE = "VALUATION.TABLE.FAIR_VALUE";
  public static final String OTHER_ASSETS = "VALUATION.TABLE.OTHER_ASSETS";
  public static final String LIABILITIES = "VALUATION.TABLE.LIABILITIES";
  public static final String RESIDUAL_VALUE = "VALUATION.TABLE.RESIDUAL_VALUE";
  public static final String DISTRIBUTED = "VALUATION.TABLE.DISTRIBUTED";
  public static final String TOTAL_VALUE = "VALUATION.TABLE.TOTAL_VALUE";
  public static final String GROSS_IRR = "VALUATION.TABLE.GROSS_IRR";
  public static final String RVPI = "VALUATION.TABLE.RVPI";
  public static final String DPI = "VALUATION.TABLE.DPI";
  public static final String TVPI = "VALUATION.TABLE.TVPI";
  public static final String NET_IRR = "VALUATION.TABLE.NET_IRR";
  public static final String NET_IRR_AFTER = "VALUATION.TABLE.NET_IRR_AFTER";

  private final IExportBuilder csvExportBuilder;
  private DecimalFormat df = new DecimalFormat("#.##");

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Override
  public List<String> createCellsValue(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    createCellForDate(valuationHistory, exportVisibilityDtoList);
    createCellForFundName(valuationHistory, exportVisibilityDtoList);
    createCellForTotalCommitment(valuationHistory, exportVisibilityDtoList);
    createCellForPaidIn(valuationHistory, exportVisibilityDtoList);
    createCellForFairValue(valuationHistory, exportVisibilityDtoList);
    createCellForOtherAssets(valuationHistory, exportVisibilityDtoList);
    createCellForLiabilities(valuationHistory, exportVisibilityDtoList);
    createCellForResidualValue(valuationHistory, exportVisibilityDtoList);
    createCellForDistributed(valuationHistory, exportVisibilityDtoList);
    createCellForTotalValue(valuationHistory, exportVisibilityDtoList);
    createCellForGrossIrr(valuationHistory, exportVisibilityDtoList);
    createCellForRvpi(valuationHistory, exportVisibilityDtoList);
    createCellForDpi(valuationHistory, exportVisibilityDtoList);
    createCellForTvpi(valuationHistory, exportVisibilityDtoList);
    createCellForNetIrr(valuationHistory, exportVisibilityDtoList);
    createCellForNetIrrAfter(valuationHistory, exportVisibilityDtoList);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityDtoList);
  }

  private void createCellForDate(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String date = "";
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    if (valuationHistory.getCalculationDate() != null) {
      date = format.format(valuationHistory.getCalculationDate());
    }
    this.csvExportBuilder.AddCellValue(date, DATE, exportVisibilityDtoList);
  }

  private void createCellForFundName(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String fundName =
        valuationHistory.getFund() == null
            ? ""
            : ExportUtils.csvInjectionProtection(valuationHistory.getFund().getShortName());
    this.csvExportBuilder.AddCellValue(fundName, FUND_NAME, exportVisibilityDtoList);
  }

  private void createCellForTotalCommitment(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getTotalCommitted());
    this.csvExportBuilder.AddCellValue(value, TOTAL_COMMITMENT, exportVisibilityDtoList);
  }

  private void createCellForPaidIn(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getPaidIn());
    this.csvExportBuilder.AddCellValue(value, PAID_IN, exportVisibilityDtoList);
  }

  private void createCellForFairValue(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getFairValue());

    this.csvExportBuilder.AddCellValue(value, FAIR_VALUE, exportVisibilityDtoList);
  }

  private void createCellForOtherAssets(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getOtherAssets());

    this.csvExportBuilder.AddCellValue(value, OTHER_ASSETS, exportVisibilityDtoList);
  }

  private void createCellForLiabilities(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {

    String value;
    try {
      value = df.format(valuationHistory.getOtherLiabilities());
    } catch (Exception e) {
      value = "ohhhhh no";
    }
    this.csvExportBuilder.AddCellValue(value, LIABILITIES, exportVisibilityDtoList);
  }

  private void createCellForResidualValue(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getResidualValue());

    this.csvExportBuilder.AddCellValue(value, RESIDUAL_VALUE, exportVisibilityDtoList);
  }

  private void createCellForDistributed(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getDistributed());

    this.csvExportBuilder.AddCellValue(value, DISTRIBUTED, exportVisibilityDtoList);
  }

  private void createCellForTotalValue(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getTotalValue());

    this.csvExportBuilder.AddCellValue(value, TOTAL_VALUE, exportVisibilityDtoList);
  }

  private void createCellForGrossIrr(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value =
        valuationHistory.getGrossIrr() == null ? "" : df.format(valuationHistory.getGrossIrr());

    this.csvExportBuilder.AddCellValue(value, GROSS_IRR, exportVisibilityDtoList);
  }

  private void createCellForRvpi(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getRvpi());

    this.csvExportBuilder.AddCellValue(value, RVPI, exportVisibilityDtoList);
  }

  private void createCellForDpi(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getDpi());

    this.csvExportBuilder.AddCellValue(value, DPI, exportVisibilityDtoList);
  }

  private void createCellForTvpi(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value = df.format(valuationHistory.getTvpi());

    this.csvExportBuilder.AddCellValue(value, TVPI, exportVisibilityDtoList);
  }

  private void createCellForNetIrr(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value;
    try {
      value = df.format(valuationHistory.getNetIrr());
    } catch (Exception e) {
      value = "ohhhhh no";
    }

    this.csvExportBuilder.AddCellValue(value, NET_IRR, exportVisibilityDtoList);
  }

  private void createCellForNetIrrAfter(
      ValuationHistory valuationHistory, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String value =
        valuationHistory.getNetIrrAfterCarried() == null
            ? ""
            : df.format(valuationHistory.getNetIrrAfterCarried());
    this.csvExportBuilder.AddCellValue(value, NET_IRR_AFTER, exportVisibilityDtoList);
  }
}
