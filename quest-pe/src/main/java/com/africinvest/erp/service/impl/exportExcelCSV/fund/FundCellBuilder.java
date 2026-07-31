package com.africinvest.erp.service.impl.exportExcelCSV.fund;

import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;

import java.text.SimpleDateFormat;
import java.util.List;

import com.africinvest.utils.constants.DateFormatConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundCellBuilder implements ICellBuilder<FundGridDto> {
  public static final String NAME = "FUND.TABLE.NAME";
  public static final String STATUS = "FUND.TABLE.STATUS";
  public static final String COMMITMENT = "FUND.TABLE.COMMITMENT";
  public static final String PAID_IN = "FUND.TABLE.PAID_IN";
  public static final String DIST = "FUND.TABLE.DIST";
  public static final String RES_VAL = "FUND.TABLE.RES_VAL";
  public static final String DPI = "FUND.TABLE.DPI";
  public static final String RVPI = "FUND.TABLE.RVPI";
  public static final String TVPI = "FUND.TABLE.TVPI";
  public static final String NET_IRR = "FUND.TABLE.NET_IRR";
  public static final String INV_CAP = "FUND.TABLE.INV_CAP";
  public static final String RE_VAL = "FUND.TABLE.RE_VAL";
  public static final String UNR_VAL = "FUND.TABLE.UNR_VAL";
  public static final String RE_PTF_GL = "FUND.TABLE.RE_PTF_GL";
  public static final String UNR_PTF_GL = "FUND.TABLE.UNR_PTF_GL";
  public static final String NAV = "FUND.TABLE.NAV";
  public static final String TOT_VAL = "FUND.TABLE.TOT_VAL";
  public static final String GMOIC = "FUND.TABLE.GMOIC";
  public static final String GIRR = "FUND.TABLE.GIRR";

  public static final String RegulatoryMinEmploymentRatioKey =
          "LIBERATION.REGULATORY_MIN_EMPLOYMENT_RATIO";
  public static final String RegulatoryMinEmploymentAmountKey =
          "LIBERATION.REGULATORY_MIN_EMPLOYMENT_AMOUNT";
  public static final String RegulatoryEffectiveEmploymentAmountKey =
          "LIBERATION.REGULATORY_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String RegulatoryEffectiveEmploymentRatioKey =
          "LIBERATION.REGULATORY_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String RegulatoryRemainingToInvestAmountKey =
          "LIBERATION.REGULATORY_REMAINING_TO_INVEST_AMOUNT";

  public static final String FiscalMinEmploymentRatioKey =
          "LIBERATION.FISCAL_MIN_EMPLOYMENT_RATIO";
  public static final String FiscalMinEmploymentAmountKey =
          "LIBERATION.FISCAL_MIN_EMPLOYMENT_AMOUNT";
  public static final String FiscalEffectiveEmploymentAmountKey =
          "LIBERATION.FISCAL_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String FiscalEffectiveEmploymentRatioKey =
          "LIBERATION.FISCAL_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String FiscalRemainingToInvestAmountKey =
          "LIBERATION.FISCAL_REMAINING_TO_INVEST_AMOUNT";

  public static final String OffCatalogMaxEmploymentRatioKey =
          "LIBERATION.OFF_CATALOG_MAX_EMPLOYMENT_RATIO";
  public static final String OffCatalogMaxEmploymentAmountKey =
          "LIBERATION.OFF_CATALOG_MAX_EMPLOYMENT_AMOUNT";
  public static final String OffCatalogEffectiveEmploymentAmountKey =
          "LIBERATION.OFF_CATALOG_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String OffCatalogEffectiveEmploymentRatioKey =
          "LIBERATION.OFF_CATALOG_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String OffCatalogRemainingAvailableAmountKey =
          "LIBERATION.OFF_CATALOG_REMAINING_AVAILABLE_AMOUNT";

  public static final String FreeMaxEmploymentRatioKey =
          "LIBERATION.FREE_MAX_EMPLOYMENT_RATIO";
  public static final String FreeMaxEmploymentAmountKey =
          "LIBERATION.FREE_MAX_EMPLOYMENT_AMOUNT";
  public static final String FreeEffectiveEmploymentAmountKey =
          "LIBERATION.FREE_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String FreeEffectiveEmploymentRatioKey =
          "LIBERATION.FREE_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String FreeRemainingAvailableAmountKey =
          "LIBERATION.FREE_REMAINING_AVAILABLE_AMOUNT";

  public static final String OcaMaxEmploymentRatioKey =
          "LIBERATION.OCA_MAX_EMPLOYMENT_RATIO";
  public static final String OcaMaxEmploymentAmountKey =
          "LIBERATION.OCA_MAX_EMPLOYMENT_AMOUNT";
  public static final String OcaEffectiveEmploymentAmountKey =
          "LIBERATION.OCA_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String OcaEffectiveEmploymentRatioKey =
          "LIBERATION.OCA_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String OcaRemainingAvailableAmountKey =
          "LIBERATION.OCA_REMAINING_AVAILABLE_AMOUNT";

  public static final String OcaCatalogMaxEmploymentRatioKey =
          "LIBERATION.OCA_CATALOG_MAX_EMPLOYMENT_RATIO";
  public static final String OcaCatalogMaxEmploymentAmountKey =
          "LIBERATION.OCA_CATALOG_MAX_EMPLOYMENT_AMOUNT";
  public static final String OcaCatalogEffectiveEmploymentAmountKey =
          "LIBERATION.OCA_CATALOG_EFFECTIVE_EMPLOYMENT_AMOUNT";
  public static final String OcaCatalogEffectiveEmploymentRatioKey =
          "LIBERATION.OCA_CATALOG_EFFECTIVE_EMPLOYMENT_RATIO";
  public static final String OcaCatalogRemainingAvailableAmountKey =
          "LIBERATION.OCA_CATALOG_REMAINING_AVAILABLE_AMOUNT";

  public static final String PreLiquidationOpeningDateKey =
          "FUND.PRE_LIQUIDATION_OPENING_DATE";

  private final IExportBuilder csvExportBuilder;
  private final FundRaisingMapper fundRaisingMapper;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }

  @Transactional
  @Override
  public List<String> createCellsValue(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForPreLiquidationOpeningDate(entity, exportVisibilityListDto);
    createCellForName(entity, exportVisibilityListDto);
    createCellForStatus(entity, exportVisibilityListDto);
    createCellForCommitment(entity, exportVisibilityListDto);
    createCellForPaidIn(entity, exportVisibilityListDto);
    createCellForDist(entity, exportVisibilityListDto);
    createCellForResVal(entity, exportVisibilityListDto);
    createCellForDpi(entity, exportVisibilityListDto);
    createCellForRvpi(entity, exportVisibilityListDto);
    createCellForTvpi(entity, exportVisibilityListDto);
    createCellForNetIrr(entity, exportVisibilityListDto);
    createCellForInvCap(entity, exportVisibilityListDto);
    createCellForReVal(entity, exportVisibilityListDto);
    createCellForUnrVal(entity, exportVisibilityListDto);
    createCellForRePtfGl(entity, exportVisibilityListDto);
    createCellForUnrPtfGl(entity, exportVisibilityListDto);
    createCellForNav(entity, exportVisibilityListDto);
    createCellForTotVal(entity, exportVisibilityListDto);
    createCellForGmoic(entity, exportVisibilityListDto);
    createCellForGirr(entity, exportVisibilityListDto);

    createCellForRegulatoryMinEmploymentRatio(entity, exportVisibilityListDto);
    createCellForRegulatoryMinEmploymentAmount(entity, exportVisibilityListDto);
    createCellForRegulatoryEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForRegulatoryEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForRegulatoryRemainingToInvestAmount(entity, exportVisibilityListDto);

    createCellForFiscalMinEmploymentRatio(entity, exportVisibilityListDto);
    createCellForFiscalMinEmploymentAmount(entity, exportVisibilityListDto);
    createCellForFiscalEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForFiscalEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForFiscalRemainingToInvestAmount(entity, exportVisibilityListDto);

    createCellForOffCatalogMaxEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOffCatalogMaxEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOffCatalogEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOffCatalogEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOffCatalogRemainingAvailableAmount(entity, exportVisibilityListDto);

    createCellForFreeMaxEmploymentRatio(entity, exportVisibilityListDto);
    createCellForFreeMaxEmploymentAmount(entity, exportVisibilityListDto);
    createCellForFreeEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForFreeEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForFreeRemainingAvailableAmount(entity, exportVisibilityListDto);

    createCellForOcaMaxEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOcaMaxEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOcaEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOcaEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOcaRemainingAvailableAmount(entity, exportVisibilityListDto);

    createCellForOcaCatalogMaxEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOcaCatalogMaxEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOcaCatalogEffectiveEmploymentAmount(entity, exportVisibilityListDto);
    createCellForOcaCatalogEffectiveEmploymentRatio(entity, exportVisibilityListDto);
    createCellForOcaCatalogRemainingAvailableAmount(entity, exportVisibilityListDto);



    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForGirr(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getGrossIrr() != null ? String.valueOf(entity.getGrossIrr()) : "";
    this.csvExportBuilder.AddCellValue(value, GIRR, exportVisibilityListDto);
  }
  private void createCellForRegulatoryMinEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getRegulatoryMinEmploymentRatio() != null ? String.valueOf(entity.getRegulatoryMinEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, RegulatoryMinEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForRegulatoryMinEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getRegulatoryMinEmploymentAmount() != null ? String.valueOf(entity.getRegulatoryMinEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, RegulatoryMinEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForRegulatoryEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getRegulatoryEffectiveEmploymentRatio() != null ? String.valueOf(entity.getRegulatoryEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, RegulatoryEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForRegulatoryEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getRegulatoryEffectiveEmploymentRatio() != null ? String.valueOf(entity.getRegulatoryEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, RegulatoryEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
    private void createCellForRegulatoryRemainingToInvestAmount(
            FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getRegulatoryRemainingToInvestAmount() != null ? String.valueOf(entity.getRegulatoryRemainingToInvestAmount()) : "";
        this.csvExportBuilder.AddCellValue(value, RegulatoryRemainingToInvestAmountKey, exportVisibilityListDto);
    }
  private void createCellForFiscalMinEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFiscalMinEmploymentRatio() != null ? String.valueOf(entity.getFiscalMinEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, FiscalMinEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForFiscalMinEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFiscalMinEmploymentAmount() != null ? String.valueOf(entity.getFiscalMinEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FiscalMinEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForFiscalEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFiscalEffectiveEmploymentRatio() != null ? String.valueOf(entity.getFiscalEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FiscalEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForFiscalEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFiscalEffectiveEmploymentRatio() != null ? String.valueOf(entity.getFiscalEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, FiscalEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForFiscalRemainingToInvestAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFiscalRemainingToInvestAmount() != null ? String.valueOf(entity.getFiscalRemainingToInvestAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FiscalRemainingToInvestAmountKey, exportVisibilityListDto);
  }

  private void createCellForOffCatalogMaxEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOffCatalogMaxEmploymentRatio() != null ? String.valueOf(entity.getOffCatalogMaxEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OffCatalogMaxEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOffCatalogMaxEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOffCatalogMaxEmploymentAmount() != null ? String.valueOf(entity.getOffCatalogMaxEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OffCatalogMaxEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOffCatalogEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOffCatalogEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOffCatalogEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OffCatalogEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOffCatalogEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOffCatalogEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOffCatalogEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OffCatalogEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOffCatalogRemainingAvailableAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOffCatalogRemainingAvailableAmount() != null ? String.valueOf(entity.getOffCatalogRemainingAvailableAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OffCatalogRemainingAvailableAmountKey, exportVisibilityListDto);
  }

  private void createCellForFreeMaxEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFreeMaxEmploymentRatio() != null ? String.valueOf(entity.getFreeMaxEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, FreeMaxEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForFreeMaxEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFreeMaxEmploymentAmount() != null ? String.valueOf(entity.getFreeMaxEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FreeMaxEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForFreeEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFreeEffectiveEmploymentRatio() != null ? String.valueOf(entity.getFreeEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FreeEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForFreeEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFreeEffectiveEmploymentRatio() != null ? String.valueOf(entity.getFreeEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, FreeEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForFreeRemainingAvailableAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFreeRemainingAvailableAmount() != null ? String.valueOf(entity.getFreeRemainingAvailableAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, FreeRemainingAvailableAmountKey, exportVisibilityListDto);
  }

  private void createCellForOcaMaxEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaMaxEmploymentRatio() != null ? String.valueOf(entity.getOcaMaxEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaMaxEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOcaMaxEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaMaxEmploymentAmount() != null ? String.valueOf(entity.getOcaMaxEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaMaxEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOcaEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOcaEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOcaEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOcaEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOcaRemainingAvailableAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaRemainingAvailableAmount() != null ? String.valueOf(entity.getOcaRemainingAvailableAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaRemainingAvailableAmountKey, exportVisibilityListDto);
  }


  private void createCellForOcaCatalogMaxEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaCatalogMaxEmploymentRatio() != null ? String.valueOf(entity.getOcaCatalogMaxEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaCatalogMaxEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOcaCatalogMaxEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaCatalogMaxEmploymentAmount() != null ? String.valueOf(entity.getOcaCatalogMaxEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaCatalogMaxEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOcaCatalogEffectiveEmploymentAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaCatalogEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOcaCatalogEffectiveEmploymentAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaCatalogEffectiveEmploymentAmountKey, exportVisibilityListDto);
  }
  private void createCellForOcaCatalogEffectiveEmploymentRatio(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaCatalogEffectiveEmploymentRatio() != null ? String.valueOf(entity.getOcaCatalogEffectiveEmploymentRatio()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaCatalogEffectiveEmploymentRatioKey, exportVisibilityListDto);
  }
  private void createCellForOcaCatalogRemainingAvailableAmount(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getOcaCatalogRemainingAvailableAmount() != null ? String.valueOf(entity.getOcaCatalogRemainingAvailableAmount()) : "";
    this.csvExportBuilder.AddCellValue(value, OcaCatalogRemainingAvailableAmountKey, exportVisibilityListDto);
  }

  private void createCellForGmoic(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = String.valueOf(entity.getGrossMoic());
    this.csvExportBuilder.AddCellValue(value, GMOIC, exportVisibilityListDto);
  }

  private void createCellForTotVal(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = String.valueOf(entity.getTotalValue());
    this.csvExportBuilder.AddCellValue(value, TOT_VAL, exportVisibilityListDto);
  }

  private void createCellForNav(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getNav() != null ? String.valueOf(entity.getNav()) : "";
    this.csvExportBuilder.AddCellValue(value, NAV, exportVisibilityListDto);
  }

  private void createCellForUnrPtfGl(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getUnrealizedPtfGL() != null ? String.valueOf(entity.getUnrealizedPtfGL()) : "";
    this.csvExportBuilder.AddCellValue(value, UNR_PTF_GL, exportVisibilityListDto);
  }

  private void createCellForRePtfGl(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getRealizedPtfGL() != null ? String.valueOf(entity.getRealizedPtfGL()) : "";
    this.csvExportBuilder.AddCellValue(value, RE_PTF_GL, exportVisibilityListDto);
  }

  private void createCellForUnrVal(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = String.valueOf(entity.getUnrealizedValue());
    this.csvExportBuilder.AddCellValue(value, UNR_VAL, exportVisibilityListDto);
  }

  private void createCellForReVal(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = String.valueOf(entity.getRealizedValue());
    this.csvExportBuilder.AddCellValue(value, RE_VAL, exportVisibilityListDto);
  }

  private void createCellForInvCap(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getInvestedCapital() != null ? String.valueOf(entity.getInvestedCapital()) : "";
    this.csvExportBuilder.AddCellValue(value, INV_CAP, exportVisibilityListDto);
  }

  private void createCellForNetIrr(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getNetIrr() != null ? String.valueOf(entity.getNetIrr()) : "";
    this.csvExportBuilder.AddCellValue(value, NET_IRR, exportVisibilityListDto);
  }

  private void createCellForTvpi(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getTvpi() != null
            ? String.valueOf(entity.getFundPerformance().getTvpi())
            : "";
    this.csvExportBuilder.AddCellValue(value, TVPI, exportVisibilityListDto);
  }

  private void createCellForRvpi(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getRvpi() != null
            ? String.valueOf(entity.getFundPerformance().getRvpi())
            : "";
    this.csvExportBuilder.AddCellValue(value, RVPI, exportVisibilityListDto);
  }

  private void createCellForDpi(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getDpi() != null
            ? String.valueOf(entity.getFundPerformance().getDpi())
            : "";
    this.csvExportBuilder.AddCellValue(value, DPI, exportVisibilityListDto);
  }

  private void createCellForResVal(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getResidualValue() != null
            ? String.valueOf(entity.getFundPerformance().getResidualValue())
            : "";
    this.csvExportBuilder.AddCellValue(value, RES_VAL, exportVisibilityListDto);
  }

  private void createCellForDist(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getDistributed() != null
            ? String.valueOf(entity.getFundPerformance().getDistributed())
            : "";
    this.csvExportBuilder.AddCellValue(value, DIST, exportVisibilityListDto);
  }

  private void createCellForPaidIn(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFundPerformance().getPaidIn() != null
            ? String.valueOf(entity.getFundPerformance().getPaidIn())
            : "";
    this.csvExportBuilder.AddCellValue(value, PAID_IN, exportVisibilityListDto);
  }

  private void createCellForCommitment(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = String.valueOf(entity.getTotalCommitment());
    this.csvExportBuilder.AddCellValue(value, COMMITMENT, exportVisibilityListDto);
  }

  private void createCellForStatus(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getFundStatusParameter() != null ? entity.getFundStatusParameter().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, STATUS, exportVisibilityListDto);
  }

  private void createCellForName(
      FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getName() != null ? entity.getName() : "";
    this.csvExportBuilder.AddCellValue(value, NAME, exportVisibilityListDto);
  }
  private void createCellForPreLiquidationOpeningDate(
          FundGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    String formattedValue ="";
    if(entity.getPreLiquidationOpeningDate()!=null)
    {
      formattedValue=format.format( entity.getPreLiquidationOpeningDate());
    }
    this.csvExportBuilder.AddCellValue(formattedValue, PreLiquidationOpeningDateKey, exportVisibilityListDto);
  }
}
