import { TableColumn } from '../utils/models/table-column';
import { InstrumentInfo } from './models/instrumentInfo';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';

export class TableConfig {
  public static COMPANY = 'INSTRUMENT.TABLE.COMPANY';
  public static ISSUE_DATE = 'INSTRUMENT.TABLE.ISSUE_DATE';
  public static INSTRUMENT_NAME = 'INSTRUMENT.TABLE.NAME';
  public static INSTRUMENT_TYPE = 'INSTRUMENT.TABLE.TYPE';
  public static INSTRUMENT_CURRENCY = 'INSTRUMENT.TABLE.CURRENCY';
  public static SHORT_CODE = 'INSTRUMENT.TABLE.SHORT_CODE';
  public static COMMENTS = 'INSTRUMENT.TABLE.COMMENTS';
  public static ATTACHMENTS = 'INSTRUMENT.TABLE.ATTACHMENTS';

  public static getInstrumentTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.COMPANY,
        'company.name',
        'company',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.COMPANY),
      ),
      new TableColumn(
        this.ISSUE_DATE,
        'issueDate',
        'issueDate',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.ISSUE_DATE),
      ),
      new TableColumn(
        this.INSTRUMENT_NAME,
        'name',
        'name',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.INSTRUMENT_NAME),
      ),
      new TableColumn(
        this.INSTRUMENT_TYPE,
        'instrumentType',
        'instrumentType',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.INSTRUMENT_TYPE),
      ),
      new TableColumn(
        this.INSTRUMENT_CURRENCY,
        'currency.name',
        'currency',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.INSTRUMENT_CURRENCY),
      ),
      new TableColumn(
        this.SHORT_CODE,
        'shortCode',
        'shortCode',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.SHORT_CODE),
      ),
      new TableColumn(
        this.COMMENTS,
        'comment',
        'comment',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.COMMENTS),
      ),
      new TableColumn(
        this.ATTACHMENTS,
        'docsName',
        'docsName',
        '',
        null,
        null,
        '',
        true,
        false,
        false,
        false,
        null,
        toggle.isVisible(this.ATTACHMENTS),
      ),
    ];
  }

  public static converter = (instrument: InstrumentInfo): InstrumentInfo => {
    let instr = Object.assign(new InstrumentInfo(), instrument);
    instr.generateDocumentDisplayField();
    return instr;
  };
}
