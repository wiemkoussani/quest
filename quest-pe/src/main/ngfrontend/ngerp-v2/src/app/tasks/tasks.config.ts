import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';

export const CHECKLISTS_CONFIG: WindowConfig = {
  width: 1000,
  title: 'CHECKLISTS',
};

export const DELIVERABLE_TASKS_PREVALIDATION_CONFIG: WindowConfig = {
  width: 700,
  title: 'Task validation',
};

export const DELIVERABLE_TASKS_VALIDATION_CONFIG: WindowConfig = {
  width: 1600,
  title: 'Task validation',
  fullScreen: true,
};

export const DELIVERABLE_TASKS_CONFLICTS_CONFIG: WindowConfig = {
  width: 500,
  title: 'Conflicts resolution',
};

export const RBAC_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 200, 500),
  title: 'Requested Configuration',
};

export class TableConfig {
  public static getManualTaskTableColumns = (translate: TranslateService): TableColumn[] => {
    let translateData: any;
    translate.get('TABLE').subscribe((data) => {
      translateData = data;
    });
    let tableColumns = [
      new TableColumn(translateData.DEADLINE, 'deadlineDate', 'Date'),
      new TableColumn(translateData.SUBJECT, 'subject', 'Subject'),
      new TableColumn('Description', 'description', 'Description'),
      new TableColumn(translateData.ASSIGNEE, 'assignees.firstName', 'Assignees'),
      new TableColumn(translateData.STATUS, 'status', 'Status'),
    ];
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('deadlineDate', 'deadlineDate');
    fieldMapping.set('assignees.firstName', 'assignees');
    fieldMapping.set('subject', 'subject');
    fieldMapping.set('description', 'description');

    return fieldMapping;
  }
}
