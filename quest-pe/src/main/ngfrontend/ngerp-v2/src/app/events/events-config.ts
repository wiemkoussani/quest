import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { FundRaisingEvent } from './models/fund-raising-event';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export const EVENTS_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(43),
};
export class TableConfig {
  public static type = 'EVENT.TABLE.EVENT_TYPE';
  public static subject = 'EVENT.TABLE.SUBJECT';
  public static startDate = 'EVENT.TABLE.START_DATE';
  public static endDate = 'EVENT.TABLE.END_DATE';
  public static location = 'EVENT.TABLE.LOCATION';
  public static internalParticipants = 'EVENT.TABLE.INTERNAL_PARTICIPANTS';
  public static targetInvestors = 'EVENT.TABLE.TARGET_INVESTORS';
  public static fundName = 'EVENT.TABLE.FUND_NAME';
  public static getEventTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.type,
        'eventType.value',
        'eventType',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.type),
      ),
      new TableColumn(
        this.subject,
        'eventName',
        'eventName',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.subject),
      ),
      new TableColumn(
        this.startDate,
        'startDate',
        'startDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.startDate),
      ),
      new TableColumn(
        this.endDate,
        'endDate',
        'endDate',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.endDate),
      ),
      new TableColumn(
        this.location,
        'eventLocations.name',
        'location',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.location),
      ),
      new TableColumn(
        this.internalParticipants,
        'users.firstName',
        'users',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.internalParticipants),
      ),
      new TableColumn(
        this.targetInvestors,
        'targetInvestors.investorEntity.name',
        'targetInvestors',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.targetInvestors),
      ),
      new TableColumn(
        this.fundName,
        'funds.name',
        'fundName',
        null,
        null,
        null,
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.fundName),
      ),
    ];
  }

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('eventType.value', 'eventType.value');
    fieldMapping.set('eventName', 'eventName');
    fieldMapping.set('startDate', 'startDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('eventLocations.name', 'location');
    fieldMapping.set('users.firstName', 'users');
    fieldMapping.set('targetInvestors.investorEntity.name', 'targetInvestors');
    fieldMapping.set('funds.name', 'fundName');

    return fieldMapping;
  }

  public static converter = (entry): FundRaisingEvent => {
    let fundRaisingEvent: FundRaisingEvent = new FundRaisingEvent();
    fundRaisingEvent.convertToFREvent(entry);
    return fundRaisingEvent;
  };
}
