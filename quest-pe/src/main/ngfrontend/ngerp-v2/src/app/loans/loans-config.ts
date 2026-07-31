import { TranslateService } from '@ngx-translate/core';
import { TableColumn } from '../utils/models/table-column';
import { WindowConfig } from 'window-lib';
import { SelectItem } from 'primeng/api';
import { noop } from 'rxjs';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const LOANS_DIALOG_CONFIG: WindowConfig = {
  width: 1000,
};

export const LOANS_SIMULATION_CONFIG: WindowConfig = {
  width: 1000,
};

export const VALUATION_CONFIG: WindowConfig = {
  width: 550,
};

export const LOANS_CONFIG: WindowConfig = {
  width: 500,
};

export const LOAN_TYPES: SelectItem[] = [
  { label: 'Linear', value: 'LINEAR' },
  {
    label: 'Constant',
    value: 'CONSTANT',
  },
  { label: 'Bullet', value: 'BULLET' },
];

const type = 'type';

export class TableConfig {
  public static loanName = 'LOANS.TABLE.LOAN_NAME';
  public static amount = 'LOANS.TABLE.AMOUNT';
  public static evaluate = 'LOANS.TABLE.EVALUATE';
  public static type = 'LOANS.TABLE.TYPE';
  public static duration = 'LOANS.TABLE.DURATION';
  public static periodicity = 'LOANS.TABLE.PERIODICITY';
  public static interests = 'LOANS.TABLE.INTERESTS';
  public static beneficiary = 'LOANS.TABLE.BENEFICIARY';

  public static getLoanTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.beneficiary,
        'company.shortName',
        'beneficiary',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.beneficiary),
      ),
      new TableColumn(
        this.loanName,
        'name',
        'name',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.loanName),
      ),
      new TableColumn(
        this.amount,
        'amount',
        'amount',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.amount),
      ),
      new TableColumn(
        this.evaluate,
        'ratePercentage',
        'rate',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.evaluate),
      ),
      new TableColumn(
        this.type,
        'type',
        'type',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.type),
      ),
      new TableColumn(
        this.duration,
        'duration',
        'duration',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.duration),
      ),
      new TableColumn(
        this.periodicity,
        'periodicity',
        'periodicity',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.periodicity),
      ),
      new TableColumn(
        this.interests,
        'totalInterests',
        'totalInterests',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.interests),
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('name', 'name');
    fieldMapping.set('amount', 'amount');
    fieldMapping.set('ratePercentage', 'ratePercentage');
    fieldMapping.set('type', 'type');
    fieldMapping.set('duration', 'duration');
    fieldMapping.set('periodicity', 'periodicity');
    fieldMapping.set('totalInterests', 'totalInterests');
    fieldMapping.set('company.shortName', 'company.shortName');

    return fieldMapping;
  }
}
