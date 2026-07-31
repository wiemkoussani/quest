import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { FooterConfig, FooterFieldConfig } from 'models-lib';
import { NumberFormatPipe } from 'utils-lib';
import { CONFIG as config } from 'src/environments/config';
import { DecimalPipe } from '@angular/common';

export const ADD_FEES_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 500, 650),
  title: 'Add fees',
};

export const ADD_FEES_HISTORY_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 300, 400),
  title: 'Add fees history',
};

export class TableConfig {
  public static companyName = 'FEES.TABLE.COMPANY_NAME';
  public static fundName = 'FEES.TABLE.FUND_NAME';
  public static advisorName = 'FEES.TABLE.ADVISOR_NAME';
  public static scopeOfServices = 'FEES.TABLE.SCOPE_OF_SERVICES';
  public static classification = 'FEES.TABLE.CLASSIFICATION';
  public static approvedBudget = 'FEES.TABLE.APPROVED_BUDGET';
  public static invoicedLcy = 'FEES.TABLE.INVOICED_LCY';
  public static paidLcy = 'FEES.TABLE.PAID_LCY';
  public static paidFcy = 'FEES.TABLE.PAID_FCY';
  public static amountToBeReInvoiced = 'FEES.TABLE.AMOUNT_TO_BE_RE_INVOICED';
  public static to = 'FEES.TABLE.TO';
  public static localCurrency = 'FEES.TABLE.LOCAL_CURRENCY';
  public static equivalentInEuro = 'FEES.TABLE.EQUIVALENT_IN_EURO';

  public static getGlobalFeesTableColumns(toggle: FeatureToggleService) {
    return [
      new TableColumn(
        this.companyName,
        'deal.company.shortName',
        'company',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.companyName),
      ),
      new TableColumn(
        this.fundName,
        'deal.firstInvestment.investmentEntity.shortName',
        'fund',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fundName),
      ),
      new TableColumn(
        this.advisorName,
        '',
        'advisor',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.advisorName),
      ),
      new TableColumn(
        this.scopeOfServices,
        'scopeOfServices',
        'scope',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.scopeOfServices),
      ),
      new TableColumn(
        this.classification,
        'classification.value',
        'classification',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.classification),
      ),
      new TableColumn(
        this.approvedBudget,
        'approvedBudgetInLcy',
        'approved',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        'totalApprovedBudgetInLcy',
        toggle.isVisible(this.approvedBudget),
      ),
      new TableColumn(
        this.localCurrency,
        'currency.name',
        'currency',
        null,
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.localCurrency),
      ),
      new TableColumn(
        this.equivalentInEuro,
        '',
        'euro',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        'totalEquivalentInEuro',
        toggle.isVisible(this.equivalentInEuro),
      ),
      new TableColumn(
        this.invoicedLcy,
        '',
        'invoiced',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        'totalInvoicedInLcy',
        toggle.isVisible(this.invoicedLcy),
      ),
      new TableColumn(
        this.paidLcy,
        '',
        'paidLcy',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        'totalPaidInLcy',
        toggle.isVisible(this.paidLcy),
      ),
      new TableColumn(
        this.paidFcy,
        '',
        'paidFcy',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        'totalPaidInFcy',
        toggle.isVisible(this.paidFcy),
      ),
      new TableColumn(
        this.amountToBeReInvoiced,
        'amountToBeReInvoiced',
        'reInvoiced',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.amountToBeReInvoiced),
      ),
      new TableColumn(
        this.to,
        '',
        'to',
        null,
        null,
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.to),
      ),
    ];
  }

  public static getFeesTableColumns = (featureToggleService: FeatureToggleService) => {
    return TableConfig.getGlobalFeesTableColumns(featureToggleService);
  };

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('deal.company.shortName', 'deal.companyName');
    fieldMapping.set('deal.firstInvestment.investmentEntity.shortName', 'deal.fundShortName');
    fieldMapping.set('classification.value', 'classification.value');
    fieldMapping.set('scopeOfServices', 'scopeOfServices');
    fieldMapping.set('approvedBudgetInLcy', 'approvedBudgetInLcy');
    fieldMapping.set('amountToBeReInvoiced', 'amountToBeReInvoiced');
    fieldMapping.set('currency.name', 'currency.name');

    return fieldMapping;
  };

  public static getFieldConfigs(featureToggleService: FeatureToggleService): Partial<FooterFieldConfig>[] {
    return this.getFooterConfigs(featureToggleService).map((footerConfig) => footerConfig.fieldConfig);
  }

  public static getFooterConfigs(featureToggleService: FeatureToggleService): FooterConfig[] {
    return [
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'approved',
          field: 'totalApprovedBudgetInLcy',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'euro',
          field: 'totalEquivalentInEuro',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'invoiced',
          field: 'totalInvoicedInLcy',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'paidLcy',
          field: 'totalPaidInLcy',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'paidFcy',
          field: 'totalPaidInFcy',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
    ];
  }
}
