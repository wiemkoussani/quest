import * as Highcharts from 'highcharts';
import { NumberFormatPipe } from 'utils-lib';

export class DashboardCharts {
  fundNames: any[] = [];
  totals: any = {};
  paidInLabel: string;
  barchart: any;
  fundChart: any;
  sectorPieChart: any;
  countryPieChart: any;
  overallSectorPieChart: any;
  overallCountryPieChart: any;

  constructor(private numberFormatPipe: NumberFormatPipe) {
    this.barchart = this.DASHBOARDCHART(numberFormatPipe)['BARCHART'];
    this.fundChart = this.DASHBOARDCHART(numberFormatPipe)['FUND_CHART'];
    this.sectorPieChart = this.DASHBOARDCHART(numberFormatPipe)['SECTOR_PIE_CHART'];
    this.countryPieChart = this.DASHBOARDCHART(numberFormatPipe)['COUNTRY_PIE_CHART'];
    this.overallSectorPieChart = this.DASHBOARDCHART(numberFormatPipe)['OVERALL_SECTOR_PIE_CHART'];
    this.overallCountryPieChart = this.DASHBOARDCHART(numberFormatPipe)['OVERALL_COUNTRY_PIE_CHART'];
  }

  public DASHBOARDCHART(numberFormatPipe): any {
    return {
      BARCHART: {
        chart: {
          type: 'column',
        },
        title: {
          text: '',
        },
        xAxis: {
          min: 0,
          max: 3,
          scrollbar: {
            enabled: true,
          },
          tickLength: 0,
          categories: [],
          crosshair: true,
        },
        yAxis: [
          {
            // Primary yAxis
            labels: {
              formatter() {
                var label = this.axis.defaultLabelFormatter.call(this);

                // Use thousands separator for four-digit numbers too
                if (/^[0-9]{4}$/.test(label)) {
                  return Highcharts.numberFormat(this.value, 0, '.', ',');
                }
                return label;
              },
              style: {
                color: Highcharts.getOptions().colors[1],
              },
            },
            title: {
              text: 'Amount',
              style: {
                color: Highcharts.getOptions().colors[1],
              },
            },
          },
          {
            // Secondary yAxis
            title: {
              text: 'Percentage',
              style: {
                color: Highcharts.getOptions().colors[0],
              },
            },
            labels: {
              formatter() {
                var label = this.axis.defaultLabelFormatter.call(this);

                // Use thousands separator for four-digit numbers too
                if (/^[0-9]{4}$/.test(label)) {
                  return Highcharts.numberFormat(this.value, 0, '.', ',');
                }
                return label;
              },
              style: {
                color: Highcharts.getOptions().colors[0],
              },
            },
            opposite: true,
          },
        ],
        tooltip: {
          shared: false,
          formatter() {
            return `${this.series.name}: ${numberFormatPipe.transform(this.y)}`;
          },
        },

        credits: {
          enabled: false,
        },
        plotOptions: {
          column: {
            borderRadius: 5,
            stacking: 'normal',
          },
        },
        series: [
          {
            color: '#3399CC',
            name: 'Paid-In Capital',
            type: 'column',
            yAxis: 0,
            data: [],
            stack: 'painInCap',
          },
          {
            color: '#FFCC66',
            name: 'Destributed Capital',
            type: 'column',
            yAxis: 0,
            data: [],
            stack: 'totDist',
          },
          {
            color: '#DDDF00',
            type: 'scatter',
            name: 'Gross Irr',
            yAxis: 1,
            data: [],
            marker: {
              radius: 4,
            },
            tooltip: {
              headerFormat: '{series.name}<br>',
              pointFormat: '<b>{point.y}</b>',
            },
            stack: 'gross',
          },
        ],
      },

      FUND_CHART: {
        chart: {
          type: 'column',
        },
        title: {
          text: '',
        },
        xAxis: {
          min: 0,
          max: 3,
          scrollbar: {
            enabled: true,
          },
          tickLength: 0,
          categories: [],
          crosshair: true,
        },
        yAxis: [
          {
            // Primary yAxis
            labels: {
              formatter() {
                var label = this.axis.defaultLabelFormatter.call(this);

                // Use thousands separator for four-digit numbers too
                if (/^[0-9]{4}$/.test(label)) {
                  return Highcharts.numberFormat(this.value, 0, '.', ',');
                }
                return label;
              },
              style: {
                color: Highcharts.getOptions().colors[1],
              },
            },
            title: {
              text: 'Amount',
              style: {
                color: Highcharts.getOptions().colors[1],
              },
            },
          },
          {
            // Secondary yAxis
            title: {
              text: 'Percentage',
              style: {
                color: Highcharts.getOptions().colors[0],
              },
            },
            labels: {
              formatter() {
                var label = this.axis.defaultLabelFormatter.call(this);

                // Use thousands separator for four-digit numbers too
                if (/^[0-9]{4}$/.test(label)) {
                  return Highcharts.numberFormat(this.value, 0, '.', ',');
                }
                return label;
              },
              style: {
                color: Highcharts.getOptions().colors[0],
              },
            },
            opposite: true,
          },
        ],
        tooltip: {
          shared: false,
          formatter() {
            return `${this.series.name}: ${numberFormatPipe.transform(this.y)}`;
          },
        },

        credits: {
          enabled: false,
        },
        plotOptions: {
          column: {
            borderRadius: 5,
            stacking: 'normal',
          },
        },
        series: [
          {
            color: '#3399CC',
            name: 'Paid-In Capital',
            type: 'column',
            yAxis: 0,
            data: [],
            stack: 'totalContribution',
          },
          {
            color: '#064C71',
            name: 'Residual Value',
            type: 'column',
            yAxis: 0,
            data: [],
            stack: 'totDist',
          },
          {
            color: '#FFCC66',
            name: 'Destributed Capital',
            type: 'column',
            yAxis: 0,
            data: [],
            stack: 'totDist',
          },
        ],
      },

      SECTOR_PIE_CHART: {
        lang: {
          drillUpText: '<< Back',
        },
        chart: {
          plotBackgroundColor: null,
          plotBorderWidth: null,
          plotShadow: false,
          type: 'pie',
        },

        title: {
          text: 'Distribution per sector',
        },
        tooltip: {
          pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
        },
        legend: {
          itemWidth: 90,
          layout: 'horizontal',
          maxHeight: 56,
          align: 'center',
          verticalAlign: 'bottom',
          y: 30,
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
            maxWidth: '90px',
          },
        },
        plotOptions: {
          pie: {
            allowPointSelect: true,
            cursor: 'pointer',
            dataLabels: {
              enabled: false,
            },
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
            data: [],
          },
        ],
        drilldown: {
          drillUpButton: {
            relativeTo: 'plotBox',
            position: {
              align: 'top',
              verticalAlign: 'right',
              y: -35,
              x: 280,
              width: 30,
              height: 30,
            },
            theme: {
              fill: 'white',
              'stroke-width': 1,
              stroke: 'silver',
              r: 0,
              states: {
                hover: {
                  fill: 'white',
                },
              },
            },
          },

          series: [],
        },
      },

      COUNTRY_PIE_CHART: {
        lang: {
          drillUpText: '<< Back',
        },
        chart: {
          plotBackgroundColor: null,
          plotBorderWidth: null,
          plotShadow: false,
          type: 'pie',
        },
        title: {
          text: 'Distribution per country',
        },
        tooltip: {
          pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
        },
        legend: {
          itemWidth: 80,
          layout: 'vertical',
          maxHeight: 56,
          align: 'right',
          verticalAlign: 'top',
          y: 30,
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
            showInLegend: true,
          },
        },
        series: [
          {
            name: 'Sector Participation',
            size: '100%',
            innerSize: '50%',
            showInLegend: true,
            dataLabels: {
              enabled: false,
            },
            colorByPoint: true,

            data: [],
          },
        ],
        drilldown: {
          drillUpButton: {
            relativeTo: 'plotBox',
            position: {
              align: 'top',
              verticalAlign: 'right',
              y: -35,
              x: 280,
              width: 30,
              height: 30,
            },
            theme: {
              fill: 'white',
              'stroke-width': 1,
              stroke: 'silver',
              r: 0,
              states: {
                hover: {
                  fill: 'white',
                },
              },
            },
          },

          series: [],
        },
      },

      OVERALL_SECTOR_PIE_CHART: {
        lang: {
          drillUpText: '<< Back',
        },
        chart: {
          plotBackgroundColor: null,
          plotBorderWidth: null,
          plotShadow: false,
          type: 'pie',
        },
        title: {
          text: 'Distribution per sector',
        },
        tooltip: {
          pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
        },
        legend: {
          itemWidth: 80,
          layout: 'vertical',
          maxHeight: 56,
          align: 'right',
          verticalAlign: 'top',
          y: 30,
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
            data: [],
          },
        ],
        drilldown: {
          drillUpButton: {
            relativeTo: 'spacingBox',
            position: {
              align: 'left',
              verticalAlign: 'top',
              y: 0,
              x: 0,
              width: 30,
              height: 30,
            },
            theme: {
              fill: '',
              'stroke-width': 1,
              stroke: 'silver',
              r: 0,
              states: {
                hover: {
                  fill: '',
                },
              },
            },
          },

          series: [],
        },
      },

      OVERALL_COUNTRY_PIE_CHART: {
        lang: {
          drillUpText: '<< Back',
        },
        chart: {
          plotBackgroundColor: null,
          plotBorderWidth: null,
          plotShadow: false,
          type: 'pie',
        },
        title: {
          text: 'Distribution per sector',
        },
        tooltip: {
          pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
        },
        legend: {
          itemWidth: 80,
          layout: 'vertical',
          maxHeight: 56,
          align: 'right',
          verticalAlign: 'top',
          y: 30,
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
            data: [],
          },
        ],
        drilldown: {
          drillUpButton: {
            relativeTo: 'spacingBox',
            position: {
              align: 'left',
              verticalAlign: 'top',
              y: 0,
              x: 0,
              width: 30,
              height: 30,
            },
            theme: {
              fill: '',
              'stroke-width': 1,
              stroke: 'silver',
              r: 0,
              states: {
                hover: {
                  fill: '',
                },
              },
            },
          },

          series: [],
        },
      },
    };
  }
}
