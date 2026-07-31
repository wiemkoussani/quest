import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { noop } from 'rxjs';
import { NumberFormatPipe } from 'utils-lib';
import { CONFIG as config } from 'src/environments/config';

export const ADD_RECEIVABLE_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(46),
  title: 'RECEIVABLE.ENTITY_ADD_LABEL',
};

export class ReceivableConfig {
  public static getChronologicalTypes = (translateService: TranslateService): any[] => {
    var result: string;
    translateService.get('RECEIVABLE.PLURAL_ENTITY').subscribe((translation) => {
      result = translation;
    });
    return [
      { label: `All ${result}`, value: 'all' },
      { label: `Previous  ${result}`, value: 'previous' },
      { label: `Upcoming ${result}`, value: 'upComing' },
    ];
  };
}
export class TableConfig {
  public static PAYER = 'RECEIVABLE.TABLE.PAYER';
  public static BENEFICIARY = 'RECEIVABLE.TABLE.BENEFICIARY';
  public static TYPE = 'RECEIVABLE.TABLE.TYPE';
  public static CURRENCY = 'RECEIVABLE.TABLE.CURRENCY';
  public static AMOUNT = 'RECEIVABLE.TABLE.AMOUNT';
  public static VALIDATED = 'RECEIVABLE.TABLE.VALIDATED';
  public static PAID = 'RECEIVABLE.TABLE.PAID';
  public static DATE_PAYMENT = 'RECEIVABLE.TABLE.DATE_PAYMENT';
  public static DATE_INVOICE = 'RECEIVABLE.TABLE.DATE_INVOICE';
  public static DESCRIPTION = 'RECEIVABLE.TABLE.DESCRIPTION';
  public static NATURE = 'RECEIVABLE.TABLE.NATURE';

  public static getReceivableTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.NATURE,
        'payable',
        'payable',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.NATURE),
      ),
      new TableColumn(
        this.PAYER,
        'payer.shortName',
        'payer',
        'payer.name',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.PAYER),
      ),
      new TableColumn(
        this.BENEFICIARY,
        'beneficiary.shortName',
        'beneficiary',
        'beneficiary.name',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.BENEFICIARY),
      ),
      new TableColumn(
        this.TYPE,
        'type.value',
        'type',
        'type.value',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.TYPE),
      ),
      new TableColumn(
        this.CURRENCY,
        'currency.name',
        'currency',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.CURRENCY),
      ),
      new TableColumn(
        this.AMOUNT,
        'amount',
        'amount',
        'receivable.amount',
        new NumberFormatPipe(config),
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.AMOUNT),
      ),
      new TableColumn(
        this.VALIDATED,
        'validated',
        'validated',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.VALIDATED),
      ),
      new TableColumn(
        this.PAID,
        'paid',
        'paid',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.PAID),
      ),
      new TableColumn(
        this.DATE_PAYMENT,
        'invoiceDate',
        'invoiceDate',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.DATE_PAYMENT),
      ),
      new TableColumn(
        this.DATE_INVOICE,
        'paymentDate',
        'paymentDate',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.DATE_INVOICE),
      ),
      new TableColumn(
        this.DESCRIPTION,
        'description',
        'description',
        '',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.DESCRIPTION),
      ),
    ];
  }

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('beneficiary.shortName', 'beneficiary.shortName');
    fieldMapping.set('type.value', 'type.value');
    fieldMapping.set('payer.shortName', 'payer.name');
    fieldMapping.set('invoiceDate', 'invoiceDate');
    fieldMapping.set('endDate', 'endDate');
    fieldMapping.set('paymentDate', 'paymentDate');
    fieldMapping.set('description', 'description');
    fieldMapping.set('validated', 'validated');
    fieldMapping.set('amount', 'amount');
    fieldMapping.set('paid', 'paid');
    fieldMapping.set('currency.name', 'currency.name');
    fieldMapping.set('payable', 'payable');

    return fieldMapping;
  };
}
