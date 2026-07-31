package com.africinvest.erp.service.impl.exportExcelCSV.actionPlan;

import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.RegexConstants;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActionPlanCellBuilder implements ICellBuilder<ESGActionPlan> {

  public static final String COMPANY = "ACTION_PLAN.TABLE.COMPANY";
  public static final String DELIVERABLE = "ACTION_PLAN.TABLE.DELIVERABLE";
  public static final String PERFORMANCE_STANDARD = "ACTION_PLAN.TABLE.PERFORMANCE_STANDARD";
  public static final String CORRECTIVE_ACTION = "ACTION_PLAN.TABLE.CORRECTIVE_ACTION";
  public static final String SEVERITY = "ACTION_PLAN.TABLE.SEVERITY";
  public static final String PROGRESS = "ACTION_PLAN.TABLE.PROGRESS";
  public static final String RESPONSIBLE_CATEGORY = "ACTION_PLAN.TABLE.RESPONSIBLE_CATEGORY";
  public static final String COMPLETION_INDICATOR = "ACTION_PLAN.TABLE.COMPLETION_INDICATOR";
  public static final String START_DATE = "ACTION_PLAN.TABLE.START_DATE";
  public static final String PLANNED_COMPLETION_DATE = "ACTION_PLAN.TABLE.PLANNED_COMPLETION_DATE";
  public static final String LAST_REVIEW_DATE = "ACTION_PLAN.TABLE.LAST_REVIEW_DATE";
  public static final String COMMENT = "ACTION_PLAN.TABLE.COMMENT";
  public static final String ACTION_PLAN_CATEGORY = "ACTION_PLAN.TABLE.ACTION_PLAN_CATEGORY";
  public static final String FINDING = "ACTION_PLAN.TABLE.FINDING";
  public static final String SITE_OR_COUNTRY = "ACTION_PLAN.TABLE.SITE_OR_COUNTRY";
  public static final String ISSUE = "ACTION_PLAN.TABLE.ISSUE";
  public static final String RESOURCES_OP = "ACTION_PLAN.TABLE.RESOURCES_OP";
  public static final String RESOURCES_CAP = "ACTION_PLAN.TABLE.RESOURCES_CAP";
  private final IExportBuilder csvExportBuilder;


  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForCompany(entity, exportVisibilityListDto);
    createCellForDeliverable(entity, exportVisibilityListDto);
    createCellForPerformanceStandard(entity, exportVisibilityListDto);
    createCellForCorrectiveAction(entity, exportVisibilityListDto);
    createCellForSeverity(entity, exportVisibilityListDto);
    createCellForProgress(entity, exportVisibilityListDto);
    createCellForResponsibleCategory(entity, exportVisibilityListDto);
    createCellForCompletionIndicator(entity, exportVisibilityListDto);
    createCellForStartDate(entity, exportVisibilityListDto);
    createCellForPlannedCompletionDate(entity, exportVisibilityListDto);
    createCellForLastReviewDate(entity, exportVisibilityListDto);
    createCellForComment(entity, exportVisibilityListDto);
    createCellForActionPlanCategory(entity, exportVisibilityListDto);
    createCellForFinding(entity, exportVisibilityListDto);
    createCellForSiteOrCountry(entity, exportVisibilityListDto);
    createCellForIssue(entity, exportVisibilityListDto);
    createCellForResourcesOp(entity, exportVisibilityListDto);
    createCellForResourcesCap(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForResourcesCap(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        entity.getResourcesCapEx().toString(), RESOURCES_CAP, exportVisibilityListDto);
  }

  private void createCellForIssue(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(entity.getIssue(), ISSUE, exportVisibilityListDto);
  }

  private void createCellForResourcesOp(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        entity.getResourcesOpEx().toString(), RESOURCES_OP, exportVisibilityListDto);
  }

  private void createCellForSiteOrCountry(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        entity.getConcernedCountry() != null ? entity.getConcernedCountry().getGenericName() : "",
        SITE_OR_COUNTRY,
        exportVisibilityListDto);
  }

  private void createCellForFinding(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getFinding()), FINDING, exportVisibilityListDto);
  }

  private void createCellForActionPlanCategory(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getActionPlanCategory() != null ? entity.getActionPlanCategory().getValue() : "";
    this.csvExportBuilder.AddCellValue(value, ACTION_PLAN_CATEGORY, exportVisibilityListDto);
  }

  private void createCellForComment(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String comment = "";
    if (entity.getComment() != null) {
      org.jsoup.nodes.Document doc = Jsoup.parse(entity.getComment());
      comment = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    }
    this.csvExportBuilder.AddCellValue(comment, COMMENT, exportVisibilityListDto);
  }

  private void createCellForLastReviewDate(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getReviewDate()), LAST_REVIEW_DATE, exportVisibilityListDto);
  }

  private void createCellForPlannedCompletionDate(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getPlannedCompletionDate()),
        PLANNED_COMPLETION_DATE,
        exportVisibilityListDto);
  }

  private void createCellForStartDate(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getPlannedStartDate()), START_DATE, exportVisibilityListDto);
  }

  private void createCellForCompletionIndicator(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    String value =
        entity.getCompletionIndicator() == null ? "" : entity.getCompletionIndicator().getValue();
    this.csvExportBuilder.AddCellValue(value, COMPLETION_INDICATOR, exportVisibilityListDto);
  }

  private void createCellForResponsibleCategory(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getOtherResponsible()),
        RESPONSIBLE_CATEGORY,
        exportVisibilityListDto);
  }

  private void createCellForProgress(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {

    this.csvExportBuilder.AddCellValue(
        String.valueOf(entity.getProgress()), PROGRESS, exportVisibilityListDto);
  }

  private void createCellForSeverity(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getSeverity() == null ? "" : entity.getSeverity().getValue();

    this.csvExportBuilder.AddCellValue(value, SEVERITY, exportVisibilityListDto);
  }

  private void createCellForCorrectiveAction(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String correctiveAction = "";
    if (entity.getCorrectiveAction() != null) {
      org.jsoup.nodes.Document doc = Jsoup.parse(entity.getCorrectiveAction());
      correctiveAction = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    }
    this.csvExportBuilder.AddCellValue(
        correctiveAction, CORRECTIVE_ACTION, exportVisibilityListDto);
  }

  private void createCellForPerformanceStandard(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getStandardPerformance() == null
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getStandardPerformance().getValue());
    this.csvExportBuilder.AddCellValue(value, PERFORMANCE_STANDARD, exportVisibilityListDto);
  }

  private void createCellForDeliverable(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    this.csvExportBuilder.AddCellValue(
        entity.getDeliverable(), DELIVERABLE, exportVisibilityListDto);
  }

  private void createCellForCompany(
      ESGActionPlan entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String companyName =
        (entity.getCompany() == null || entity.getCompany().getName() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(entity.getCompany().getName());
    this.csvExportBuilder.AddCellValue(companyName, COMPANY, exportVisibilityListDto);
  }
}
