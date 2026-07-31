import { ChartConfiguration } from './chart-configuration';
import { isNil } from 'lodash';

export enum ChartTypes {
  ALL,
  OTHER,
  EXISTING,
  ONGOING,
}

export class ChartOptions {
  static STACKED_BAR_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
    let simpleStackedBarChart = {
      lang: {
        drillUpText: 'Go Back',
      },
      chart: {
        type: 'column',
      },
      title: {
        text: !isNil(chartConfig) ? chartConfig.title : '',
      },
      xAxis: {
        type: 'category',
      },
      yAxis: {
        gridLineWidth: 0,
      },
      tooltip: {
        pointFormat: '{series.name}: <b>{point.y}</b>',
      },
      legend: {
        enabled: true,
      },
      plotOptions: {
        series: {
          stacking: 'normal',
          borderWidth: 0,
          dataLabels: {
            enabled: false,
          },
        },
      },
      series: [],
      exporting: {
        buttons: {
          contextButton: {
            menuItems: [
              'viewFullscreen',
              'printChart',
              'separator',
              'downloadPNG',
              'downloadJPEG',
              'downloadPDF',
              'downloadSVG',
              'separator',
              'downloadXLS',
            ],
          },
        },
      },
    };
    return simpleStackedBarChart;
  }

  static PIECHART_OPTIONS(chartOptions: ChartConfiguration): any {
    return {
      lang: {
        drillUpText: 'Go Back',
      },
      chart: {
        plotBackgroundColor: null,
        plotBorderWidth: null,
        plotShadow: false,
        type: 'pie',
        events: {
          load() {
            var data = [];
            this.series[0].data.forEach((p) => {
              data.push({
                name: p.name,
                y: p.percentage,
                color: 'transparent',
                borderColor: 'transparent',
              });
            });

            var s1 = this.addSeries({
              name: 'Percents',
              data,
            });
          },
        },
      },
      title: {
        text: !isNil(chartOptions) ? chartOptions.title : '',
      },
      tooltip: {
        pointFormat: '{series.name}: <b>{point.percentage:.1f}%</b>',
      },
      legend: {
        itemWidth: 100,
        layout: 'vertical',
        maxHeight: 100,
        align: 'right',
        verticalAlign: 'top',
        y: 50,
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
          name: !isNil(chartOptions) ? chartOptions.seriesName : 'participation',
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
      exporting: {
        buttons: {
          contextButton: {
            menuItems: [
              'viewFullscreen',
              'printChart',
              'separator',
              'downloadPNG',
              'downloadJPEG',
              'downloadPDF',
              'downloadSVG',
              'separator',
              'downloadXLS',
            ],
          },
        },
      },
    };
  }
}
