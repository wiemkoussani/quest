import { WindowConfig } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { noop } from 'rxjs';
import { SelectItem } from 'primeng/api';
import { AllocationTypeEnum } from './models/allocation-type-enum';
import { TranslateService } from '@ngx-translate/core';

export const NOTICES_DIALOG_CONFIG: WindowConfig = {
  width: 1000,
};

export const ADD_DRAWDOWN_CONFIG: WindowConfig = {
  width: 700,
};

export const NOTICE_REPORT_CONFIG: WindowConfig = {
  width: 1000,
};

export const NOTICE_TEMPLATE_CONFIG: WindowConfig = {
  width: 700,
};

export const ALLOCATION_TYPES: SelectItem[] = [
  { label: '% of commitment', value: AllocationTypeEnum.PERCENTAGE_OF_COMMITMENT },
  { label: '% of drawn commitment', value: AllocationTypeEnum.PERCENTAGE_OF_DRAWN_COMMITMENT },
  { label: '% of remaining commitment', value: AllocationTypeEnum.PERCENTAGE_OF_REMAINING_COMMITMENT },
  { label: 'Manually', value: AllocationTypeEnum.MANUALLY },
];

export const NOTICE_TYPES: SelectItem[] = [
  { label: 'Drawdown', value: 'DRAWDOWN' },
  { label: 'Distribution', value: 'DISTRIBUTION' },
];

export const MONTH_BY_ORDER: Map<number, string> = new Map<number, string>([
  [0, 'January'],
  [1, 'February'],
  [2, 'Mars'],
  [3, 'April'],
  [4, 'May'],
  [5, 'June'],
  [6, 'July'],
  [7, 'August'],
  [8, 'September'],
  [9, 'October'],
  [10, 'November'],
  [11, 'December'],
]);

export enum InputDataTypeEnum {
  TEXT = 'TEXT',
  NUMBER = 'NUMBER',
}

export class TableConfig {
  public static getNoticeTableColumns = (isGlobal: boolean, translate: TranslateService): TableColumn[] => {
    let translateData: any;
    translate.get('NOTICE').subscribe((data) => {
      translateData = data;
    });
    let tableColumns = [
      new TableColumn(translateData.SUBJECT, 'subject', 'subject'),
      new TableColumn(translateData.ISSUE_DATE, 'issueDate', 'issueDate'),
      new TableColumn(translateData.DUE_DATE, 'duedate', 'dueDate'),
    ];
    isGlobal == true ? tableColumns.splice(1, 0, new TableColumn('Fund', 'fund.shortName', 'fund')) : noop();
    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('subject', 'subject');
    fieldMapping.set('issueDate', 'issueDate');
    fieldMapping.set('duedate', 'dueDate');
    fieldMapping.set('fund.name', 'shortName');

    return fieldMapping;
  }
}
