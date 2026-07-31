import { WindowConfig } from 'window-lib';

export const SHAREHOLDER_CONFIG: WindowConfig = {
  width: 550,
  title: '',
};

export const SHAREHOLDING_STATS_CONFIG: WindowConfig = {
  width: 400,
  title: '',
};
export const ESG_STATS_CONFIG: WindowConfig = {
  width: 290,
  centered: true,
};
export const VISIT_HISTORY_STATS_CONFIG: WindowConfig = {
  width: 550,
  centered: true,
};

export const STATUS_CONFIG: WindowConfig = {
  width: 500,
};

export const SHAREHOLDER_FILTER_FIELDS: string[] = [
  'shareholder.name',
  'type.value',
  'date',
  'amount',
  'sharesCount',
  'hold',
  'expected',
];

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
    //   data: [    {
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
    //     data: [    {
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
    //     data: [    {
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
