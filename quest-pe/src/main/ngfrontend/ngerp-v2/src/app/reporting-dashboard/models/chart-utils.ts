import { isNil } from 'lodash';
import { noop } from 'rxjs';
import * as Highcharts from 'highcharts';
import { ChartConfiguration } from './chart-configuration';

export class ChartOptions {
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
      },
      title: {
        text: !isNil(chartOptions) ? chartOptions.title : '',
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
      drilldown: {
        drillUpButton: {
          position: {
            align: 'top',
            verticalAlign: 'left',
            x: 30,
          },
        },
        series: [],
      },
    };
  }

  static STACKED_BAR_CHART_OPTIONS(chartConfig: ChartConfiguration): any {
    let stackedBarChartWithDrillDown = {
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
      tooltip: {
        pointFormat: '{series.name}: <b>{point.amountFormatted}</b>',
      },
      legend: {
        enabled: false,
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
      drilldown: {
        drillUpButton: {
          position: {
            align: 'top',

            verticalAlign: 'left',
          },
        },
        series: [],
      },
    };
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
      tooltip: {
        pointFormat: '{series.name}: <b>{point.amountFormatted}</b>',
      },
      legend: {
        enabled: false,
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
    };
    if (chartConfig.withDrilldown) {
      return stackedBarChartWithDrillDown;
    }
    return simpleStackedBarChart;
  }

  MAP_CHART_OPTIONS(mapWorld, type): any {
    return {
      chart: {
        map: mapWorld,
        events: {
          load() {
            this.mapZoom(0.4);
          },
        },
      },
      title: {
        text: '',
      },
      subtitle: {
        text: '',
      },
      mapNavigation: {
        enabled: true,
        buttonOptions: {
          verticalAlign: 'top',
        },
      },
      plotOptions: {
        series: {
          tooltip: {
            headerFormat: '',
            pointFormat: `<b>{point.name}</b><br>` + `<b>N° ${type}: {point.value}</b><br>`,
          },
        },
        mappoint: {
          tooltip: {
            headerFormat: '',
            pointFormat:
              '<b>{point.countryName}</b><br>' +
              '<b>Irr</b>: {point.irr}<br>' +
              '<b>N° Exited Companies</b>: {point.numberOfExitedCompanies}<br>' +
              '<b>N° In Portfolio Companies</b>: {point.numberOfInPortfolioCompanies}',
          },
        },
      },
      legend: {
        enabled: false,
      },
      colorAxis: {
        min: 0,
      },
      series: [
        {
          name: 'world',
          nullColor: '#eeeeee',
          color: '#E0E0E0',
          states: {
            hover: {
              color: '#3399cc',
            },
          },
          allAreas: true,
          data: [],
        } as Highcharts.SeriesMapOptions,
        {
          type: 'mappoint',
          name: 'Countries',
          color: '#eb6e1f',
          dataLabels: {
            enabled: false,
            format: '{point.name}',
          },
          data: [],
        },
      ],
    };
  }


}
