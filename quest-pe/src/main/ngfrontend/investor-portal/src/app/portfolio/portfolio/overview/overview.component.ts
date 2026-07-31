import { Component, ComponentFactoryResolver, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import * as Highcharts from 'highcharts';
import { PortfolioOverview } from '../../models/portfolio-overview';
import { FundCashflow } from '../../models/fund-cashflow';
import { CoInvestor } from '../../models/co-investor';
import { RiskRating } from '../../models/risk-rating';
import { BoardReps } from '../../models/boardReps';
import { Financial } from '../../models/financial';
import { RiskLevels } from '../../models/riskLevels';
import { SHAREHOLDING_PIECHART, SHAREHOLDING_PIECHART_WITH_TREE } from '../../../fund/fund-config';
import { FeatureToggleService } from '../../../shared/services/feature-toggle.service';
import { CompanyService } from '../../services/company.service';
import { MetricComponent } from '../metric/metric.component';
import { isUndefined } from 'lodash';

@Component({
  selector: 'app-overview',
  templateUrl: './overview.component.html',
  styleUrls: ['./overview.component.css'],
})
export class OverviewComponent implements OnInit {
  overview: PortfolioOverview = new PortfolioOverview();
  fundCashflows: FundCashflow[];
  investmentVal: number = 0;
  currentProcVal: number = 0;
  divestmentVal: number = 0;
  valuationVal: number = 0;
  CoInvDialog: boolean = false;
  series: any[];
  risks: RiskRating[];
  riskLevels: RiskLevels = new RiskLevels();
  es: string;
  coInvestors: CoInvestor[] = [];
  representatives: BoardReps = new BoardReps();
  shareholdersPieSeries: any[] = [];
  bioConvAndSustNatResMan: boolean;
  commHealthSafeSec: boolean;
  culturalHeritage: boolean;
  indigenousPeoples: boolean;
  labAndworkCond: boolean;
  landAquiAndInvolReset: boolean;
  pollPrevent: boolean;
  socialAndEnvirAssess: boolean;
  financial: Financial = new Financial();
  businessDescription: String = '';
  Highcharts = Highcharts;
  chartConstructor = 'chart';
  financialChartOptions = {
    chart: {
      type: 'column',
    },
    title: {
      text: 'Entry/Current(or Exit) figures',
    },
    xAxis: {
      categories: ['Sales', 'EBITDA', 'Net equity', 'Net debt', 'Total assets', 'Number of employees'],
      crosshair: true,
    },
    yAxis: {
      min: 0,
    },
    tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat:
        '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
        '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true,
    },
    plotOptions: {
      column: {
        pointPadding: 0.2,
        borderWidth: 0,
      },
    },
    series: [
      {
        color: '#ffcc66',
        name: 'At entry',
        data: [],
      },
      {
        color: '#1B8ECE',
        name: 'As of date/exit',
        data: [],
      },
    ],
  };
  //pie chart
  pieOptions: any = SHAREHOLDING_PIECHART_WITH_TREE([], '');
  CashflowchartOptions = {
    chart: {
      type: 'column',
    },
    title: {
      text: '',
    },
    subtitle: {
      text: '',
    },
    xAxis: {
      type: 'category',
    },
    yAxis: {
      title: {
        text: 'Amount (Fcy)',
      },
    },
    legend: {
      enabled: true,
    },
    plotOptions: {
      series: {},
      column: {
        pointWidth: 50,
      },
    },
    tooltip: {
      headerFormat: '<span style="font-size:11px">{series.name}</span><br>',
      pointFormat: '<span style="color:{point.color}">{point.name}</span>: <b>{point.y:.2f}</b> <br/>',
    },
    series: [
      {
        name: 'Investment',
        color: '#ffcc66',
        type: 'column',
        data: [
          {
            name: 'Investment',
            y: this.investmentVal,
          },
        ],
      },
      {
        name: 'Current Proceeds',
        color: '#ffcc66',
        type: 'column',
        data: [
          {
            name: 'Current Proceeds',
            y: this.currentProcVal,
          },
        ],
      },
      {
        name: 'Divestment',
        color: '#ffcc66',
        type: 'column',
        data: [
          {
            name: 'Divestment',
            y: this.divestmentVal,
          },
        ],
      },
      {
        name: 'Valuation',

        type: 'column',
        data: [
          {
            name: 'Valuation',
            y: this.valuationVal,
          },
        ],
      },
    ],
  };
  CoInvPieOptions = {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: 'pie',
    },
    title: {
      text: '',
    },
    tooltip: {
      pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
    },
    plotOptions: {
      pie: {
        allowPointSelect: true,
        cursor: 'pointer',
        dataLabels: {
          enabled: true,
          format: '<b>{point.name}</b>: {point.percentage:.1f} %',
        },
      },
    },
    series: [
      {
        color: '#ffcc66',
        name: 'Co-Investor',

        data: [],
      },
    ],
  };
  options: any = {
    chart: {
      type: 'column',
    },
    title: {
      text: 'Summary',
    },
    subtitle: {
      text: 'Key Metrics',
    },
    xAxis: {
      categories: [],
      crosshair: true,
    },
    yAxis: {
      min: 0,
      title: {
        text: 'Value',
      },
    },
    tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat:
        '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
        '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true,
    },
    plotOptions: {
      column: {
        pointPadding: 0.2,
        borderWidth: 0,
      },
    },
    series: [],
  };
  updateFromInput: boolean = false;
  display: boolean;
  categories: any[] = [];

  @ViewChild('financialViewContainerRef', { read: ViewContainerRef, static: true })
  financialViewContainerRef: ViewContainerRef;
  constructor(
    private featureToggleService: FeatureToggleService,
    private companyService: CompanyService,
    private cfr: ComponentFactoryResolver,
  ) {}

  ngOnInit() {}
  public insertFinancialAtEntryComponent(companyId) {
    if (!isUndefined(this.financialViewContainerRef)) {
      this.financialViewContainerRef.clear();
      const factory = this.cfr.resolveComponentFactory(MetricComponent);
      const financialAtEntryComponent = factory.create(this.financialViewContainerRef.parentInjector);
      financialAtEntryComponent.instance.company = { id: companyId };
      financialAtEntryComponent.instance.showMoreDetails = false;
      financialAtEntryComponent.instance.showCategories = false;
      financialAtEntryComponent.instance.withinFieldset = false;
      financialAtEntryComponent.instance.layout = '12';
      this.financialViewContainerRef.insert(financialAtEntryComponent.hostView);
    }
  }
  updateChartSeries() {
    this.CashflowchartOptions = {
      chart: {
        type: 'column',
      },
      title: {
        text: '',
      },
      subtitle: {
        text: '',
      },
      xAxis: {
        type: 'category',
      },
      yAxis: {
        title: {
          text: 'Amount (Fcy)',
        },
      },
      //bar chart legend
      legend: {
        enabled: false,
      },
      plotOptions: {
        series: {},
        column: {
          pointWidth: 50,
        },
      },
      tooltip: {
        headerFormat: '<span style="font-size:11px">{series.name}</span><br>',
        pointFormat: '<span style="color:{point.color}">{point.name}</span>: <b>{point.y:.2f}</b> <br/>',
      },
      series: [
        {
          name: 'Investment',
          color: '#ffcc66',
          type: 'column',
          data: [
            {
              name: 'Investment',
              y: this.investmentVal,
            },
          ],
        },
        {
          name: 'Current Proceeds',
          type: 'column',
          color: '#68B4F2',
          data: [
            {
              name: 'Current Proceeds',
              y: this.currentProcVal,
            },
          ],
        },
        {
          name: 'Divestment',
          color: '#3399CC',
          type: 'column',
          data: [
            {
              name: 'Divestment',
              y: this.divestmentVal,
            },
          ],
        },
        {
          name: 'Valuation',
          type: 'column',
          data: [
            {
              name: 'Valuation',
              y: this.valuationVal,
            },
          ],
        },
      ],
    };
  }

  showCoInvestorDialog() {
    this.series = [];
    this.CoInvDialog = true;
    this.coInvestors.map((inv) => {
      let inves: any = { name: '', y: '' };
      inves.name = inv.name;
      inves.y = inv.amount;
      this.series.push(inves);
    });

    this.CoInvPieOptions = {
      chart: {
        plotBackgroundColor: null,
        plotBorderWidth: null,
        plotShadow: false,
        type: 'pie',
      },
      title: {
        text: '',
      },
      tooltip: {
        pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
      },
      plotOptions: {
        pie: {
          allowPointSelect: true,
          cursor: 'pointer',
          dataLabels: {
            enabled: true,
            format: '<b>{point.name}</b>: {point.percentage:.1f} %',
          },
        },
      },
      series: [
        {
          color: '#ffcc66',
          name: 'Co-Investor',

          data: this.series,
        },
      ],
    };
  }
  /////////////////////////////////////////////////////
  updateShareholderPie(data, hasTree: boolean = false) {
    if (hasTree) {
      const series = this.convertShareholdingToHighchartsSeries(data);
      this.pieOptions.series = series;
      console.log(this.pieOptions);
      this.updateFromInput = true;
    } else {
      this.shareholdersPieSeries = [];
      data.map((shr) => {
        let inves: any = { name: '', y: '' };
        inves.name = shr.name;
        inves.y = shr.share;
        this.shareholdersPieSeries.push(inves);
      });
      console.log({ shareholdersPieSeries: this.shareholdersPieSeries });
      this.pieOptions = SHAREHOLDING_PIECHART(this.shareholdersPieSeries, 'Company Shareholding');
      this.updateFromInput = true;
    }
  }
  ////////////////////////////////////////////////////////////////////////
  updateFinancialChart() {
    this.financialChartOptions = {
      chart: {
        type: 'column',
      },
      title: {
        text: 'Entry/Current (or Exit) figures',
      },
      xAxis: {
        categories: ['Sales', 'EBITDA', 'Net equity', 'Net debt', 'Total assets', 'Number of employees'],
        crosshair: true,
      },
      yAxis: {
        min: 0,
      },
      tooltip: {
        headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
        pointFormat:
          '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
          '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
        footerFormat: '</table>',
        shared: true,
        useHTML: true,
      },
      plotOptions: {
        column: {
          pointPadding: 0.2,
          borderWidth: 0,
        },
      },
      series: [
        {
          color: '#ffcc66',
          name: 'At entry',
          data: [
            this.financial.entrySales ? this.financial.entrySales : 0,
            this.financial.entryEbitda ? this.financial.entryEbitda : 0,
            this.financial.entryEquity ? this.financial.entryEquity : 0,
            this.financial.entryDebt ? this.financial.entryDebt : 0,
            this.financial.entryAssets ? this.financial.entryAssets : 0,
            this.financial.entryEmployees ? this.financial.entryEmployees : 0,
          ],
        },
        {
          color: '#1B8ECE',
          name: 'As of date/exit',
          data: [
            this.financial.exitSales ? this.financial.exitSales : 0,
            this.financial.exitEbitda ? this.financial.exitEbitda : 0,
            this.financial.exitEquity ? this.financial.exitEquity : 0,
            this.financial.exitDebt ? this.financial.exitDebt : 0,
            this.financial.exitAssets ? this.financial.exitAssets : 0,
            this.financial.exitEmployees ? this.financial.exitEmployees : 0,
          ],
        },
      ],
    };
  }

  private convertShareholdingToHighchartsSeries(data: any) {
    const series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      innerSize: string;
      dataLabels: any;
    }[] = [];
    const dataLabels = {
      formatter() {
        return this.y > 100 ? `${this.point.name}<br>  ${(Math.round(this.point.y * 100) / 100).toFixed(0)}%` : null;
      },
      color: '#ffffff',
      distance: -30,
    };
    console.log(data);
    const numberOfLevels = OverviewComponent.getNumberOflevels(data);
    console.log(numberOfLevels);
    OverviewComponent.initSeries(series, numberOfLevels, dataLabels);
    const shareholdersNodeList: ShareholdingNode[] = data.shareholders;
    shareholdersNodeList.map((node, index) => {
      const shares = data.events[0]
        ? data.events[0].shareholdingRecords.find((record) => record.shareholder.id == node.id).sharesPercentage
        : 0;
      series
        .find((serie) => serie.name == '0')
        .data.push({
          name: node.shareholderInfo.name,
          y: shares,
          color: this.Highcharts.getOptions().colors[index],
        });
      this.fillGrandChildren(series, index, node.indirectShareholdersList, 1, shares);
    });
    console.log(series);
    return series;
  }

  private fillGrandChildren(
    series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      dataLabels: any;
    }[],
    index: number,
    indirectShareholdersList: ShareholdingNode[],
    level: number,
    shares: number,
  ) {
    if (indirectShareholdersList.length == 0 && series.find((serie) => serie.name == `${level}`) != undefined) {
      series.find((serie) => serie.name == `${level}`).data.push({ name: '', y: shares, color: '#FFF' });
      this.fillGrandChildren(series, index, indirectShareholdersList, level + 1, shares);
    } else {
      // let totalShares = 0;
      // indirectShareholdersList.map(node => {
      //   const shares = node.indirectRecordsByEventDto[0].sharesPercentage;
      //   totalShares += shares;
      // });

      indirectShareholdersList.map((node) => {
        const shares = node.indirectRecordsByEventDto[0].sharesPercentage;
        series
          .find((serie) => serie.name == `${level}`)
          .data.push({
            name: node.shareholderInfo.name,
            y: shares,
            color: this.Highcharts.getOptions().colors[index],
          });
        this.fillGrandChildren(series, index, node.indirectShareholdersList, level + 1, shares);
      });
    }
  }

  public static initSeries(
    series: {
      name: string;
      data: { color: any; name: string; y: number }[];
      size: string;
      innerSize: string;
      dataLabels: any;
    }[],
    numberOfLevel: number,
    dataLabels,
  ) {
    for (let i = 0; i < numberOfLevel; i++) {
      const size = i == 0 ? 80 : OverviewComponent.calculateSize(i, numberOfLevel);
      const firstLevelDataLabels = {
        formatter() {
          return this.y > 1 ? `${this.point.name}<br> ${(Math.round(this.point.y * 100) / 100).toFixed(0)}%` : null;
        },
        color: '#ffffff',
        distance: 20,
      };
      series.push({
        name: `${i}`,
        data: [],
        size: `${size}%`,
        innerSize: i == 0 ? '20%' : '80%',
        dataLabels: i == 0 ? firstLevelDataLabels : dataLabels,
      });
    }
  }

  public static calculateSize(i: number, numberOfLevel: number) {
    const step = 20 / (numberOfLevel - 1);
    return 80 + step * i;
  }

  public static getNumberOflevels(data: any) {
    const shareholdersNodeList: ShareholdingNode[] = data.shareholders;
    return getArrayDepth(shareholdersNodeList);
  }
}

const getArrayDepth = (arr) => {
  return Array.isArray(arr)
    ? 1 + Math.max(...arr.map(getArrayDepth))
    : Array.isArray(arr.indirectShareholdersList) && arr.indirectShareholdersList.length
    ? 1 + Math.max(...arr.indirectShareholdersList.map(getArrayDepth))
    : 0;
};
interface ShareholdingNode {
  id: number;
  shareholderInfo: { id: number; name: string };
  indirectShareholdersList: ShareholdingNode[];
  indirectRecordsByEventDto: { event: any; sharesPercentage: number }[];
}
