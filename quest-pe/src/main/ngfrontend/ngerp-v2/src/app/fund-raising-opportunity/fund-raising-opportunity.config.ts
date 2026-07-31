import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const FUND_RAISING_OPPORTUNITY_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: '',
};

export const FUND_RAISING_OPPORTUNITY_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(50),
  title: 'Add FundRaising Opportunity',
};

export class TableConfig {
  public static fundName: string = 'FUNDRAISING.TABLE.FUND_NAME';
  public static investor: string = 'FUNDRAISING.TABLE.INVESTOR';
  public static investorVehicle: string = 'FUNDRAISING.TABLE.VEHICLE';
  public static temp: string = 'FUNDRAISING.TABLE.TEMP';
  public static fundRaisingStatus: string = 'FUNDRAISING.TABLE.FUNDRAISING_STATUS';
  public static amount: string = 'FUNDRAISING.TABLE.AMOUNT';
  public static leads: string = 'FUNDRAISING.TABLE.LEADS';
  public static nextAction: string = 'FUNDRAISING.TABLE.NEXT_ACTION';

  public static getFundRaisingTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.fundName,
        'fundName.shortName',
        'fund',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.fundName),
      ),
      new TableColumn(
        this.investor,
        'investor.investorEntity.summary.name',
        'investor',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.investor),
      ),
      new TableColumn(
        this.investorVehicle,
        'investorVehicle.name',
        'investorVehicle',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.investorVehicle),
      ),
      new TableColumn(
        this.temp,
        'temperature.value',
        'temp',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.temp),
      ),
      new TableColumn(
        this.fundRaisingStatus,
        'fundRaisingStatus.value',
        'status',
        null,
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.fundRaisingStatus),
      ),
      new TableColumn(
        this.amount,
        'amount',
        'amount',
        null,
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
        this.leads,
        'source.firstName',
        'source',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.leads),
      ),
      new TableColumn(
        this.nextAction,
        'actions.actionDate',
        'actionDate',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.nextAction),
      ),
    ];
  }
  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('fundName.shortName', 'fundName.name');
    fieldMapping.set('investor.investorEntity.summary.name', 'investor.investorEntity.name');
    fieldMapping.set('investorVehicle.name', 'investorVehicle.name');
    fieldMapping.set('temperature.value', 'temperature.value');
    fieldMapping.set('fundRaisingStatus.value', 'fundRaisingStatus.value');
    fieldMapping.set('amount', 'amount');
    fieldMapping.set('source.firstName', 'source');
    fieldMapping.set('actions.actionDate', 'nextActionDate');

    return fieldMapping;
  };
}
