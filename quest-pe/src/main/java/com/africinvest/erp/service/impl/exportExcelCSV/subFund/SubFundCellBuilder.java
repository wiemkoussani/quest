package com.africinvest.erp.service.impl.exportExcelCSV.subFund;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SubFundCellBuilder  implements ICellBuilder<SubFundDto> {

    public static final String FundNameKey =
            "LIBERATION.FUNDNAME";

    public static final String ReleaseYearKey =
            "LIBERATION.RELEASEYEAR";

    public static final String UsageEndDateKey =
            "LIBERATION.USAGEENDDATE";

    public static final String RepaymentStartDateKey =
            "LIBERATION.REPAYMENTSTARTDATE";

    public static final String ReleasedAmountKey =
            "LIBERATION.RELEASEDAMOUNT";

    public static final String ReimbursedAmountKey =
            "LIBERATION.REIMBURSED_AMOUNT";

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
    private final IExportBuilder csvExportBuilder;

    @Override
    public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
        return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);    }



    @Override
    public List<String> createCellsValue(SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {

        createCellForFundName(entity, exportVisibilityListDto);
        createCellForReleaseYear(entity, exportVisibilityListDto);
        createCellForReleasedAmount(entity, exportVisibilityListDto);
        createCellForReimbursedAmount(entity, exportVisibilityListDto);
        createCellForUsageEndDate(entity, exportVisibilityListDto);
        createCellForRepaymentStartDate(entity, exportVisibilityListDto);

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
    private void createCellForFundName(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getFund()!=null && entity.getFund().getName() != null ? entity.getFund().getName(): "";
        this.csvExportBuilder.AddCellValue(value, FundNameKey, exportVisibilityListDto);
    }
    private void createCellForReleaseYear(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getReleaseYear() != null ? String.valueOf(entity.getReleaseYear()) : "";
        this.csvExportBuilder.AddCellValue(value, ReleaseYearKey, exportVisibilityListDto);
    }
    private void createCellForReleasedAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getReleasedAmount() == null)
                ? ""
                : ExportUtils.csvInjectionProtection(
                df.format(entity.getReleasedAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' '));

        this.csvExportBuilder.AddCellValue(value, ReleasedAmountKey, exportVisibilityListDto);
    }
    private void createCellForReimbursedAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getReimbursedAmount() == null)
                ? ""
                : ExportUtils.csvInjectionProtection(
                df.format(entity.getReimbursedAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' '));


        this.csvExportBuilder.AddCellValue(value, ReimbursedAmountKey, exportVisibilityListDto);
    }
    private void createCellForUsageEndDate(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        String formattedValue ="";
        if(entity.getUsageEndDate()!=null)
        {
            formattedValue=format.format( entity.getUsageEndDate());
        }
        this.csvExportBuilder.AddCellValue(formattedValue, UsageEndDateKey, exportVisibilityListDto);
    }
    private void createCellForRepaymentStartDate(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        String formattedValue ="";
        if(entity.getRepaymentStartDate()!=null)
        {
            formattedValue=format.format( entity.getRepaymentStartDate());
        }
        this.csvExportBuilder.AddCellValue(formattedValue, RepaymentStartDateKey, exportVisibilityListDto);
    }


    private void createCellForRegulatoryMinEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getRegulatoryMinEmploymentRatio()!=null  ? entity.getRegulatoryMinEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, RegulatoryMinEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForRegulatoryMinEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getRegulatoryMinEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getRegulatoryMinEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, RegulatoryMinEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForRegulatoryEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getRegulatoryEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getRegulatoryEffectiveEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, RegulatoryEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForRegulatoryEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getRegulatoryEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getRegulatoryEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, RegulatoryEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForRegulatoryRemainingToInvestAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getRegulatoryRemainingToInvestAmount() == null)
                ? ""
                :
                df.format(entity.getRegulatoryRemainingToInvestAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, RegulatoryRemainingToInvestAmountKey, exportVisibilityListDto);
    }
    private void createCellForFiscalMinEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getFiscalMinEmploymentRatio()!=null  ? entity.getFiscalMinEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, FiscalMinEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForFiscalMinEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFiscalMinEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getFiscalMinEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FiscalMinEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForFiscalEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFiscalEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getFiscalEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FiscalEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForFiscalEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFiscalEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getFiscalEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FiscalEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForFiscalRemainingToInvestAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFiscalRemainingToInvestAmount() == null)
                ? ""
                :
                df.format(entity.getFiscalRemainingToInvestAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FiscalRemainingToInvestAmountKey, exportVisibilityListDto);
    }

    private void createCellForOffCatalogMaxEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getOffCatalogMaxEmploymentRatio()!=null  ? entity.getOffCatalogMaxEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, OffCatalogMaxEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOffCatalogMaxEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOffCatalogMaxEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getOffCatalogMaxEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OffCatalogMaxEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOffCatalogEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOffCatalogEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOffCatalogEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OffCatalogEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOffCatalogEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOffCatalogEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOffCatalogEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OffCatalogEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOffCatalogRemainingAvailableAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOffCatalogRemainingAvailableAmount() == null)
                ? ""
                :
                df.format(entity.getOffCatalogRemainingAvailableAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OffCatalogRemainingAvailableAmountKey, exportVisibilityListDto);
    }

    private void createCellForFreeMaxEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getFreeMaxEmploymentRatio()!=null  ? entity.getFreeMaxEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, FreeMaxEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForFreeMaxEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFreeMaxEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getFreeMaxEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FreeMaxEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForFreeEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFreeEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getFreeEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FreeEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForFreeEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFreeEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getFreeEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FreeEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForFreeRemainingAvailableAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getFreeRemainingAvailableAmount() == null)
                ? ""
                :
                df.format(entity.getFreeRemainingAvailableAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, FreeRemainingAvailableAmountKey, exportVisibilityListDto);
    }

    private void createCellForOcaMaxEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getOcaMaxEmploymentRatio()!=null  ? entity.getOcaMaxEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, OcaMaxEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOcaMaxEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaMaxEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getOcaMaxEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaMaxEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOcaEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOcaEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOcaEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOcaEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOcaRemainingAvailableAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaRemainingAvailableAmount() == null)
                ? ""
                :
                df.format(entity.getOcaRemainingAvailableAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaRemainingAvailableAmountKey, exportVisibilityListDto);
    }


    private void createCellForOcaCatalogMaxEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        String value = entity.getOcaCatalogMaxEmploymentRatio()!=null  ? entity.getOcaCatalogMaxEmploymentRatio(): "";
        this.csvExportBuilder.AddCellValue(value, OcaCatalogMaxEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOcaCatalogMaxEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaCatalogMaxEmploymentAmount() == null)
                ? ""
                :
                df.format(entity.getOcaCatalogMaxEmploymentAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaCatalogMaxEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOcaCatalogEffectiveEmploymentAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaCatalogEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOcaCatalogEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaCatalogEffectiveEmploymentAmountKey, exportVisibilityListDto);
    }
    private void createCellForOcaCatalogEffectiveEmploymentRatio(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaCatalogEffectiveEmploymentRatio() == null)
                ? ""
                :
                df.format(entity.getOcaCatalogEffectiveEmploymentRatio()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaCatalogEffectiveEmploymentRatioKey, exportVisibilityListDto);
    }
    private void createCellForOcaCatalogRemainingAvailableAmount(
            SubFundDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

        String value =(entity.getOcaCatalogRemainingAvailableAmount() == null)
                ? ""
                :
                df.format(entity.getOcaCatalogRemainingAvailableAmount()).replace('\u202F', ' ')
                        .replace('\u00A0', ' ');

        this.csvExportBuilder.AddCellValue(value, OcaCatalogRemainingAvailableAmountKey, exportVisibilityListDto);
    }
}
