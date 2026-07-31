package com.africinvest.erp.service.impl.exportExcelCSV.capitalCall;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CapitalCallCellBuilder implements ICellBuilder<CapitalCallAndDist> {

  public static final String FUND = "CAPITAL_CALL.TABLE.FUND";
  public static final String DATE = "CAPITAL_CALL.TABLE.DATE";
  public static final String INVESTOR = "CAPITAL_CALL.TABLE.INVESTOR";
  public static final String TYPE_CASHFLOW = "CAPITAL_CALL.TABLE.TYPE_CASHFLOW";
  public static final String AMOUNT = "CAPITAL_CALL.TABLE.AMOUNT";
  public static final String DESCRIPTION = "CAPITAL_CALL.TABLE.DESCRIPTION";

  private final IExportBuilder csvExportBuilder;

  DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      CapitalCallAndDist entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForFund(entity, exportVisibilityListDto);
    createCellForDate(entity, exportVisibilityListDto);
    createCellForInvestor(entity, exportVisibilityListDto);
    createCellForTypeCashflow(entity, exportVisibilityListDto);
    createCellForAmount(entity, exportVisibilityListDto);
    createCellForDescription(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForDescription(
      CapitalCallAndDist capitalCallAndDist, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        capitalCallAndDist.getDescription() == null
            ? ""
            : ExportUtils.csvInjectionProtection(
                Jsoup.parse(capitalCallAndDist.getDescription()).text());
    this.csvExportBuilder.AddCellValue(value, DESCRIPTION, exportVisibilityListDto);
  }

  private void createCellForAmount(
      CapitalCallAndDist capitalCallAndDist, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = df.format(capitalCallAndDist.getAmount());
    this.csvExportBuilder.AddCellValue(value, AMOUNT, exportVisibilityListDto);
  }

  private void createCellForTypeCashflow(
      CapitalCallAndDist capitalCallAndDist, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        capitalCallAndDist.getTypeCashflow() == null
            ? ""
            : ExportUtils.csvInjectionProtection(capitalCallAndDist.getTypeCashflow().getCode());
    ;
    this.csvExportBuilder.AddCellValue(value, TYPE_CASHFLOW, exportVisibilityListDto);
  }

  private void createCellForInvestor(
      CapitalCallAndDist entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String investorName = entity.getInvestor().getSummary().getName();
    String value = ExportUtils.csvInjectionProtection(investorName);
    this.csvExportBuilder.AddCellValue(value, INVESTOR, exportVisibilityListDto);
  }

  private void createCellForDate(
      CapitalCallAndDist entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String capitalCallDate = dateFormat.format(entity.getDate());
    String value = ExportUtils.csvInjectionProtection(capitalCallDate);

    this.csvExportBuilder.AddCellValue(value, DATE, exportVisibilityListDto);
  }

  private void createCellForFund(
      CapitalCallAndDist capitalCallAndDist, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        capitalCallAndDist.getFund() == null
            ? ""
            : ExportUtils.csvInjectionProtection(capitalCallAndDist.getFund().getName());
    this.csvExportBuilder.AddCellValue(value, FUND, exportVisibilityListDto);
  }
}
