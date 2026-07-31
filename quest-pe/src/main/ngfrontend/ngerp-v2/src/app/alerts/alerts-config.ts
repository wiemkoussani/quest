import { WindowConfig } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
//let translate:TranslateService;
export const ADD_ALERT_CONFIG: WindowConfig = {
  width: 600,
  title: 'ALERT.ALERTS.ADD_REMINDER', // Initialize title with an empty string
};

export const CHRONOLOGICAL_TYPES = [
  { label: 'All Reminders', value: 'all' },
  { label: 'Previous Reminders', value: 'previous' },
  { label: 'Upcoming Reminders', value: 'upComing' },
];

export const NOTIFICATION_STATUS = [
  { label: 'All', value: 'ALL' },
  { label: 'Unread', value: 'UNREAD' },
  { label: 'Read', value: 'READ' },
];

export class TableConfig {
  public static getAlertsTableColumns = (translate: TranslateService): TableColumn[] => {
    let translateData: any;
    translate.get('TABLE').subscribe((data) => {
      translateData = data;
    });
    let alertTableColumns: TableColumn[] = [
      new TableColumn('Type', 'type.value', 'type'),
      new TableColumn(translateData.START_DATE, 'startDate', 'startDate'),
      new TableColumn(translateData.END_DATE, 'endDate', 'endDate'),
      new TableColumn(translateData.REMINDER_BEFORE, 'reminderBefore', 'reminder'),
      new TableColumn('Description', 'description', 'description'),
    ];

    return alertTableColumns;
  };

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('type.value', 'type.value');
    fieldMapping.set('startDate', 'startDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('reminderBefore', 'reminderBefore');
    fieldMapping.set('description', 'description');

    return fieldMapping;
  };
}
