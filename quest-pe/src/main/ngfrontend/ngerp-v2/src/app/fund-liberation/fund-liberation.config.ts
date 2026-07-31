import { TableColumn } from '../utils/models/table-column';
import { NumberFormatPipe, RateFormatPipe } from 'utils-lib';
import { FooterConfig, FooterFieldConfig, HeaderConfig } from 'models-lib';
import { CONFIG as config } from 'src/environments/config';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { DatePipe, DecimalPipe } from '@angular/common';

export class TableConfig {
  public static fundName = 'LIBERATION.FUNDNAME';
  public static releaseYear = 'LIBERATION.RELEASEYEAR';
  public static usageEndDate = 'LIBERATION.USAGEENDDATE';
  public static repaymentStartDate = 'LIBERATION.REPAYMENTSTARTDATE';
  public static releasedAmount = 'LIBERATION.RELEASEDAMOUNT';
  public static reimbursedAmount = 'LIBERATION.REIMBURSED_AMOUNT';

  public static regulatoryMinEmploymentRatio = 'LIBERATION.REGULATORY_MIN_EMPLOYMENT_RATIO';
  public static regulatoryMinEmploymentAmount = 'LIBERATION.REGULATORY_MIN_EMPLOYMENT_AMOUNT';
  public static regulatoryEffectiveEmploymentAmount = 'LIBERATION.REGULATORY_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static regulatoryEffectiveEmploymentRatio = 'LIBERATION.REGULATORY_EFFECTIVE_EMPLOYMENT_RATIO';
  public static regulatoryRemainingToInvestAmount = 'LIBERATION.REGULATORY_REMAINING_TO_INVEST_AMOUNT';

  public static fiscalMinEmploymentRatio = 'LIBERATION.FISCAL_MIN_EMPLOYMENT_RATIO';
  public static fiscalMinEmploymentAmount = 'LIBERATION.FISCAL_MIN_EMPLOYMENT_AMOUNT';
  public static fiscalEffectiveEmploymentAmount = 'LIBERATION.FISCAL_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static fiscalEffectiveEmploymentRatio = 'LIBERATION.FISCAL_EFFECTIVE_EMPLOYMENT_RATIO';
  public static fiscalRemainingToInvestAmount = 'LIBERATION.FISCAL_REMAINING_TO_INVEST_AMOUNT';

  public static offCatalogMaxEmploymentRatio = 'LIBERATION.OFF_CATALOG_MAX_EMPLOYMENT_RATIO';
  public static offCatalogMaxEmploymentAmount = 'LIBERATION.OFF_CATALOG_MAX_EMPLOYMENT_AMOUNT';
  public static offCatalogEffectiveEmploymentAmount = 'LIBERATION.OFF_CATALOG_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static offCatalogEffectiveEmploymentRatio = 'LIBERATION.OFF_CATALOG_EFFECTIVE_EMPLOYMENT_RATIO';
  public static offCatalogRemainingAvailableAmount = 'LIBERATION.OFF_CATALOG_REMAINING_AVAILABLE_AMOUNT';

  public static freeMaxEmploymentRatio = 'LIBERATION.FREE_MAX_EMPLOYMENT_RATIO';
  public static freeMaxEmploymentAmount = 'LIBERATION.FREE_MAX_EMPLOYMENT_AMOUNT';
  public static freeEffectiveEmploymentAmount = 'LIBERATION.FREE_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static freeEffectiveEmploymentRatio = 'LIBERATION.FREE_EFFECTIVE_EMPLOYMENT_RATIO';
  public static freeRemainingAvailableAmount = 'LIBERATION.FREE_REMAINING_AVAILABLE_AMOUNT';

  public static ocaMaxEmploymentRatio = 'LIBERATION.OCA_MAX_EMPLOYMENT_RATIO';
  public static ocaMaxEmploymentAmount = 'LIBERATION.OCA_MAX_EMPLOYMENT_AMOUNT';
  public static ocaEffectiveEmploymentAmount = 'LIBERATION.OCA_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static ocaEffectiveEmploymentRatio = 'LIBERATION.OCA_EFFECTIVE_EMPLOYMENT_RATIO';
  public static ocaRemainingAvailableAmount = 'LIBERATION.OCA_REMAINING_AVAILABLE_AMOUNT';

  public static ocaCatalogMaxEmploymentRatio = 'LIBERATION.OCA_CATALOG_MAX_EMPLOYMENT_RATIO';
  public static ocaCatalogMaxEmploymentAmount = 'LIBERATION.OCA_CATALOG_MAX_EMPLOYMENT_AMOUNT';
  public static ocaCatalogEffectiveEmploymentAmount = 'LIBERATION.OCA_CATALOG_EFFECTIVE_EMPLOYMENT_AMOUNT';
  public static ocaCatalogEffectiveEmploymentRatio = 'LIBERATION.OCA_CATALOG_EFFECTIVE_EMPLOYMENT_RATIO';
  public static ocaCatalogRemainingAvailableAmount = 'LIBERATION.OCA_CATALOG_REMAINING_AVAILABLE_AMOUNT';
  public static isGlobal: boolean;

  public static getLiberationTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.fundName,
        'fund.name',
        'fundName',
        'fund.name',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.fundName) && TableConfig.isGlobal,
        true,
      ),
      new TableColumn(
        this.releaseYear,
        'releaseYear',
        'releaseYear',
        'releaseYear',
        null,
        '',
        '',
        true,
        true,
        false,
        false,
        '',
        toggle.isVisible(this.releaseYear),
        true,
      ),

      new TableColumn(
        this.usageEndDate,
        'usageEndDate',
        'usageEndDate',
        'usageEndDate',
        new DatePipe('en-US'),
        '',
        '',
        true,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.usageEndDate),
      ),
      new TableColumn(
        this.repaymentStartDate,
        'repaymentStartDate',
        'repaymentStartDate',
        'repaymentStartDate',
        new DatePipe('en-US'),
        '',
        '',
        true,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.repaymentStartDate),
      ),
      new TableColumn(
        this.releasedAmount,
        'releasedAmount',
        'releasedAmount',
        'releasedAmount',
        new DecimalPipe('en-US'),
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.releasedAmount),
      ),
      new TableColumn(
        this.reimbursedAmount,
        'reimbursedAmount',
        'reimbursedAmount',
        'reimbursedAmount',
        new DecimalPipe('en-US'),
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.reimbursedAmount),
      ),
      new TableColumn(
        this.regulatoryMinEmploymentRatio,
        'regulatoryMinEmploymentRatio',
        'regulatoryMinEmploymentRatio',
        'regulatoryMinEmploymentRatio',
        null,
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.regulatoryMinEmploymentRatio),
      ),
      new TableColumn(
        this.regulatoryMinEmploymentAmount,
        'regulatoryMinEmploymentAmount',
        'regulatoryMinEmploymentAmount',
        'regulatoryMinEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.regulatoryMinEmploymentAmount),
      ),
      new TableColumn(
        this.regulatoryEffectiveEmploymentAmount,
        'regulatoryEffectiveEmploymentAmount',
        'regulatoryEffectiveEmploymentAmount',
        'regulatoryEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.regulatoryEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.regulatoryEffectiveEmploymentRatio,
        'regulatoryEffectiveEmploymentRatio',
        'regulatoryEffectiveEmploymentRatio',
        'regulatoryEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.regulatoryEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.regulatoryRemainingToInvestAmount,
        'regulatoryRemainingToInvestAmount',
        'regulatoryRemainingToInvestAmount',
        'regulatoryRemainingToInvestAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.regulatoryRemainingToInvestAmount),
      ),

      new TableColumn(
        this.fiscalMinEmploymentRatio,
        'fiscalMinEmploymentRatio',
        'fiscalMinEmploymentRatio',
        'fiscalMinEmploymentRatio',
        null,
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fiscalMinEmploymentRatio),
      ),
      new TableColumn(
        this.fiscalMinEmploymentAmount,
        'fiscalMinEmploymentAmount',
        'fiscalMinEmploymentAmount',
        'fiscalMinEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fiscalMinEmploymentAmount),
      ),
      new TableColumn(
        this.fiscalEffectiveEmploymentAmount,
        'fiscalEffectiveEmploymentAmount',
        'fiscalEffectiveEmploymentAmount',
        'fiscalEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fiscalEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.fiscalEffectiveEmploymentRatio,
        'fiscalEffectiveEmploymentRatio',
        'fiscalEffectiveEmploymentRatio',
        'fiscalEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fiscalEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.fiscalRemainingToInvestAmount,
        'fiscalRemainingToInvestAmount',
        'fiscalRemainingToInvestAmount',
        'fiscalRemainingToInvestAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.fiscalRemainingToInvestAmount),
      ),

      new TableColumn(
        this.offCatalogMaxEmploymentRatio,
        'offCatalogMaxEmploymentRatio',
        'offCatalogMaxEmploymentRatio',
        'offCatalogMaxEmploymentRatio',
        null,
        '',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.offCatalogMaxEmploymentRatio),
      ),
      new TableColumn(
        this.offCatalogMaxEmploymentAmount,
        'offCatalogMaxEmploymentAmount',
        'offCatalogMaxEmploymentAmount',
        'offCatalogMaxEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.offCatalogMaxEmploymentAmount),
      ),
      new TableColumn(
        this.offCatalogEffectiveEmploymentAmount,
        'offCatalogEffectiveEmploymentAmount',
        'offCatalogEffectiveEmploymentAmount',
        'offCatalogEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.offCatalogEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.offCatalogEffectiveEmploymentRatio,
        'offCatalogEffectiveEmploymentRatio',
        'offCatalogEffectiveEmploymentRatio',
        'offCatalogEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.offCatalogEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.offCatalogRemainingAvailableAmount,
        'offCatalogRemainingAvailableAmount',
        'offCatalogRemainingAvailableAmount',
        'offCatalogRemainingAvailableAmount',
        new DecimalPipe('en-US'),
        '',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.offCatalogRemainingAvailableAmount),
      ),

      new TableColumn(
        this.freeMaxEmploymentRatio,
        'freeMaxEmploymentRatio',
        'freeMaxEmploymentRatio',
        'freeMaxEmploymentRatio',
        null,
        '',
        'blue-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.freeMaxEmploymentRatio),
      ),
      new TableColumn(
        this.freeMaxEmploymentAmount,
        'freeMaxEmploymentAmount',
        'freeMaxEmploymentAmount',
        'freeMaxEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'blue-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.freeMaxEmploymentAmount),
      ),
      new TableColumn(
        this.freeEffectiveEmploymentAmount,
        'freeEffectiveEmploymentAmount',
        'freeEffectiveEmploymentAmount',
        'freeEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'blue-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.freeEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.freeEffectiveEmploymentRatio,
        'freeEffectiveEmploymentRatio',
        'freeEffectiveEmploymentRatio',
        'freeEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'blue-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.freeEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.freeRemainingAvailableAmount,
        'freeRemainingAvailableAmount',
        'freeRemainingAvailableAmount',
        'freeRemainingAvailableAmount',
        new DecimalPipe('en-US'),
        '',
        'blue-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.freeRemainingAvailableAmount),
      ),

      new TableColumn(
        this.ocaMaxEmploymentRatio,
        'ocaMaxEmploymentRatio',
        'ocaMaxEmploymentRatio',
        'ocaMaxEmploymentRatio',
        null,
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaMaxEmploymentRatio),
      ),
      new TableColumn(
        this.ocaMaxEmploymentAmount,
        'ocaMaxEmploymentAmount',
        'ocaMaxEmploymentAmount',
        'ocaMaxEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaMaxEmploymentAmount),
      ),
      new TableColumn(
        this.ocaEffectiveEmploymentAmount,
        'ocaEffectiveEmploymentAmount',
        'ocaEffectiveEmploymentAmount',
        'ocaEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.ocaEffectiveEmploymentRatio,
        'ocaEffectiveEmploymentRatio',
        'ocaEffectiveEmploymentRatio',
        'ocaEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.ocaRemainingAvailableAmount,
        'ocaRemainingAvailableAmount',
        'ocaRemainingAvailableAmount',
        'ocaRemainingAvailableAmount',
        new DecimalPipe('en-US'),
        '',
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaRemainingAvailableAmount),
      ),

      new TableColumn(
        this.ocaCatalogMaxEmploymentRatio,
        'ocaCatalogMaxEmploymentRatio',
        'ocaCatalogMaxEmploymentRatio',
        'ocaCatalogMaxEmploymentRatio',
        null,
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaCatalogMaxEmploymentRatio),
      ),
      new TableColumn(
        this.ocaCatalogMaxEmploymentAmount,
        'ocaCatalogMaxEmploymentAmount',
        'ocaCatalogMaxEmploymentAmount',
        'ocaCatalogMaxEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaCatalogMaxEmploymentAmount),
      ),
      new TableColumn(
        this.ocaCatalogEffectiveEmploymentAmount,
        'ocaCatalogEffectiveEmploymentAmount',
        'ocaCatalogEffectiveEmploymentAmount',
        'ocaCatalogEffectiveEmploymentAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaCatalogEffectiveEmploymentAmount),
      ),
      new TableColumn(
        this.ocaCatalogEffectiveEmploymentRatio,
        'ocaCatalogEffectiveEmploymentRatio',
        'ocaCatalogEffectiveEmploymentRatio',
        'ocaCatalogEffectiveEmploymentRatio',
        new RateFormatPipe(),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaCatalogEffectiveEmploymentRatio),
      ),
      new TableColumn(
        this.ocaCatalogRemainingAvailableAmount,
        'ocaCatalogRemainingAvailableAmount',
        'ocaCatalogRemainingAvailableAmount',
        'ocaCatalogRemainingAvailableAmount',
        new DecimalPipe('en-US'),
        '',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.ocaCatalogRemainingAvailableAmount),
      ),
    ];
  }

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('fund.name', 'fund.name');
    fieldMapping.set('releaseYear', 'releaseYear');
    fieldMapping.set('releasedAmount', 'releasedAmount');
    fieldMapping.set('reimbursedAmount', 'reimbursedAmount');
    fieldMapping.set('usageEndDate', 'usageEndDate');
    fieldMapping.set('repaymentStartDate', 'repaymentStartDate');

    fieldMapping.set('regulatoryMinEmploymentRatio', 'regulatoryMinEmploymentRatio');
    fieldMapping.set('regulatoryMinEmploymentAmount', 'regulatoryMinEmploymentAmount');
    fieldMapping.set('regulatoryEffectiveEmploymentAmount', 'regulatoryEffectiveEmploymentAmount');
    fieldMapping.set('regulatoryEffectiveEmploymentRatio', 'regulatoryEffectiveEmploymentRatio');
    fieldMapping.set('regulatoryRemainingToInvestAmount', 'regulatoryRemainingToInvestAmount');

    fieldMapping.set('fiscalMinEmploymentRatio', 'fiscalMinEmploymentRatio');
    fieldMapping.set('fiscalMinEmploymentAmount', 'fiscalMinEmploymentAmount');
    fieldMapping.set('fiscalEffectiveEmploymentAmount', 'fiscalEffectiveEmploymentAmount');
    fieldMapping.set('fiscalEffectiveEmploymentRatio', 'fiscalEffectiveEmploymentRatio');
    fieldMapping.set('fiscalRemainingToInvestAmount', 'fiscalRemainingToInvestAmount');

    fieldMapping.set('offCatalogMaxEmploymentRatio', 'offCatalogMaxEmploymentRatio');
    fieldMapping.set('offCatalogMaxEmploymentAmount', 'offCatalogMaxEmploymentAmount');
    fieldMapping.set('offCatalogEffectiveEmploymentAmount', 'offCatalogEffectiveEmploymentAmount');
    fieldMapping.set('offCatalogEffectiveEmploymentRatio', 'offCatalogEffectiveEmploymentRatio');
    fieldMapping.set('offCatalogRemainingAvailableAmount', 'offCatalogRemainingAvailableAmount');

    fieldMapping.set('freeMaxEmploymentRatio', 'freeMaxEmploymentRatio');
    fieldMapping.set('freeMaxEmploymentAmount', 'freeMaxEmploymentAmount');
    fieldMapping.set('freeEffectiveEmploymentAmount', 'freeEffectiveEmploymentAmount');
    fieldMapping.set('freeEffectiveEmploymentRatio', 'freeEffectiveEmploymentRatio');
    fieldMapping.set('freeRemainingAvailableAmount', 'freeRemainingAvailableAmount');

    fieldMapping.set('ocaMaxEmploymentRatio', 'ocaMaxEmploymentRatio');
    fieldMapping.set('ocaMaxEmploymentAmount', 'ocaMaxEmploymentAmount');
    fieldMapping.set('ocaEffectiveEmploymentAmount', 'ocaEffectiveEmploymentAmount');
    fieldMapping.set('ocaEffectiveEmploymentRatio', 'ocaEffectiveEmploymentRatio');
    fieldMapping.set('ocaRemainingAvailableAmount', 'ocaRemainingAvailableAmount');

    fieldMapping.set('ocaCatalogMaxEmploymentRatio', 'ocaCatalogMaxEmploymentRatio');
    fieldMapping.set('ocaCatalogMaxEmploymentAmount', 'ocaCatalogMaxEmploymentAmount');
    fieldMapping.set('ocaCatalogEffectiveEmploymentAmount', 'ocaCatalogEffectiveEmploymentAmount');
    fieldMapping.set('ocaCatalogEffectiveEmploymentRatio', 'ocaCatalogEffectiveEmploymentRatio');
    fieldMapping.set('ocaCatalogRemainingAvailableAmount', 'ocaCatalogRemainingAvailableAmount');

    return fieldMapping;
  };

  public static getHeaderConfigs(): HeaderConfig[] {
    return [
      {
        templates: ['fundName','releaseYear', 'releasedAmount', 'usageEndDate', 'repaymentStartDate', 'reimbursedAmount'],
        content: '',
      },
      {
        templates: [
          'fiscalMinEmploymentRatio',
          'fiscalMinEmploymentAmount',
          'fiscalEffectiveEmploymentAmount',
          'fiscalEffectiveEmploymentRatio',
          'fiscalRemainingToInvestAmount',
        ],
        content: 'LIBERATION.REGULATORY_RATIO',
      },
      {
        templates: [
          'fiscalMinEmploymentRatio',
          'fiscalMinEmploymentAmount',
          'fiscalEffectiveEmploymentAmount',
          'fiscalEffectiveEmploymentRatio',
          'fiscalRemainingToInvestAmount',
        ],
        content: 'LIBERATION.FISCAL_RATIO',
      },
      {
        templates: [
          'offCatalogMaxEmploymentRatio',
          'offCatalogMaxEmploymentAmount',
          'offCatalogEffectiveEmploymentAmount',
          'offCatalogEffectiveEmploymentRatio',
          'offCatalogRemainingAvailableAmount',
        ],
        content: 'LIBERATION.OFF_CATALOG_RATIO',
      },
      {
        templates: [
          'freeMaxEmploymentRatio',
          'freeMaxEmploymentAmount',
          'freeEffectiveEmploymentAmount',
          'freeEffectiveEmploymentRatio',
          'freeRemainingAvailableAmount',
        ],
        content: 'LIBERATION.FREE_RATIO',
      },
      {
        templates: [
          'ocaMaxEmploymentRatio',
          'ocaMaxEmploymentAmount',
          'ocaEffectiveEmploymentAmount',
          'ocaEffectiveEmploymentRatio',
          'ocaRemainingAvailableAmount',
        ],
        content: 'LIBERATION.OCA_RATIO',
      },
      {
        templates: [
          'ocaCatalogMaxEmploymentRatio',
          'ocaCatalogMaxEmploymentAmount',
          'ocaCatalogEffectiveEmploymentAmount',
          'ocaCatalogEffectiveEmploymentRatio',
          'ocaCatalogRemainingAvailableAmount',
        ],
        content: 'LIBERATION.OCA_CATALOG_RATIO',
      },
    ];
  }

  public static getFooterConfigs(): FooterConfig[] {
    return [
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'releasedAmount',
          field: 'totalReleasedAmount',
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
          template: 'reimbursedAmount',
          field: 'totalReimbursedAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // regulatory
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'regulatoryMinEmploymentAmount',
          field: 'totalRegulatoryMinEmploymentAmount',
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
          template: 'regulatoryEffectiveEmploymentAmount',
          field: 'totalRegulatoryEffectiveEmploymentAmount',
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
          template: 'regulatoryRemainingToInvestAmount',
          field: 'totalRegulatoryRemainingToInvestAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // fiscal
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'fiscalMinEmploymentAmount',
          field: 'totalFiscalMinEmploymentAmount',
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
          template: 'fiscalEffectiveEmploymentAmount',
          field: 'totalFiscalEffectiveEmploymentAmount',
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
          template: 'fiscalRemainingToInvestAmount',
          field: 'totalFiscalRemainingToInvestAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // off catalog
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'offCatalogMaxEmploymentAmount',
          field: 'totalOffCatalogMaxEmploymentAmount',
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
          template: 'offCatalogEffectiveEmploymentAmount',
          field: 'totalOffCatalogEffectiveEmploymentAmount',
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
          template: 'offCatalogRemainingAvailableAmount',
          field: 'totalOffCatalogRemainingAvailableAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // free
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'freeMaxEmploymentAmount',
          field: 'totalFreeMaxEmploymentAmount',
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
          template: 'freeEffectiveEmploymentAmount',
          field: 'totalFreeEffectiveEmploymentAmount',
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
          template: 'freeRemainingAvailableAmount',
          field: 'totalFreeRemainingAvailableAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // oca
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'ocaMaxEmploymentAmount',
          field: 'totalOcaMaxEmploymentAmount',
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
          template: 'ocaEffectiveEmploymentAmount',
          field: 'totalOcaEffectiveEmploymentAmount',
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
          template: 'ocaRemainingAvailableAmount',
          field: 'totalOcaRemainingAvailableAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },

      // oca catalog
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'ocaCatalogMaxEmploymentAmount',
          field: 'totalOcaCatalogMaxEmploymentAmount',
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
          template: 'ocaCatalogEffectiveEmploymentAmount',
          field: 'totalOcaCatalogEffectiveEmploymentAmount',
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
          template: 'ocaCatalogRemainingAvailableAmount',
          field: 'totalOcaCatalogRemainingAvailableAmount',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
    ];
  }
  public static getFieldConfigs(): Partial<FooterFieldConfig>[] {
    return this.getFooterConfigs().map((footerConfig) => footerConfig.fieldConfig);
  }
}
