package com.africinvest.erp.service.impl.exportExcelCSV.portfolio;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.DealPortfolioWithPerformanceSimulation;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortfolioCellBuilder implements ICellBuilder<DealPortfolioWithPerformanceSimulation> {

  public static final String CompanyKey = "PORTFOLIO_HEADER.COMPANY";
  public static final String FundsKey = "PORTFOLIO_HEADER.FUNDS";
  public static final String InvDateKey = "PORTFOLIO_HEADER.INV_DATE";
  public static final String EVDateKey = "PORTFOLIO_HEADER.E_V_DATE";
  public static final String ExitDateKey = "PORTFOLIO_HEADER.EXIT_DATE";
  public static final String IEqKey = "PORTFOLIO_HEADER.I_Eq";
  public static final String IDebtKey = "PORTFOLIO_HEADER.I_Debt";
  public static final String IEqKeyCatalog = "PORTFOLIO_HEADER.I_EQ_CATALOG";
  public static final String IDebtKeyCatalog = "PORTFOLIO_HEADER.I_DEBT_CATALOG";
  public static final String IEqKeyHorsCatalog = "PORTFOLIO_HEADER.I_EQ_H_CATALOG";
  public static final String IDebtKeyHorsCatalog = "PORTFOLIO_HEADER.I_DEBT_H_CATALOG";
  public static final String IEqKeyFree = "PORTFOLIO_HEADER.I_EQ_FREE";
  public static final String IDebtKeyFree = "PORTFOLIO_HEADER.I_DEBT_FREE";
  public static final String TotInvKey = "PORTFOLIO_HEADER.TOT_INV";
  public static final String HeldKey = "PORTFOLIO_HEADER.HELD";
  public static final String DivKey = "PORTFOLIO_HEADER.DIV";
  public static final String CExKey = "PORTFOLIO_HEADER.C_EX";
  public static final String DivInvRealizedKey = "PORTFOLIO_HEADER.DIV_INV_REALIZED";
  public static final String ExProcKey = "PORTFOLIO_HEADER.EX_PROC";
  public static final String CGainRealizedKey = "PORTFOLIO_HEADER.C_GAIN_REALIZED";
  public static final String CMultRealizedKey = "PORTFOLIO_HEADER.C_Mult_REALIZED";
  public static final String IRRRealizedKey = "PORTFOLIO_HEADER.IRR_REALIZED";
  public static final String CUnrKey = "PORTFOLIO_HEADER.C_UNR";
  public static final String DivInvUnrealizedKey = "PORTFOLIO_HEADER.DIV_INV_UNREALIZED";
  public static final String FMVKey = "PORTFOLIO_HEADER.FMV";
  public static final String CGainUnrealizedKey = "PORTFOLIO_HEADER.C_GAIN_UNREALIZED";
  public static final String CMultUnrealizedKey = "PORTFOLIO_HEADER.C_Mult_UNREALIZED";
  public static final String IRRUnrealizedKey = "PORTFOLIO_HEADER.IRR_UNREALIZED";
  public static final String ValMethKey = "PORTFOLIO_HEADER.VAL_METH";
  public static final String CGainOverallKey = "PORTFOLIO_HEADER.C_GAIN_OVERALL";
  public static final String CMultOverallKey = "PORTFOLIO_HEADER.C_Mult_OVERALL";
  public static final String IRROverallKey = "PORTFOLIO_HEADER.IRR_OVERALL";

  public static final double PERCENT_CONVERSION_DIVISOR = 100f;

  private final IExportBuilder csvExportBuilder;
  private DateFormat format = new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY);
  private DecimalFormat df = new DecimalFormat("#.##");
  private NumberFormat nf = NumberFormat.getInstance();

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Override
  public List<String> createCellsValue(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    createCellForCompany(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForFunds(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForInvDate(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForEVDate(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForExitDate(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIEq(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIDebt(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIEqCatalog(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIDebtCatalog(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIEqHorsCatalog(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIDebtHorsCatalog(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIEqFree(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIDebtFree(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForTotInv(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForHeld(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForDiv(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCEx(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForDivInvRealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForExProc(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCGainRealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCMultRealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIRRRealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCUnr(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForDivInvUnrealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForFMV(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCGainUnrealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCMultUnrealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIRRUnrealized(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForValMeth(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCGainOverall(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForCMultOverall(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    createCellForIRROverall(dealPortfolioWithPerformanceSimulation, exportVisibilityDtoList);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityDtoList);
  }

  private void createCellForCompany(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    Deal deal = dealPortfolioWithPerformanceSimulation.getDeal();
    String company =
        deal.getCompany() == null
            ? ""
            : ExportUtils.csvInjectionProtection(deal.getCompany().getShortName());
    this.csvExportBuilder.AddCellValue(company, CompanyKey, exportVisibilityDtoList);
  }

  private void createCellForFunds(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    Deal deal = dealPortfolioWithPerformanceSimulation.getDeal();

    String funds =
        (deal.getFirstInvestment() == null
            || deal.getFirstInvestment().getInvestmentEntity() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(
                deal.getFirstInvestment().getInvestmentEntity().getShortName());
    this.csvExportBuilder.AddCellValue(funds, FundsKey, exportVisibilityDtoList);
  }

  private void createCellForInvDate(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {

    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();
    String invDate =
        performance.getFirstInvestmentDate() == null
            ? ""
            : format.format(performance.getFirstInvestmentDate());
    this.csvExportBuilder.AddCellValue(invDate, InvDateKey, exportVisibilityDtoList);
  }

  private void createCellForEVDate(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String evDate =
        performance.getLastDivestmentValoDate() == null
            ? ""
            : format.format(performance.getLastDivestmentValoDate());

    this.csvExportBuilder.AddCellValue(evDate, EVDateKey, exportVisibilityDtoList);
  }

  private void createCellForExitDate(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String exitDate = String.valueOf(performance.getLastDivestmentDate());
    if (exitDate.equals("null")) {
      exitDate = "";
    }
    this.csvExportBuilder.AddCellValue(exitDate, ExitDateKey, exportVisibilityDtoList);
  }

  private void createCellForIEq(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String iEq = df.format(performance.getInvestedInEquity());
    this.csvExportBuilder.AddCellValue(iEq, IEqKey, exportVisibilityDtoList);
  }
  private void createCellForIEqCatalog(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iEq = df.format(performance.getInvestedInEquityCatalog());
    this.csvExportBuilder.AddCellValue(iEq, IEqKeyCatalog, exportVisibilityDtoList);
  }
  private void createCellForIEqHorsCatalog(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iEq = df.format(performance.getInvestedInEquityHorsCatalog());
    this.csvExportBuilder.AddCellValue(iEq, IEqKeyHorsCatalog, exportVisibilityDtoList);
  }
  private void createCellForIEqFree(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iEq = df.format(performance.getInvestedInEquityFree());
    this.csvExportBuilder.AddCellValue(iEq, IEqKeyFree, exportVisibilityDtoList);
  }

  private void createCellForIDebt(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String iDebt = df.format(performance.getInvestedInDebt());
    this.csvExportBuilder.AddCellValue(iDebt, IDebtKey, exportVisibilityDtoList);
  }
  private void createCellForIDebtCatalog(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iDebt = df.format(performance.getInvestedInDebtCatalog());
    this.csvExportBuilder.AddCellValue(iDebt, IDebtKeyCatalog, exportVisibilityDtoList);
  }
  private void createCellForIDebtHorsCatalog(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iDebt = df.format(performance.getInvestedInDebtHorsCatalog());
    this.csvExportBuilder.AddCellValue(iDebt, IDebtKeyHorsCatalog, exportVisibilityDtoList);
  }
  private void createCellForIDebtFree(
          DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
          List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
            dealPortfolioWithPerformanceSimulation.getPerformance();

    String iDebt = df.format(performance.getInvestedInDebtFree());
    this.csvExportBuilder.AddCellValue(iDebt, IDebtKeyFree, exportVisibilityDtoList);
  }

  private void createCellForTotInv(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String totInv = df.format(performance.getTotalInvested());
    this.csvExportBuilder.AddCellValue(totInv, TotInvKey, exportVisibilityDtoList);
  }

  private void createCellForHeld(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String held = nf.format(performance.getHeld() / PERCENT_CONVERSION_DIVISOR);
    this.csvExportBuilder.AddCellValue(held, HeldKey, exportVisibilityDtoList);
  }

  private void createCellForDiv(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String div = nf.format(performance.getDivested() / PERCENT_CONVERSION_DIVISOR);
    this.csvExportBuilder.AddCellValue(div, DivKey, exportVisibilityDtoList);
  }

  private void createCellForCEx(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cEx = df.format(performance.getCostOfExited());
    this.csvExportBuilder.AddCellValue(cEx, CExKey, exportVisibilityDtoList);
  }

  private void createCellForDivInvRealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String divInvRealized = df.format(performance.getDividendsAndInterests());
    this.csvExportBuilder.AddCellValue(divInvRealized, DivInvRealizedKey, exportVisibilityDtoList);
  }

  private void createCellForExProc(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String exProc = df.format(performance.getRealizedProceeds());
    this.csvExportBuilder.AddCellValue(exProc, ExProcKey, exportVisibilityDtoList);
  }

  private void createCellForCGainRealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cGainRealized = df.format(performance.getCapitalGain());
    this.csvExportBuilder.AddCellValue(cGainRealized, CGainRealizedKey, exportVisibilityDtoList);
  }

  private void createCellForCMultRealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cMultRealized = df.format(performance.getCostMultiple());
    this.csvExportBuilder.AddCellValue(cMultRealized, CMultRealizedKey, exportVisibilityDtoList);
  }

  private void createCellForIRRRealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String irrRealized =
        performance.getGrossIrr() == null ? "-" : nf.format(performance.getGrossIrr() / PERCENT_CONVERSION_DIVISOR);
    this.csvExportBuilder.AddCellValue(irrRealized, IRRRealizedKey, exportVisibilityDtoList);
  }

  private void createCellForCUnr(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cUnr = df.format(performance.getCostOfUnrealized());
    this.csvExportBuilder.AddCellValue(cUnr, CUnrKey, exportVisibilityDtoList);
  }

  private void createCellForDivInvUnrealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String divInvUnrealized = df.format(performance.getUnrealizedDividendsAndInterests());
    this.csvExportBuilder.AddCellValue(
        divInvUnrealized, DivInvUnrealizedKey, exportVisibilityDtoList);
  }

  private void createCellForFMV(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String fmv = df.format(performance.getFmv());
    this.csvExportBuilder.AddCellValue(fmv, FMVKey, exportVisibilityDtoList);
  }

  private void createCellForCGainUnrealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cGainUnrealized = df.format(performance.getUnrealizedCapitalGain());
    this.csvExportBuilder.AddCellValue(
        cGainUnrealized, CGainUnrealizedKey, exportVisibilityDtoList);
  }

  private void createCellForCMultUnrealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {

    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cMultUnrealized = String.valueOf(performance.getUnrealizedCostMultiple());
    this.csvExportBuilder.AddCellValue(
        cMultUnrealized, CMultUnrealizedKey, exportVisibilityDtoList);
  }

  private void createCellForIRRUnrealized(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String irrUnrealized =
        performance.getUnrealizedGrossIrr() == null
            ? "-"
            : nf.format(performance.getUnrealizedGrossIrr() / PERCENT_CONVERSION_DIVISOR);
    this.csvExportBuilder.AddCellValue(irrUnrealized, IRRUnrealizedKey, exportVisibilityDtoList);
  }

  private void createCellForValMeth(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String valMeth =
        performance.getValuationMethod() == null ? "" : performance.getValuationMethod().getValue();
    this.csvExportBuilder.AddCellValue(valMeth, ValMethKey, exportVisibilityDtoList);
  }

  private void createCellForCGainOverall(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();
    String cGainOverall = df.format(performance.getOverallCapitalGain());
    this.csvExportBuilder.AddCellValue(cGainOverall, CGainOverallKey, exportVisibilityDtoList);
  }

  private void createCellForCMultOverall(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String cMultOverall = String.valueOf(performance.getOverallCostMultiple());
    this.csvExportBuilder.AddCellValue(cMultOverall, CMultOverallKey, exportVisibilityDtoList);
  }

  private void createCellForIRROverall(
      DealPortfolioWithPerformanceSimulation dealPortfolioWithPerformanceSimulation,
      List<ExportVisibilityDto> exportVisibilityDtoList) {
    PortfolioPerformanceSimulation performance =
        dealPortfolioWithPerformanceSimulation.getPerformance();

    String irrOverall =
        performance.getOverallGrossIrr() == null
            ? "-"
            : nf.format(performance.getOverallGrossIrr() / PERCENT_CONVERSION_DIVISOR);
    this.csvExportBuilder.AddCellValue(irrOverall, IRROverallKey, exportVisibilityDtoList);
  }
}
