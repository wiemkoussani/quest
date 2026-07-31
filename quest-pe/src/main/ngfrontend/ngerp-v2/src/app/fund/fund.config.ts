import { TranslateService } from '@ngx-translate/core';
import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { FinancialStatementTypeEnum } from './models/financial-statement-type.enum';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import { NumberFormatPipe, RateFormatPipe } from 'utils-lib';
import { FooterFieldConfig, HeaderConfig, FooterToolTipConfig, FooterConfig } from 'models-lib';
import { DatePipe, DecimalPipe } from '@angular/common';
import { CONFIG as config } from 'src/environments/config';

export const FUND_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(90, 1400, 1400),
  title: 'New Fund',
};

export const FINANCIAL_STATEMENT_CONFIG: WindowConfig = {
  width: 800,
};

export const FEES_CONFIG: WindowConfig = {
  width: 800,
};

export class TableConfig {
  public static FUND_TABLE_NAME = 'FUND.TABLE.NAME';
  public static FUND_TABLE_STATUS = 'FUND.TABLE.STATUS';
  public static FUND_PRE_LIQUIDATION_OPENING_DATE = 'FUND.PRE_LIQUIDATION_OPENING_DATE';
  public static FUND_TABLE_COMMITMENT = 'FUND.TABLE.COMMITMENT';
  public static FUND_TABLE_PAID_IN = 'FUND.TABLE.PAID_IN';
  public static FUND_TABLE_DIST = 'FUND.TABLE.DIST';
  public static FUND_TABLE_RES_VAL = 'FUND.TABLE.RES_VAL';
  public static FUND_TABLE_DPI = 'FUND.TABLE.DPI';
  public static FUND_TABLE_RVPI = 'FUND.TABLE.RVPI';
  public static FUND_TABLE_TVPI = 'FUND.TABLE.TVPI';
  public static FUND_TABLE_NET_IRR = 'FUND.TABLE.NET_IRR';
  public static FUND_TABLE_INV_CAP = 'FUND.TABLE.INV_CAP';
  public static FUND_TABLE_RE_VAL = 'FUND.TABLE.RE_VAL';
  public static FUND_TABLE_UNR_VAL = 'FUND.TABLE.UNR_VAL';
  public static FUND_TABLE_RE_PTF_GL = 'FUND.TABLE.RE_PTF_GL';
  public static FUND_TABLE_UNR_PTF_GL = 'FUND.TABLE.UNR_PTF_GL';
  public static FUND_TABLE_NAV = 'FUND.TABLE.NAV';
  public static FUND_TABLE_TOT_VAL = 'FUND.TABLE.TOT_VAL';
  public static FUND_TABLE_GMOIC = 'FUND.TABLE.GMOIC';
  public static FUND_TABLE_GIRR = 'FUND.TABLE.GIRR';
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

  constructor() {}

  public static getActiveFundsTableColumns(toggle: FeatureToggleService): TableColumn[] {
    return [
      new TableColumn(
        this.FUND_TABLE_NAME,
        'name',
        'fundShortName',
        'name',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_NAME),
        true,
      ),
      new TableColumn(
        this.FUND_TABLE_STATUS,
        'fundStatus.value',
        'fundStatus',
        'fundStatusParameter.value',
        null,
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_STATUS),
      ),
      new TableColumn(
        this.FUND_PRE_LIQUIDATION_OPENING_DATE,
        'preLiquidationOpeningDate',
        'preLiquidationOpeningDate',
        'preLiquidationOpeningDate',
        new DatePipe('en-US'),
        '',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_PRE_LIQUIDATION_OPENING_DATE),
      ),
      new TableColumn(
        this.FUND_TABLE_COMMITMENT,
        'totalCommitment',
        'totalCom',
        'totalCommitment',
        new NumberFormatPipe(config),
        null,
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_COMMITMENT),
      ),
      new TableColumn(
        this.FUND_TABLE_PAID_IN,
        '',
        'paidIn',
        'fundPerformance.paidIn',
        new NumberFormatPipe(config),
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_PAID_IN),
      ),
      new TableColumn(
        this.FUND_TABLE_DIST,
        '',
        'distributed',
        'fundPerformance.distributed',
        new NumberFormatPipe(config),
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_DIST),
      ),
      new TableColumn(
        this.FUND_TABLE_RES_VAL,
        '',
        'rValue',
        'fundPerformance.residualValue',
        new NumberFormatPipe(config),
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_RES_VAL),
      ),
      new TableColumn(
        this.FUND_TABLE_DPI,
        '',
        'dpi',
        'fundPerformance.dpi',
        null,
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_DPI),
      ),
      new TableColumn(
        this.FUND_TABLE_RVPI,
        '',
        'rvpi',
        'fundPerformance.rvpi',
        null,
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_RVPI),
      ),
      new TableColumn(
        this.FUND_TABLE_TVPI,
        '',
        'tvpi',
        'fundPerformance.tvpi',
        null,
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_TVPI),
      ),
      new TableColumn(
        this.FUND_TABLE_NET_IRR,
        '',
        'netIrr',
        'netIrr',
        new RateFormatPipe(),
        null,
        'green-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_NET_IRR),
      ),
      new TableColumn(
        this.FUND_TABLE_INV_CAP,
        '',
        'invCap',
        'investedCapital',
        new NumberFormatPipe(config),
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_INV_CAP),
      ),
      new TableColumn(
        this.FUND_TABLE_RE_VAL,
        '',
        'resVal',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_RE_VAL),
      ),
      new TableColumn(
        this.FUND_TABLE_UNR_VAL,
        '',
        'unrVal',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_UNR_VAL),
      ),
      new TableColumn(
        this.FUND_TABLE_RE_PTF_GL,
        '',
        'realizedPtfGL',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_RE_PTF_GL),
      ),
      new TableColumn(
        this.FUND_TABLE_UNR_PTF_GL,
        '',
        'unrealizedPtfGL',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_UNR_PTF_GL),
      ),
      new TableColumn(
        this.FUND_TABLE_NAV,
        '',
        'nav',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_NAV),
      ),
      new TableColumn(
        this.FUND_TABLE_TOT_VAL,
        '',
        'totVal',
        null,
        null,
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_TOT_VAL),
      ),
      new TableColumn(
        this.FUND_TABLE_GMOIC,
        '',
        'grossMoic',
        'grossMoic',
        new NumberFormatPipe(config),
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_GMOIC),
      ),
      new TableColumn(
        this.FUND_TABLE_GIRR,
        '',
        'grossIrr',
        'grossIrr',
        new RateFormatPipe(),
        null,
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible(this.FUND_TABLE_GIRR),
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

  public static getHeaderConfigs(): HeaderConfig[] {
    return [
      {
        templates: ['fundShortName', 'fundStatus', 'preLiquidationOpeningDate', 'totalCom'],
        content: '',
      },
      {
        templates: ['paidIn', 'distributed', 'rValue', 'dpi', 'rvpi', 'tvpi', 'netIrr'],
        content: 'FUND.NET_ERFORMANCE',
      },
      {
        templates: [
          'invCap',
          'resVal',
          'unrVal',
          'realizedPtfGL',
          'unrealizedPtfGL',
          'nav',
          'totVal',
          'grossMoic',
          'grossIrr',
        ],
        content: 'FUND.OTHER_PERFORMANCE',
      },
      {
        templates: ['releaseYear', 'releasedAmount', 'usageEndDate', 'repaymentStartDate', 'reimbursedAmount'],
        content: '',
      },
      {
        templates: [
          'regulatoryMinEmploymentRatio',
          'regulatoryMinEmploymentAmount',
          'regulatoryEffectiveEmploymentAmount',
          'regulatoryEffectiveEmploymentRatio',
          'regulatoryRemainingToInvestAmount',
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

  public static getFooterConfigs(featureToggleService: FeatureToggleService): FooterConfig[] {
    return [
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'totalCom',
          field: 'totalCommitments',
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
          template: 'paidIn',
          field: 'totalPaidIn',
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
          template: 'distributed',
          field: 'totalDistributed',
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
          template: 'rValue',
          field: 'totalResidualValue',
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
          template: 'realizedPtfGL',
          field: 'totalRealizedValue',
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
          template: 'unrealizedPtfGL',
          field: 'totalUnrealizedValue',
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
          template: 'nav',
          field: 'totalValue',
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
          template: 'invCap',
          field: 'totalInvestedCapital',
          formatter: new NumberFormatPipe(config),
          transformerParam: 'FORMAT_DISPLAY',
          displayOnCondition: featureToggleService.isApplicable('DISPLAY_FUND_SPECIFIC_COLUMNS.NO'),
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

  public static getFieldConfigs(featureToggleService: FeatureToggleService): Partial<FooterFieldConfig>[] {
    return this.getFooterConfigs(featureToggleService).map((footerConfig) => footerConfig.fieldConfig);
  }

  public static getToolTipConfigConfig(featureToggleService: FeatureToggleService): FooterToolTipConfig[] {
    return this.getFooterConfigs(featureToggleService).map((footerConfig) => footerConfig.toolTipConfig);
  }

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('name', 'name');
    fieldMapping.set('fundStatus.value', 'fundStatus.value');
    return fieldMapping;
  };
}

export class FinancialStatementsTableConfig {
  public static getFinancialStatementTableColumns = (
    statementType: FinancialStatementTypeEnum,
    translate: TranslateService,
  ): TableColumn[] => {
    let transalateData;
    translate.get('TABLE').subscribe((res) => {
      transalateData = res;
    });
    let containerByIndex: Map<FinancialStatementTypeEnum, TableColumn[]> = new Map();
    let financialPositionColumns = [
      new TableColumn('Date', 'issueDate', 'issueDate'),
      new TableColumn(transalateData.TOTAL_ASSETS, 'totalAssets', 'totalAssets'),
      new TableColumn(transalateData.TOTAL_LIABILITIES, 'totalLiabilities', 'totalLiabilities'),
      new TableColumn(transalateData.NET_ASSETS, 'netAssets', 'netAssets'),
    ];
    containerByIndex.set(FinancialStatementTypeEnum.FINANCIAL_POSITION, financialPositionColumns);
    let comprehensiveIncomeColumns = [
      new TableColumn('Date', 'issueDate', 'issueDate'),
      new TableColumn(transalateData.TOTAL_NET_INCOME, 'totalNetIncome', 'totalNetIncome'),
      new TableColumn(transalateData.TOTAL_OPERATING_EXPENSES, 'totalOperatingExpenses', 'totalOperatingExpenses'),
      new TableColumn(transalateData.NET_MOVEMENT, 'netMovementInNetAssets', 'netMovementInNetAssets'),
    ];
    containerByIndex.set(FinancialStatementTypeEnum.COMPREHENSIVE_INCOME, comprehensiveIncomeColumns);
    let changesInNetAssetsColumns = [
      new TableColumn('Date', 'issueDate', 'issueDate'),
      new TableColumn(
        transalateData.NET_INCREASE,
        'netIncreaseFromShareTransactions',
        'netIncreaseFromShareTransactions',
      ),
      new TableColumn(
        transalateData.NET_INCREASE_IN_NET_ASSETS,
        'netIncreaseOrDecreaseInNetAssets',
        'netIncreaseOrDecreaseInNetAssets',
      ),
      new TableColumn(transalateData.NET_ASSETS, 'netAssetsAttributableToPartners', 'netAssetsAttributableToPartners'),
    ];
    containerByIndex.set(FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS, changesInNetAssetsColumns);
    let cashflowsColumns = [
      new TableColumn('Date', 'issueDate', 'issueDate'),
      new TableColumn(
        transalateData.NET_CASH_USED_IN_OPERATING,
        'netCashInOperatingActivities',
        'netCashInOperatingActivities',
      ),
      new TableColumn(
        transalateData.NET_CASH_GENERATED_FROM_FINANCING,
        'netCashFromFinancingActivities',
        'netCashFromFinancingActivities',
      ),
      new TableColumn(
        transalateData.MOVEMENTS_IN_CASH,
        'movementsInCashAndCashEquivalents',
        'movementsInCashAndCashEquivalents',
      ),
      new TableColumn(transalateData.CASH_EQUIVALENT_AT_BOP, 'cashAndCashEqAtBoP', 'cashAndCashEqAtBoP'),
      new TableColumn(transalateData.CASH_EQUIVALENT_AT_EOP, 'cashAndCashEqAtEoP', 'cashAndCashEqAtEoP'),
    ];
    containerByIndex.set(FinancialStatementTypeEnum.CASHFLOWS, cashflowsColumns);
    return containerByIndex.get(statementType);
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('issueDate', 'issueDate');
    fieldMapping.set('totalAssets', 'totalAssets');
    fieldMapping.set('totalLiabilities', 'totalLiabilities');
    fieldMapping.set('netAssets', 'netAssets');
    fieldMapping.set('totalNetIncome', 'totalNetIncome');
    fieldMapping.set('totalOperatingExpenses', 'totalOperatingExpenses');
    fieldMapping.set('netMovementInNetAssets', 'netMovementInNetAssets');
    fieldMapping.set('netIncreaseFromShareTransactions', 'netIncreaseFromShareTransactions');
    fieldMapping.set('netIncreaseOrDecreaseInNetAssets', 'netIncreaseOrDecreaseInNetAssets');
    fieldMapping.set('netAssetsAttributableToPartners', 'netAssetsAttributableToPartners');
    fieldMapping.set('netCashInOperatingActivities', 'netCashInOperatingActivities');
    fieldMapping.set('netCashFromFinancingActivities', 'netCashFromFinancingActivities');
    fieldMapping.set('movementsInCashAndCashEquivalents', 'movementsInCashAndCashEquivalents');
    fieldMapping.set('cashAndCashEqAtBoP', 'cashAndCashEqAtBoP');
    fieldMapping.set('cashAndCashEqAtEoP', 'cashAndCashEqAtEoP');
    return fieldMapping;
  }
}

export class ManagementFeesTableConfig {
  public static getTableColumns = (translate: TranslateService): TableColumn[] => {
    let transalateData;
    translate.get('TABLE').subscribe((res) => {
      transalateData = res;
    });
    let tableColumns = [
      new TableColumn(transalateData.INVESTOR, 'contribution.invesor.investorEntity.name', 'investor'),
      new TableColumn(transalateData.COMMITMENT_FCY, 'contribution.commitmentFcy', 'commitment'),
      new TableColumn(transalateData.COMMITMENT, 'contribution.commitmentPercentage', 'commitmentPercentage'),
    ];

    return [...tableColumns];
  };

  public static getFieldMapping(): Map<string, string> {
    let fieldMapping = new Map<string, string>();
    fieldMapping.set('contribution.invesor.investorEntity.name', 'contribution.invesor.investorEntity.name');
    fieldMapping.set('contribution.commitmentFcy', 'contribution.commitmentFcy');
    fieldMapping.set('contribution.commitmentPercentage', 'contribution.commitmentPercentage');

    return fieldMapping;
  }
}
