import { SelectItem } from 'primeng/api';
import { CapitalCallDistChartData } from './models/capital-call-dist-chart-data';
import { NumberFormatPipe } from '../shared/pipes/number-format.pipe';
export const CAPITAL_CALL_TABLE_ROWS: SelectItem[] = [
  { label: '30', value: 30 },
  { label: '50', value: 50 },
  { label: '60', value: 60 },
  { label: '80', value: 80 },
  { label: '100', value: 100 },
  { label: '120', value: 120 },
  { label: '140', value: 140 },
  { label: '160', value: 160 },
  { label: '180', value: 180 },
  { label: '200', value: 200 },
  { label: 'All', value: 'ALL' },
];

export const SHAREHOLDING_TABLE_ROWS: SelectItem[] = [
  { label: '30', value: 30 },
  { label: '40', value: 40 },
  { label: '60', value: 60 },
  { label: '80', value: 80 },
  { label: '100', value: 100 },
  { label: '120', value: 120 },
  { label: '140', value: 140 },
  { label: '160', value: 160 },
  { label: '180', value: 180 },
  { label: '200', value: 200 },
  { label: 'All', value: 'ALL' },
];

export const CONVERTERS: any = {
  numberFormat(number) {
    var pipe: NumberFormatPipe = new NumberFormatPipe();
    return pipe.transform(number);
  },
};

export const CAPITAL_CALL_DISTRIBUTION_BARCHART = (data: CapitalCallDistChartData) => {
  return {
    title: {
      text: data.title,
    },
    xAxis: {
      min: data.minX,
      max: data.maxX,
      categories: data.years,
    },
    tooltip: {
      formatter() {
        return `${this.series.name}: ${CONVERTERS.numberFormat(this.y)}`;
      },
    },

    credits: {
      enabled: false,
    },
    series: [
      {
        type: 'column',
        color: '#3399CC',
        name: 'Capital Call',
        data: data.capitalCallAmount,
      },
      {
        type: 'column',
        color: '#FFCC66',
        name: 'Distribution',
        data: data.distributedAmount,
      } /* {
            color: '#EB6E1F',
            name: 'Residual Value',
            data: data.residualAmount
        }, {
            color: '#6EABCD',
            name: 'Total Value',
            data: data.sum
        }, */,
      {
        type: 'spline',
        name: 'Net Cashflow',
        data: data.netCashflow,
        marker: {
          lineWidth: 2,
          lineColor: '#6EABCD',
          fillColor: 'white',
        },
      },
    ],
  };
};
export const SHAREHOLDING_PIECHART_WITH_TREE = (series: any[], title: string) => {
  return {
    chart: {
      type: 'pie',
    },
    title: {
      text: '',
    },
    plotOptions: {
      pie: {
        shadow: false,
        center: ['50%', '50%'],
      },
      series: {
        point: {
          events: {
            mouseOver() {
              var chart = this.series.chart;
              if (!chart.lbl) {
                chart.lbl = chart.renderer
                  .label('')
                  .attr({
                    padding: 10,
                    r: 10,
                    fill: '#565656',
                  })
                  .css({
                    color: '#FFFFFF',
                  })
                  .add();
              }
              chart.lbl.show().attr({
                text:
                  this.name != ''
                    ? `${this.name}: ${(Math.round(this.y * 100) / 100).toFixed(2)}%`
                    : 'Choose Shareholder',
              });
            },
          },
        },
        events: {
          mouseOut() {
            if (this.chart.lbl) {
              this.chart.lbl.hide();
            }
          },
        },
      },
    },
    tooltip: {
      valueSuffix: '%',
      enabled: false,
    },
    series,
    // series: [{
    //   name: 'Browsers',
    //   data: [	{
    //     color: "#90ed7d",
    //     name: "Chrome",
    //     y: 60
    //   }, {
    //     color: "#434348",
    //     name: "Firefox",
    //     y: 40
    //   }
    //   ],
    //   size: '100%',
    //   dataLabels: {
    //     formatter: function () {
    //       return this.y > 1 ? this.point.name + '<br>  ' + this.point.y + '%' : null;
    //     },
    //     color: '#ffffff',
    //     distance: -30
    //   }
    // },
    //
    //
    //   {
    //     name: 'Versions',
    //     data: [	{
    //       color: "rgb(195,255,176)",
    //       name: "Chrome v65.0",
    //       y: 30
    //     }, {
    //       color: "rgb(192,255,173)",
    //       name: "Chrome v64.0",
    //       y:30
    //     },{
    //       color: "rgb(118,118,123)",
    //       name: "Firefox v58.0",
    //       y: 20
    //     }, {
    //       color: "rgb(112,112,117)",
    //       name: "Firefox v57.0",
    //       y: 20
    //     }
    //     ],
    //     size: '50%',
    //
    //     dataLabels: {
    //       formatter: function () {
    //         // display only if larger than 1
    //         return this.y > 100 ? '<b>' + this.point.name + ':</b> ' +
    //           this.y + '%' : null;
    //       }
    //     },
    //     id: 'versions'
    //   },
    //
    //
    //   {
    //     name: 'test',
    //     data: [	{
    //       color: "rgb(255,255,255)",
    //       name: "",
    //       y:60
    //     },{
    //       color: "rgb(118,118,123)",
    //       name: "test5",
    //       y: 20
    //     }, {
    //       color: "rgb(112,112,117)",
    //       name: "test6",
    //       y: 20
    //     }
    //     ],
    //     size: '25%',
    //
    //     dataLabels: {
    //       formatter: function () {
    //         // display only if larger than 1
    //         return this.y > 100 ? '<b>' + this.point.name + ':</b> ' +
    //           this.y + '%' : null;
    //       }
    //     },
    //     id: 'test'
    //   }
    //
    //
    // ],
    responsive: {
      rules: [
        {
          condition: {
            maxWidth: 400,
          },
          chartOptions: {
            series: [
              {},
              {
                id: 'test',
                dataLabels: {
                  enabled: false,
                },
              },
            ],
          },
        },
      ],
    },
  };
};

export const SHAREHOLDING_PIECHART = (data: any[], title: string) => {
  return {
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: 'pie',
    },
    title: {
      text: title,
    },
    tooltip: {
      pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
    },
    legend: {
      itemWidth: 120,
      layout: 'horizontal',
      maxHeight: 100,
      align: 'center',
      verticalAlign: 'bottom',
      y: 20,

      navigation: {
        activeColor: '#3E576F',
        animation: true,
        arrowSize: 12,
        inactiveColor: '#CCC',
        style: {
          fontWeight: 'bold',
          color: '#333',
          fontSize: '12px',
        },
      },
      itemStyle: {
        color: '#000000',
        fontWeight: 'bold',
        textOverflow: 'ellipsis',
        maxWidth: '70px',
      },
    },
    plotOptions: {
      pie: {
        allowPointSelect: true,
        cursor: 'pointer',
        dataLabels: {
          enabled: false,
        },
        colors: [
          '#3399CC',
          '#FFCC66',
          '#064C71',
          '#DDDF00',
          '#24CBE5',
          '#68B4F2',
          '#EB6E1F',
          '#43C184',
          '#E78106',
          '#6EABCD',
          '#6DD5A3',
          '#007C40',
          '#05A156',
          '#FFB358',
          '#FFA233',
          '#2777A2',
          '#43C184',
          '#24B26D',
          '#E74006',
        ],
        showInLegend: true,
      },
    },
    series: [
      {
        name: 'Percentage',
        size: '100%',
        innerSize: '50%',
        showInLegend: true,
        dataLabels: {
          enabled: false,
        },
        colorByPoint: true,
        data,
      },
    ],
  };
};
