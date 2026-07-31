import { Injectable } from '@angular/core';
import * as Highcharts from 'highcharts';
import { NumberFormatPipe } from 'utils-lib';
import { isNil } from 'lodash';
import { ChartConfig } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class ChartService {
  constructor() {}

  updateFundChartSeries(categories: any[], data: any, graphCordinates: any, numberFormatPipe: NumberFormatPipe): any {
    return {
      chart: {
        type: 'column',
      },
      title: {
        text: '',
      },
      xAxis: {
        min: graphCordinates.min,
        max: graphCordinates.max,
        scrollbar: {
          enabled: true,
        },
        tickLength: 0,
        categories,
        crosshair: true,
        labels: {
          formatter() {
            if (this.chart.series[0].xAxis.categories.indexOf(this.value) == -1) {
              return null;
            }
            return this.value;
          },
        },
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
              color: Highcharts.getOptions().colors[1],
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
              color: Highcharts.getOptions().colors[1],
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
          color: '#ffcc66',
          type: 'column',
          name: ' Total Contribution',
          yAxis: 0,
          data: data.totalContribution,
          stack: 'totalContribution',
        },
        {
          color: '#EB6E1F',
          name: 'Residual Value',
          type: 'column',
          yAxis: 0,
          data: data.residualValues,
          stack: 'totDist',
        },
        {
          color: '#3399CC',
          name: 'Distributed Capital',
          type: 'column',
          yAxis: 0,
          data: data.distributedCapital,
          stack: 'totDist',
        },
      ],
    };
  }

  updateBarChartSeries(categories: any[], data: any, graphCordinates: any, numberFormatPipe: NumberFormatPipe): any {
    return {
      chart: {
        type: 'column',
      },
      title: {
        text: '',
      },
      xAxis: {
        min: graphCordinates.min,
        max: graphCordinates.max,
        scrollbar: {
          enabled: true,
        },
        tickLength: 0,
        categories, //fundNames,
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
              color: Highcharts.getOptions().colors[1],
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
              color: Highcharts.getOptions().colors[1],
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
          color: '#ffcc66',
          type: 'column',
          name: data.paidInLabel,
          yAxis: 0,
          data: data.paidInCap,
          stack: 'painInCap',
        },
        {
          color: '#3399CC',
          name: 'Distributed Capital',
          type: 'column',
          yAxis: 0,
          data: data.distCap,
          stack: 'totDist',
        },
        {
          color: '#6EABCD',
          type: 'scatter',
          name: 'Gross IRR',
          yAxis: 1,
          data: data.grossIrr,
          marker: {
            radius: 8,
          },
          tooltip: {
            headerFormat: '{series.name}<br>',
            pointFormat: '<b>{point.y}</b>',
          },
          stack: 'gross',
        },
      ],
    };
  }

  updateCountryPieChartSeries(chartConfig: ChartConfig): any {
    let pieChart: any = {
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
        text: chartConfig.title,
      },
      tooltip: {
        pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
      },
      legend: {
        itemWidth: 100,
        layout: 'horizontal',
        maxHeight: 56,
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
          maxWidth: '100px',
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
          data: chartConfig.series,
        },
      ],
      drilldown: {
        drillUpButton: {
          relativeTo: 'plotBox',
          position: {
            align: 'top',
            verticalAlign: 'right',
            y: -30,
            x: 280,
            width: 30,
            height: 30,
          },
          theme: {
            fill: '#3299cd33',
            'stroke-width': 0,
            stroke: 'silver',
            r: 0,
            states: {
              hover: {
                fill: '#7cb5ec',
              },
            },
          },
        },
        series: chartConfig.drilldowns,
      },
    };
    if (!isNil(chartConfig.width)) {
      pieChart.chart.width = chartConfig.width;
    }
    if (!isNil(chartConfig.height)) {
      pieChart.chart.height = chartConfig.height;
    }
    if (!isNil(chartConfig.legend)) {
      pieChart.legend = chartConfig.legend;
    }
    return pieChart;
  }
  updateSectorPieChartSeries(chartConfig: ChartConfig): any {
    let pieChart: any = {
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
        text: chartConfig.title,
      },
      tooltip: {
        pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
      },
      legend: {
        itemWidth: 100,
        layout: 'horizontal',
        maxHeight: 56,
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
          maxWidth: '100px',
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
          data: chartConfig.series,
        },
      ],
      drilldown: {
        drillUpButton: {
          relativeTo: 'plotBox',
          position: {
            align: 'top',
            verticalAlign: 'right',
            y: -36,
            x: 280,
            width: 30,
            height: 30,
          },
          theme: {
            fill: '#3299cd33',
            'stroke-width': 0,
            stroke: 'silver',
            r: 0,
            states: {
              hover: {
                fill: '#7cb5ec',
              },
            },
          },
        },
        series: chartConfig.drilldowns,
      },
    };
    if (!isNil(chartConfig.width)) {
      pieChart.chart.width = chartConfig.width;
    }
    if (!isNil(chartConfig.height)) {
      pieChart.chart.height = chartConfig.height;
    }
    if (!isNil(chartConfig.legend)) {
      pieChart.legend = chartConfig.legend;
    }
    return pieChart;
  }
}
