import { Component, OnInit } from '@angular/core';
import { FundCashflow } from '../../models/fund-cashflow';
import * as Highcharts from 'highcharts';
import { InvestmentCashflowsService } from '../../services/investment-cashflows.service';

@Component({
  selector: 'app-investment-cashflows',
  templateUrl: './investment-cashflows.component.html',
  styleUrls: ['./investment-cashflows.component.css'],
})
export class InvestmentCashflowsComponent implements OnInit {
  fundCashflows: FundCashflow[];
  investmentVal: number = 0;
  currentProcVal: number = 0;
  divestmentVal: number = 0;
  valuationVal: number = 0;
  Highcharts = Highcharts;
  cols: any[] = [];
  totalRecords = 0;
  chartConstructor = 'chart';
  chartOptions = {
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
        color: '#1B8ECE',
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
        color: '#064C71',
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

  constructor(private investmentCashflowService: InvestmentCashflowsService) {}

  ngOnInit() {
    this.cols = [
      { field: 'company', header: 'Company' },
      { field: 'date', header: 'Date' },
      { field: 'transactionNature', header: 'Transaction Nature' },
      { field: 'amountFcy', header: 'Amount In Fcy' },
      { field: 'amountLcy', header: 'Amount In Lcy' },
      { field: 'rate', header: 'Exchange Rate' },
      { field: 'description', header: 'Description' },
    ];
  }

  updateChartSeries() {
    this.chartOptions = {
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
          color: '#1B8ECE',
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
          color: '#064C71',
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
          color: '#1B8ECE',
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
    // this.chartOptions = {
    //   chart: {
    //     type: 'column'
    //   },
    //   title: {
    //     text: ''
    //   },
    //   subtitle: {
    //     text: ''
    //   },
    //   xAxis: {
    //     type: 'category'
    //   },
    //   yAxis: {
    //     title: {
    //       text: 'Amount (Fcy)'
    //     }
    //   },
    //   legend: {
    //     enabled: false
    //   },
    //   plotOptions: {
    //     series: {
    //       borderWidth: 0,
    //       dataLabels: {
    //         enabled: true,
    //         format: '{point.y}'
    //       }
    //     }
    //   },
    //   tooltip: {
    //     headerFormat: '<span style="font-size:11px">{series.name}</span><br>',
    //     pointFormat: '<span style="color:{point.color}">{point.name}</span>: <b>{point.y}</b> <br/>'
    //   },
    //   series: [
    //     {
    //       name: "Amount",
    //       colorByPoint: true,
    //       data: [
    //         {
    //           name: "Investment",
    //           y: this.investmentVal
    //         },
    //         {
    //           name: "Current Proceeds",
    //           y: this.currentProcVal
    //         },
    //         {
    //           name: "Divestment",
    //           y: this.divestmentVal
    //         },
    //         {
    //           name: "Valuation",
    //           y: this.valuationVal
    //         }
    //       ]
    //     }
    //   ],
    // };
  }
}
