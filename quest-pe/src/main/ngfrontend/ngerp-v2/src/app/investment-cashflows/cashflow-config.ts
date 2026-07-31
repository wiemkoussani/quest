import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { Cashflow } from './models/cashflow';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { NumberFormatPipe } from 'utils-lib';
import { FooterFieldConfig } from 'models-lib';
import { CONFIG as config } from 'src/environments/config';
import { CashflowFieldsService } from './services/cashflow-fields.service';
import { firstValueFrom } from 'rxjs';
import { CashflowFieldsConfigurationsMap } from './models/cashflow-fields-map';
import { CashflowFields } from './models/cashflow-fields';

export const CASHFLOWS_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'add fund cashflow',
};

export const CASHFLOWS_DOCS_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(34),
  title: 'Download Attachement',
};

export class TableConfig {
  public static readonly Company = 'CASHFLOW.TABLE.COMPANY';
  public static readonly Fund = 'CASHFLOW.TABLE.FUND';
  public static readonly SubFund = 'CASHFLOW.TABLE.SUBFUND';
  public static readonly Committee = 'CASHFLOW.TABLE.COMMITTEE';
  public static readonly Sector = 'CASHFLOW.TABLE.SECTOR';
  public static readonly Investmentscope = 'CASHFLOW.TABLE.INVESTMENTSCOPE';
  public static readonly Instrument = 'CASHFLOW.TABLE.INSTRUMENT';
  public static readonly Date = 'CASHFLOW.TABLE.DATE';
  public static readonly TransactionNature = 'CASHFLOW.TABLE.TRANSACTION_NATURE';
  public static readonly AmountFcy = 'CASHFLOW.TABLE.AMOUNT_IN_FCY';
  public static readonly AmountLcy = 'CASHFLOW.TABLE.AMOUNT_IN_LCY';
  public static readonly Realized = 'CASHFLOW.TABLE.REALIZED';
  public static readonly ExRate = 'CASHFLOW.TABLE.EX_RATE';
  public static readonly SharesNumber = 'CASHFLOW.TABLE.NUMBER_SHARES';
  public static readonly Description = 'CASHFLOW.TABLE.DESCRIPTION';
  public static readonly Attachment = 'CASHFLOW.TABLE.ATTACHMENT';

  public static async getCashflowGlobalTable(
    toggle: FeatureToggleService,
    cashflowFieldsService: CashflowFieldsService,
  ) {
    let cashflowFieldsConfiguration: Map<string, string> = CashflowFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    let cashflowFieldsList = [];
    try {
      const res = await firstValueFrom(cashflowFieldsService.getActiveAndNonPrincipalCashflowFields());
      cashflowFieldsList = res;
    } catch (error) {
      console.error(error);
    }
    let cashflowGlobalTable = [
      new TableColumn(
        this.Company,
        'company.name',
        'company',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Company),
        true,
      ),
      new TableColumn(
        this.Fund,
        'fund.shortName',
        'fundName',
        'fund-col',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Fund),
        true,
      ),
      new TableColumn(
        this.SubFund,
        'subFund.releaseYear',
        'subFund',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.SubFund),
        true,
      ),
      new TableColumn(
        this.Committee,
        'committeeMeeting.date',
        'committee',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Committee),
        true,
      ),
      new TableColumn(
        this.Sector,
        '',
        'sector',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Sector),
        true,
      ),
      new TableColumn(
        this.Instrument,
        'instrument.name',
        'instrument',
        'instrument-col',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Instrument),
        true,
      ),
      new TableColumn(
        this.Investmentscope,
        'investmentScope',
        'scope',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Investmentscope),
        true,
      ),
      new TableColumn(
        this.Date,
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
        toggle.isVisible(this.Date),
        true,
      ),
      new TableColumn(
        this.TransactionNature,
        'transactionNature.code',
        'transactionNature',
        'transaction-col',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.TransactionNature),
        true,
      ),
      new TableColumn(
        this.Description,
        'description',
        'description',
        '',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Description),
      ),
      new TableColumn(
        this.Attachment,
        'documents',
        'docs',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.Attachment),
      ),
    ];
    cashflowFieldsList.forEach((cashflowField) => {
      let filedName = null;
      if (cashflowField.staticField) {
        filedName = cashflowFieldsConfiguration[cashflowField.label];
      }
      if(cashflowField.visible)
      {
        if (cashflowField.fieldType == 'MULTICURRENCY') {
          cashflowGlobalTable.push(
            new TableColumn(
              `${cashflowField.labelKey}_ICY`,
              filedName,
              this.getTemplateNameFromLabel(cashflowField.label, 'INSTRUMENT'),
              null,
              null,
              '',
              '',
              false,
              false,
              false,
              false,
              '',
              toggle.isVisible(cashflowField.labelKey),
            ),
          );
          cashflowGlobalTable.push(
            new TableColumn(
              `${cashflowField.labelKey}_FCY`,
              filedName,
              this.getTemplateNameFromLabel(cashflowField.label, 'FUND'),
              null,
              null,
              '',
              '',
              false,
              false,
              false,
              false,
              '',
              toggle.isVisible(cashflowField.labelKey),
            ),
          );

          cashflowGlobalTable.push(
            new TableColumn(
              `${cashflowField.labelKey}_CCY`,
              filedName,
              this.getTemplateNameFromLabel(cashflowField.label, 'COMPANY'),
              null,
              null,
              '',
              '',
              false,
              false,
              false,
              false,
              '',
              toggle.isVisible(cashflowField.labelKey),
            ),
          );
        } else {
          cashflowGlobalTable.push(
            new TableColumn(
              cashflowField.labelKey,
              filedName,
              this.getTemplateNameFromLabel(cashflowField.label),
              null,
              null,
              '',
              '',
              false,
              false,
              false,
              false,
              '',
              toggle.isVisible(cashflowField.labelKey),
            ),
          );
        }
      }
    });
    return cashflowGlobalTable;
  }

  private static getFieldNameFromLabel(label: string): string {
    if (!label) return '';

    return label
      .trim()
      .toLowerCase()
      .split(/\s+/)
      .map((word, index) => (index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1)))
      .join('');
  }
  private static getTemplateNameFromLabel(label: string, entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT'): string {
    let templateName = this.getFieldNameFromLabel(label);
    switch (entityType) {
      case 'COMPANY':
        return `${templateName}Cc`;
      case 'FUND':
        return `${templateName}Fc`;
      case 'INSTRUMENT':
        return `${templateName}Ic`;
      default:
        return templateName;
    }
  }

  public static specialCashFlowFooter(cashflowFieldsList: CashflowFields[]): FooterFieldConfig[] {
    let cashFlowFooterconfig = [];
    cashflowFieldsList.forEach((cashflowField) => {
      if (cashflowField.fieldType == 'NUMBER') {
        cashFlowFooterconfig.push({
          template: this.getTemplateNameFromLabel(cashflowField.label),
          formatter: new NumberFormatPipe(config),
        });
      } else if (cashflowField.fieldType == 'MULTICURRENCY') {
        cashFlowFooterconfig.push({
          template: this.getTemplateNameFromLabel(cashflowField.label, 'INSTRUMENT'),
          formatter: new NumberFormatPipe(config),
        });
        cashFlowFooterconfig.push({
          template: this.getTemplateNameFromLabel(cashflowField.label, 'FUND'),
          formatter: new NumberFormatPipe(config),
        });
        cashFlowFooterconfig.push({
          template: this.getTemplateNameFromLabel(cashflowField.label, 'COMPANY'),
          formatter: new NumberFormatPipe(config),
        });
      }
    });
    return cashFlowFooterconfig;
  }

  public static converter = (cashflow: Cashflow): Cashflow => {
    let fundCashflow = Object.assign(new Cashflow(), cashflow);
    fundCashflow.generateDocumentDisplayField();
    return fundCashflow;
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map();
    fieldMapping.set('company.name', 'company.name');
    fieldMapping.set('fund.shortName', 'fundName.name');
    fieldMapping.set('date', 'date');
    fieldMapping.set('transactionNature.code', 'transactionNature.code');
    fieldMapping.set('amountInFcy', 'amountInFcy');
    fieldMapping.set('amountInLcy', 'amountInLcy');
    fieldMapping.set('realized', 'realized');
    fieldMapping.set('exchangeRate', 'exchangeRate');
    fieldMapping.set('numberOfShares', 'numberOfShares');
    fieldMapping.set('description', 'desciption');
    fieldMapping.set('documents', 'documents');
    fieldMapping.set('capitalCallNumber', 'capitalCallNumber');
    fieldMapping.set('dueDateCapitalCall', 'dueDateCapitalCall');
    fieldMapping.set('acquiredQuantity', 'acquiredQuantity');
    fieldMapping.set('totalValuePerShare', 'totalValuePerShare');
    fieldMapping.set('disbursedQuantity', 'disbursedQuantity');
    fieldMapping.set('unitPrice', 'unitPrice');
    fieldMapping.set('shareNumber', 'shareNumber');
    fieldMapping.set('calculationMethod', 'calculationMethod');
    fieldMapping.set('quantityOfSharesExitedCommitted', 'quantityOfSharesExitedCommitted');
    fieldMapping.set('totalValuePerShareExited', 'totalValuePerShareExited');
    fieldMapping.set('quantityOfSharesExitedPerceived', 'quantityOfSharesExitedPerceived');
    fieldMapping.set('amountCalled.amountIC.', 'amountCalled.amountIC');
    fieldMapping.set('amountCalled.amountFC.', 'amountCalled.amountFC');
    fieldMapping.set('amountCalled.amountLC.', 'amountCalled.amountLC');

    fieldMapping.set('hardAmountCommitted.amountIC.', 'hardAmountCommitted.amountIC');
    fieldMapping.set('hardAmountCommitted.amountFC.', 'hardAmountCommitted.amountFC');
    fieldMapping.set('hardAmountCommitted.amountLC.', 'hardAmountCommitted.amountLC');

    fieldMapping.set('totalValueOfShares.amountIC.', 'totalValueOfShares.amountIC');
    fieldMapping.set('totalValueOfShares.amountFC.', 'totalValueOfShares.amountFC');
    fieldMapping.set('totalValueOfShares.amountLC.', 'totalValueOfShares.amountLC');

    fieldMapping.set('amountDisbursed.amountIC.', 'amountDisbursed.amountIC');
    fieldMapping.set('amountDisbursed.amountFC.', 'amountDisbursed.amountFC');
    fieldMapping.set('amountDisbursed.amountLC.', 'amountDisbursed.amountLC');

    fieldMapping.set('totalNominalAcquired.amountIC.', 'totalNominalAcquired.amountIC');
    fieldMapping.set('totalNominalAcquired.amountFC.', 'totalNominalAcquired.amountFC');
    fieldMapping.set('totalNominalAcquired.amountLC.', 'totalNominalAcquired.amountLC');

    fieldMapping.set('totalAcquisitionFees.amountIC.', 'totalAcquisitionFees.amountIC');
    fieldMapping.set('totalAcquisitionFees.amountFC.', 'totalAcquisitionFees.amountFC');
    fieldMapping.set('totalAcquisitionFees.amountLC.', 'totalAcquisitionFees.amountLC');

    fieldMapping.set('totalValueOfSharesExitedCommitted.amountIC.', 'totalValueOfSharesExitedCommitted.amountIC');
    fieldMapping.set('totalValueOfSharesExitedCommitted.amountFC.', 'totalValueOfSharesExitedCommitted.amountFC');
    fieldMapping.set('totalValueOfSharesExitedCommitted.amountLC.', 'totalValueOfSharesExitedCommitted.amountLC');

    fieldMapping.set('totalValueOfSharesExitedPerceived.amountIC.', 'totalValueOfSharesExitedPerceived.amountIC');
    fieldMapping.set('totalValueOfSharesExitedPerceived.amountFC.', 'totalValueOfSharesExitedPerceived.amountFC');
    fieldMapping.set('totalValueOfSharesExitedPerceived.amountLC.', 'totalValueOfSharesExitedPerceived.amountLC');

    fieldMapping.set(
      'totalNominalValueOfSharesExitedPerceived.amountIC.',
      'totalNominalValueOfSharesExitedPerceived.amountIC',
    );
    fieldMapping.set(
      'totalNominalValueOfSharesExitedPerceived.amountFC.',
      'totalNominalValueOfSharesExitedPerceived.amountFC',
    );
    fieldMapping.set(
      'totalNominalValueOfSharesExitedPerceived.amountLC.',
      'totalNominalValueOfSharesExitedPerceived.amountLC',
    );

    fieldMapping.set(
      'totalPremiumValueOfSharesExitedPerceived.amountIC.',
      'totalPremiumValueOfSharesExitedPerceived.amountIC',
    );
    fieldMapping.set(
      'totalPremiumValueOfSharesExitedPerceived.amountFC.',
      'totalPremiumValueOfSharesExitedPerceived.amountFC',
    );
    fieldMapping.set(
      'totalPremiumValueOfSharesExitedPerceived.amountLC.',
      'totalPremiumValueOfSharesExitedPerceived.amountLC',
    );

    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountIC.',
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountIC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountFC.',
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountFC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountLC.',
      'totalCapitalGainOrLossBasedOnTheTransactionBasedMethod.amountLC',
    );

    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountIC.',
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountIC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountFC.',
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountFC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountLC.',
      'totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod.amountLC',
    );

    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodIC',
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodIC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodFC',
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodFC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodCC',
      'totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodCC',
    );

    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodIC',
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodIC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodFC',
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodFC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodCC',
      'totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodCC',
    );

    fieldMapping.set('averageAcquisitionValuePerSharePaid', 'averageAcquisitionValuePerSharePaid');
    fieldMapping.set('totalValuePerShareExitCommitted', 'totalValuePerShareExitCommitted');

    fieldMapping.set('totalCapitalGainOrLossOnSharesExitedDueIC', 'totalCapitalGainOrLossOnSharesExitedDueIC');
    fieldMapping.set('totalCapitalGainOrLossOnSharesExitedDueFC', 'totalCapitalGainOrLossOnSharesExitedDueFC');
    fieldMapping.set('totalCapitalGainOrLossOnSharesExitedDueCC', 'totalCapitalGainOrLossOnSharesExitedDueCC');

    fieldMapping.set('transactionFeeDueIC', 'transactionFeeDueIC');
    fieldMapping.set('transactionFeeDueFC', 'transactionFeeDueFC');
    fieldMapping.set('transactionFeeDueCC', 'transactionFeeDueCC');

    fieldMapping.set('dividendsDueIC', 'dividendsDueIC');
    fieldMapping.set('dividendsDueFC', 'dividendsDueFC');
    fieldMapping.set('dividendsDueCC', 'dividendsDueCC');

    fieldMapping.set('boardAllowanceFeeDueIC', 'boardAllowanceFeeDueIC');
    fieldMapping.set('boardAllowanceFeeDueFC', 'boardAllowanceFeeDueFC');
    fieldMapping.set('boardAllowanceFeeDueCC', 'boardAllowanceFeeDueCC');

    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedReceivedIC',
      'totalCapitalGainOrLossOnSharesExitedReceivedIC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedReceivedFC',
      'totalCapitalGainOrLossOnSharesExitedReceivedFC',
    );
    fieldMapping.set(
      'totalCapitalGainOrLossOnSharesExitedReceivedCC',
      'totalCapitalGainOrLossOnSharesExitedReceivedCC',
    );

    fieldMapping.set('transactionFeePerceivedIC', 'transactionFeePerceivedIC');
    fieldMapping.set('transactionFeePerceivedFC', 'transactionFeePerceivedFC');
    fieldMapping.set('transactionFeePerceivedCC', 'transactionFeePerceivedCC');

    fieldMapping.set('dividendsPerceivedIC', 'dividendsPerceivedIC');
    fieldMapping.set('dividendsPerceivedFC', 'dividendsPerceivedFC');
    fieldMapping.set('dividendsPerceivedCC', 'dividendsPerceivedCC');

    fieldMapping.set('boardAllowanceFeePerceivedIC', 'boardAllowanceFeePerceivedIC');
    fieldMapping.set('boardAllowanceFeePerceivedFC', 'boardAllowanceFeePerceivedFC');
    fieldMapping.set('boardAllowanceFeePerceivedCC', 'boardAllowanceFeePerceivedCC');

    return fieldMapping;
  }
}
