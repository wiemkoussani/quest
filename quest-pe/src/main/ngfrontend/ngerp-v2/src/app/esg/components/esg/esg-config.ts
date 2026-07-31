import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../../../utils/models/table-column';
import { noop } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

export const ADD_ACTION_PLAN_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
};
export const EDIT_ACTION_PLAN_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
};
export const ADD_ACTION_PLAN_HISTORY_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
  title: 'Add Action Plan History',
};
export const EDIT_ACTION_PLAN_HISTORY_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
  title: 'Edit Action Plan History',
};
export const ACTION_PLAN_HISTORY_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(60),
  title: 'Action Plan History',
};

export class TableConfig {
  static COMPANY = 'ACTION_PLAN.TABLE.COMPANY';
  static DELIVERABLE = 'ACTION_PLAN.TABLE.DELIVERABLE';
  static PERFORMANCE_STANDARD = 'ACTION_PLAN.TABLE.PERFORMANCE_STANDARD';
  static CORRECTIVE_ACTION = 'ACTION_PLAN.TABLE.CORRECTIVE_ACTION';
  static SEVERITY = 'ACTION_PLAN.TABLE.SEVERITY';
  static PROGRESS = 'ACTION_PLAN.TABLE.PROGRESS';
  static RESPONSIBLE_CATEGORY = 'ACTION_PLAN.TABLE.RESPONSIBLE_CATEGORY';
  static COMPLETION_INDICATOR = 'ACTION_PLAN.TABLE.COMPLETION_INDICATOR';
  static START_DATE = 'ACTION_PLAN.TABLE.START_DATE';
  static PLANNED_COMPLETION_DATE = 'ACTION_PLAN.TABLE.PLANNED_COMPLETION_DATE';
  static LAST_REVIEW_DATE = 'ACTION_PLAN.TABLE.LAST_REVIEW_DATE';
  static COMMENT = 'ACTION_PLAN.TABLE.COMMENT';
  static ACTION_PLAN_CATEGORY = 'ACTION_PLAN.TABLE.ACTION_PLAN_CATEGORY';
  static FINDING = 'ACTION_PLAN.TABLE.FINDING';
  static SITE_OR_COUNTRY = 'ACTION_PLAN.TABLE.SITE_OR_COUNTRY';
  static ISSUE = 'ACTION_PLAN.TABLE.ISSUE';
  static RESOURCES_OP = 'ACTION_PLAN.TABLE.RESOURCES_OP';
  static RESOURCES_CAP = 'ACTION_PLAN.TABLE.RESOURCES_CAP';

  public static getOtherActionPlansTableColumns(toggle: FeatureToggleService) {
    return [
      new TableColumn(
        this.COMPANY,
        'company.shortName',
        'companyShortName',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.COMPANY),
      ),
      new TableColumn(
        this.ACTION_PLAN_CATEGORY,
        'actionPlanCategory.value',
        'actionPlanCategory',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.ACTION_PLAN_CATEGORY),
      ),
      new TableColumn(
        this.FINDING,
        'finding',
        'finding',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.FINDING),
      ),
      new TableColumn(
        this.PERFORMANCE_STANDARD,
        'standardPerformance.value',
        'standardPerformance',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.PERFORMANCE_STANDARD),
      ),
      new TableColumn(
        this.SEVERITY,
        'severity.value',
        'severity',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.SEVERITY),
      ),
      new TableColumn(
        this.SITE_OR_COUNTRY,
        'concernedCountry',
        'concernedCountry',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.SITE_OR_COUNTRY),
      ),
      new TableColumn(
        this.CORRECTIVE_ACTION,
        'correctiveAction',
        'correctiveAction',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.CORRECTIVE_ACTION),
      ),
      new TableColumn(
        this.ISSUE,
        'issue',
        'issue',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.ISSUE),
      ),
      new TableColumn(
        this.RESPONSIBLE_CATEGORY,
        'responsibleNames',
        'responsiblesNames',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.RESPONSIBLE_CATEGORY),
      ),
      new TableColumn(
        this.COMPLETION_INDICATOR,
        'completionIndicator.value',
        'completionIndicator',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.COMPLETION_INDICATOR),
      ),
      new TableColumn(
        this.START_DATE,
        'plannedStartDate',
        'startDate',
        'date-col',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.START_DATE),
      ),
      new TableColumn(
        this.DELIVERABLE,
        'deliverable',
        'deliverable',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.DELIVERABLE),
      ),
      new TableColumn(
        this.PLANNED_COMPLETION_DATE,
        'plannedCompletionDate',
        'completionDate',
        'date-col',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.PLANNED_COMPLETION_DATE),
      ),
      new TableColumn(
        this.RESOURCES_OP,
        'resourcesOpEx',
        'resourcesOpEx',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.RESOURCES_OP),
      ),
      new TableColumn(
        this.RESOURCES_CAP,
        'resourcesCapEx',
        'resourcesCapEx',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.RESOURCES_CAP),
      ),
      new TableColumn(
        this.PROGRESS,
        'progress',
        'progress',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.PROGRESS),
      ),
      new TableColumn(
        this.LAST_REVIEW_DATE,
        'reviewDate',
        'state',
        'date-col',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.LAST_REVIEW_DATE),
      ),
      new TableColumn(
        this.COMMENT,
        'comment',
        'comment',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.COMMENT),
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map();
    // fieldMapping.set('plannedCompletionDateState','reviewDate');
    fieldMapping.set('reviewDate', 'reviewDate');
    fieldMapping.set('company.shortName', 'company.shortName');
    fieldMapping.set('deliverable', 'deliverable');
    fieldMapping.set('standardPerformance.value', 'standardPerformance.value');
    fieldMapping.set('correctiveAction', 'correctiveAction');
    fieldMapping.set('severity.value', 'severity.value');
    fieldMapping.set('progress', 'progress');
    fieldMapping.set('responsiblesNames', 'responsiblesNames');
    fieldMapping.set('completionIndicator.value', 'completionIndicator.value');
    fieldMapping.set('plannedStartDate', 'plannedStartDate');
    fieldMapping.set('plannedCompletionDate', 'plannedCompletionDate');
    fieldMapping.set('comment', 'comment');
    fieldMapping.set('finding', 'finding');
    fieldMapping.set('concernedCountry', 'concernedCountry');
    fieldMapping.set('issue', 'issue');
    fieldMapping.set('resourcesOpEx', 'resourcesOpEx');
    fieldMapping.set('actionPlanCategory.value', 'actionPlanCategory.value');
    return fieldMapping;
  }
}
