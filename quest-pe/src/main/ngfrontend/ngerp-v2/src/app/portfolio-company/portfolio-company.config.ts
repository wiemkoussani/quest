import { WindowConfig, WindowUtil } from 'window-lib';
import { TableColumn } from '../utils/models/table-column';
import { Portfolio } from './models/portfolio';
import { FeatureToggleService } from '../utils/services/feature-toggle.service';
import * as defaultConfig from '../../assets/i18n/default_en.json';
import * as mcpConfig from '../../assets/i18n/mcp_en.json';
import { DatePipe, DecimalPipe } from '@angular/common';
import { NumberFormatPipe, RateFormatPipe, MultipleFormatPipe } from 'utils-lib';
import { FooterConfig, FooterFieldConfig, FooterToolTipConfig, HeaderConfig } from 'models-lib';
import { CONFIG as config } from 'src/environments/config';
import { TranslateService } from '@ngx-translate/core';

export const DEAL_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(80, 1000, 1900),
  title: 'Deal Details',
};

export const CURRENCIES = [
  { label: 'Fund Ccy', value: 'fcy' },
  { label: 'Local Ccy', value: 'lcy' },
];

export class PortfolioHeaderConfig {
  headerMap: Map<string, any> = new Map();
  translateHeaders: any;
  translateTableTitles: any;

  constructor(private toggleService: FeatureToggleService, private translateService: TranslateService) {
    this.translateService.get('PORTFOLIO_HEADER').subscribe((res) => {
      this.translateHeaders = res;
    });
    this.translateService.get('PORTFOLIO_TABLE_TITLE').subscribe((res) => {
      this.translateTableTitles = res;
    });
    this.headerMap.set('defaultHeader', this.translateHeaders);
    this.headerMap.set('defaultFullHeader', this.translateTableTitles);
  }
}

export class TableConfig {
  isRealizedVisible: boolean = true;
  isUnrealizedVisible: boolean = true;
  isInvDevIndicator: boolean = false;
  headerConfig: any;

  constructor(
    isInvDevIndicator: boolean,
    isRealizedVisible: boolean,
    isUnrealizedVisible: boolean,
    private toggleService: FeatureToggleService,
  ) {
    this.isRealizedVisible = isRealizedVisible;
    this.isUnrealizedVisible = isUnrealizedVisible;
    this.isInvDevIndicator = isInvDevIndicator;
  }

  public static getPortfolioTableColumns = (toggle: FeatureToggleService): TableColumn[] => {
    return [
      new TableColumn('', '', '', null, null, null, '', false, false, null, null, null, null, true),
      new TableColumn(
        'PORTFOLIO_HEADER.COMPANY',
        'company.shortName',
        'company',
        'company',
        null,
        'PORTFOLIO_TABLE_TITLE.COMPANY',
        'company-header',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.COMPANY'),
        true,
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.FUNDS',
        'firstInvestment.investmentEntity.name',
        'funds',
        'funds',
        null,
        'PORTFOLIO_TABLE_TITLE.FUNDS',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.FUNDS'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.INV_DATE',
        'investmentDate',
        'invDate',
        'invDate',
        new DatePipe('en-US'),
        'PORTFOLIO_TABLE_TITLE.INVEST_DATE',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.INV_DATE'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.E_V_DATE',
        'exitValoDate',
        'exitValoDate',
        'exValoDate',
        new DatePipe('en-US'),
        'PORTFOLIO_TABLE_TITLE.E_V_DATE',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.E_V_DATE'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.EXIT_DATE',
        'exitValoDate',
        'exitDate',
        'exDate',
        new DatePipe('en-US'),
        'PORTFOLIO_TABLE_TITLE.EXIT_DATE',
        '',
        true,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.EXIT_DATE'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_Eq',
        '',
        'iEq',
        'invEquity',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_Eq',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_Eq'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_EQ_CATALOG',
        '',
        'iEqCatalog',
        'invEquityCatalog',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_EQ_CATALOG',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_EQ_CATALOG'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_EQ_H_CATALOG',
        '',
        'iEqHorsCatalog',
        'invEquityHorsCatalog',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_EQ_H_CATALOG',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_EQ_H_CATALOG'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_EQ_FREE',
        '',
        'iEqFree',
        'invEquityFree',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_EQ_FREE',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_EQ_FREE'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_Debt',
        '',
        'iDebt',
        'invDebt',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_Debt',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_Debt'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_DEBT_CATALOG',
        '',
        'iDebtCatalog',
        'invDebtCatalog',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_DEBT_CATALOG',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_DEBT_CATALOG'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_DEBT_H_CATALOG',
        '',
        'iDebtHorsCatalog',
        'invDebtHorsCatalog',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_DEBT_H_CATALOG',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_DEBT_H_CATALOG'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.I_DEBT_FREE',
        '',
        'iDebtFree',
        'invDebtuityFree',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.I_DEBT_FREE',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.I_DEBT_FREE'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.TOT_INV',
        '',
        'totInv',
        'totInv',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.TOT_INV',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.TOT_INV'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.HELD',
        '',
        'held',
        'held',
        new RateFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.HELD',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.HELD'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.DIV',
        '',
        'div',
        'div',
        new RateFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.DIV',
        '',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.DIV'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_EX',
        '',
        'cEx',
        'RCostExit',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.C_EX',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_EX'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.DIV_INV_REALIZED',
        '',
        'dInt',
        'RDivInt',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.DIV_INV_REALIZED',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.DIV_INV_REALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.EX_PROC',
        '',
        'exProc',
        'RExProc',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.EX_PROC',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.EX_PROC'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_GAIN_REALIZED',
        '',
        'cGain',
        'RCGain',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.REALIZED_C_GAIN',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_GAIN_REALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_MULT_REALIZED',
        '',
        'cMult',
        'RCMult',
        new MultipleFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.REALIZED_C_Mult',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_MULT_REALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.IRR_REALIZED',
        '',
        'irr',
        'RIrr',
        new RateFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.REALIZED_IRR',
        'tab-green-block',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.IRR_REALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_UNR',
        '',
        'cUnr',
        'CostUnr',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.C_UNR',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_UNR'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.DIV_INV_UNREALIZED',
        '',
        'unDivInt',
        'UnDivInt',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.UNREALIZED_DIV_INV',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.DIV_INV_UNREALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.FMV',
        '',
        'fmv',
        'UnFMV',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.FMV',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.FMV'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_GAIN_UNREALIZED',
        '',
        'unCGain',
        'UnCGain',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.UNREALIZED_C_GAIN',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_GAIN_UNREALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_MULT_UNREALIZED',
        '',
        'unCMult',
        'UnCMult',
        new MultipleFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.UNREALIZED_C_Mult',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_MULT_UNREALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.IRR_UNREALIZED',
        '',
        'unIrr',
        'UnIrr',
        new RateFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.UNREALIZED_IRR',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.IRR_UNREALIZED'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.VAL_METH',
        '',
        'valMeth',
        'valMeth',
        null,
        'PORTFOLIO_TABLE_TITLE.VAL_METH',
        'orange-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.VAL_METH'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_GAIN_OVERALL',
        '',
        'ovCGain',
        'OvCGain',
        new NumberFormatPipe(config),
        'PORTFOLIO_TABLE_TITLE.OVERALL_C_GAIN',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_GAIN_OVERALL'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.C_MULT_OVERALL',
        '',
        'ovCMult',
        'OvCMult',
        new MultipleFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.OVERALL_C_Mult',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.C_MULT_OVERALL'),
      ),
      new TableColumn(
        'PORTFOLIO_HEADER.IRR_OVERALL',
        '',
        'ovIrr',
        'OvIrr',
        new RateFormatPipe(),
        'PORTFOLIO_TABLE_TITLE.OVERALL_IRR',
        'yellow-col',
        false,
        false,
        false,
        false,
        '',
        toggle.isVisible('PORTFOLIO_HEADER.IRR_OVERALL'),
      ),
    ];
  };

  public static getHeaderConfigs(): HeaderConfig[] {
    return [
      {
        templates: ['', 'company'],
        content: '',
      },
      {
        templates: ['funds'],
        content: '',
      },

      {
        templates: [
          'invDate',
          'exitValoDate',
          'exitDate',
          'iEq',
          'iEqCatalog',
          'iEqHorsCatalog',
          'iEqFree',
          'iDebt',
          'iDebtCatalog',
          'iDebtHorsCatalog',
          'iDebtFree',
          'totInv',
          'held',
          'div',
        ],
        content: 'Investment/Divestment Indicators',
        plusButtonClicked: true,
        icon: 'fa fa-minus-square-o',
      },
      {
        templates: ['cEx', 'dInt', 'exProc', 'cGain', 'cMult', 'irr'],
        content: 'Realized',
        plusButtonClicked: true,
        icon: 'fa fa-minus-square-o',
      },
      {
        templates: ['cUnr', 'unDivInt', 'fmv', 'unCGain', 'unCMult', 'unIrr', 'valMeth'],
        content: 'Unrealized',
        plusButtonClicked: true,
        icon: 'fa fa-minus-square-o',
      },
      {
        templates: ['ovCGain', 'ovCMult', 'ovIrr'],
        content: 'Overall',
      },
    ];
  }

  public static getFieldMapping = (): Map<string, string> => {
    let fieldMapping = new Map();
    fieldMapping.set('company.shortName', 'company');
    fieldMapping.set('firstInvestment.investmentEntity.name', 'funds');
    fieldMapping.set('investmentDate', 'invDate');
    fieldMapping.set('exitValoDate', 'exDate');
    //fieldMapping.set('exitValoDate', 'exDate');
    return fieldMapping;
  };

  public static converter = (entry): Portfolio => {
    let portfolio = new Portfolio();
    portfolio.convertToPortfolio(entry);
    return portfolio;
  };
  public static getFooterConfigs(featureToggleService: FeatureToggleService): FooterConfig[] {
    return [
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'iEq',
          field: 'investedInEquity',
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
          template: 'iEqCatalog',
          field: 'investedInEquityCatalog',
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
          template: 'iEqHorsCatalog',
          field: 'investedInEquityHorsCatalog',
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
          template: 'iEqFree',
          field: 'investedInEquityFree',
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
          template: 'iDebt',
          field: 'investedInDebt',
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
          template: 'iDebtCatalog',
          field: 'investedInDebtCatalog',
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
          template: 'iDebtHorsCatalog',
          field: 'investedInDebtHorsCatalog',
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
          template: 'iDebtFree',
          field: 'investedInDebtFree',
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
          template: 'totInv',
          field: 'totalInvested',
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
          template: 'div',
          field: 'divested',
          formatter: new RateFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'cEx',
          field: 'costOfExited',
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
          template: 'dInt',
          field: 'dividendsAndInterests',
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
          template: 'exProc',
          field: 'realizedProceeds',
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
          template: 'cGain',
          field: 'capitalGain',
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
          template: 'cMult',
          field: 'costMultiple',
          formatter: new MultipleFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'irr',
          field: 'grossIrr',
          formatter: new RateFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'cUnr',
          field: 'costOfUnrealized',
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
          template: 'costOfUnrealized',
          field: 'unrealizedDividendsAndInterests',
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
          template: 'unDivInt',
          field: 'unrealizedDividendsAndInterests',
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
          template: 'fmv',
          field: 'fmv',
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
          template: 'unCGain',
          field: 'unrealizedCapitalGain',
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
          template: 'unCMult',
          field: 'unrealizedCostMultiple',
          formatter: new MultipleFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'unIrr',
          field: 'unrealizedGrossIrr',
          formatter: new RateFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'ovCGain',
          field: 'overallCapitalGain',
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
          template: 'ovCMult',
          field: 'overallCostMultiple',
          formatter: new MultipleFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
      {
        toolTipConfig: {
          toolTipFormatter: new DecimalPipe('en-US'),
          toolTipTransformerParam: '1.3-3',
        },
        fieldConfig: {
          template: 'ovIrr',
          field: 'overallGrossIrr',
          formatter: new RateFormatPipe(),
          transformerParam: 'FORMAT_DISPLAY',
        },
      },
    ];
  }

  public static getFieldConfigs(featureToggleService: FeatureToggleService): Partial<FooterFieldConfig>[] {
    return this.getFooterConfigs(featureToggleService).map((footerConfig) => footerConfig.fieldConfig);
  }
}
