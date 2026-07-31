import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { NumberFormatPipe } from 'utils-lib';
import { FooterFieldConfig } from 'models-lib';
import { CONFIG as config } from 'src/environments/config';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class TableConfig {
  public static fund = 'CAPITAL_CALL.TABLE.FUND';
  public static date = 'CAPITAL_CALL.TABLE.DATE';
  public static investor = 'CAPITAL_CALL.TABLE.INVESTOR';
  public static typeCasheflow = 'CAPITAL_CALL.TABLE.TYPE_CASHFLOW';
  public static amount = 'CAPITAL_CALL.TABLE.AMOUNT';
  public static description = 'CAPITAL_CALL.TABLE.DESCRIPTION';

  public static getCCDTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.fund,
        'fund.shortName',
        'fund',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fund),
      ),
      new TableColumn(
        this.date,
        'date',
        'date',
        'date-col',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.date),
      ),
      new TableColumn(
        this.investor,
        'investor.investorEntity.name',
        'investor',
        'investor.name',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.investor),
      ),
      new TableColumn(
        this.typeCasheflow,
        'typeCashflow.code',
        'typeCashflow',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.typeCasheflow),
      ),
      new TableColumn(
        this.amount,
        'amount',
        'amount',
        'amount',
        new NumberFormatPipe(config),
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.amount),
      ),
      new TableColumn(
        this.description,
        'description',
        'description',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.description),
      ),
    ];
  }

  public static getFooterConfig(): Partial<FooterFieldConfig>[] {
    return [{ template: 'amount', field: 'totalAmount', formatter: new NumberFormatPipe(config) }];
  }

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('fund.shortName', 'fund.name');
    fieldMapping.set('date', 'date');
    fieldMapping.set('investor.investorEntity.name', 'investor.investorEntity.name');
    fieldMapping.set('typeCashflow.code', 'typeCashflow.code');
    fieldMapping.set('amount', 'amount');
    fieldMapping.set('description', 'description');
    return fieldMapping;
  };
}
