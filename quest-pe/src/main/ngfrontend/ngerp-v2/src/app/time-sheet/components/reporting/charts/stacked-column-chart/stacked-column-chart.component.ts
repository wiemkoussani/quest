import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { noop } from 'rxjs';
import * as Highcharts from 'highcharts';
import { Chart } from 'highcharts';
import Drilldown from 'highcharts/modules/drilldown';
import { ChartOptions } from '../../../../models/chart-utils';
import { isNil } from 'lodash';
import { ChartConfiguration } from '../../../../models/chart-configuration';

Drilldown(Highcharts);

@Component({
  selector: 'stacked-column-chart',
  templateUrl: './stacked-column-chart.component.html',
  styleUrls: ['./stacked-column-chart.component.css'],
})
export class StackedColumnChartComponent implements OnInit, OnChanges {
  @Input() dataSource: any;
  @Input() isLoading: any;
  @Input() chartConfig: ChartConfiguration;

  Highcharts: typeof Highcharts = Highcharts;
  chartInstance: Highcharts.Chart;
  updateFromInput: boolean = false;
  chartOptions = ChartOptions.STACKED_BAR_CHART_OPTIONS(new ChartConfiguration());
  emptyDataSet: boolean = false;
  colors: any[] = ['#004B5E', '#C9A964', '#1D8288', '#D9D9D9', '#997300', '#7F7F7F', '#FFC000'];

  constructor() {}

  ngOnInit(): void {}

  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.drawChart(changes.dataSource.currentValue);
    }
  }

  drawChart(source: any[]) {
    this.emptyDataSet = source.length == 0;
    this.chartConfig.withDrilldown ? this.drillUp() : noop();
    let dataDrilldownSeries: any[] = [];
    let series: any[] = [];
    let level: number = 1;
    let i = 0;
    source.map((entry: any) => {
      let data: any[] = [];
      entry.monthlyWorkLoadBreakDown.map((mwb: any) => {
        let obj: any = {};
        obj.name = mwb.month;
        obj.y = mwb.volume;
        this.chartConfig.withDrilldown
          ? (obj.drilldown = `DrillDown Of ${entry.name} Level ${level} Year ${mwb.year}`)
          : noop();
        data.push(obj);
        this.chartConfig.withDrilldown
          ? this.addDrillDown(dataDrilldownSeries, mwb, level, mwb.year, entry.name)
          : noop();
      });
      let item = { name: entry.activity, data };
      !isNil(this.colors[i]) ? (item['color'] = this.colors[i]) : noop();
      series.push(item);
      i++;
    });

    this.updateStackedBarChart(series, dataDrilldownSeries);
  }

  addDrillDown(drilldownSeries: any[], node: any, level: number, year: number, entryName: string) {
    let data: any[] = [];
    let nextLevel: number = level + 1;
    if (!isNil(node.nodes) && node.nodes.length != 0) {
      if (node.nodes.length != 0) {
        for (let n of node.nodes) {
          data.push({
            name: n.name,
            y: n.amount,
            amountFormatted: n.amountFormatted,
            drilldown: `DrillDown Of ${n.name} Level ${nextLevel} Year ${year}`,
          });
          this.addDrillDown(drilldownSeries, n, level + 1, year, n.name);
        }
      }
      drilldownSeries.push({
        name: entryName,
        id: `DrillDown Of ${entryName} Level ${level} Year ${year}`,
        showInLegend: true,
        dataLabels: {
          enabled: false,
        },
        colorByPoint: true,
        data,
      });
    }
  }

  updateStackedBarChart(series: any[], dataDrilldownSeries: any[]) {
    this.chartOptions = ChartOptions.STACKED_BAR_CHART_OPTIONS(this.chartConfig);
    this.chartOptions.series = series;
    if (this.chartConfig.withDrilldown) {
      this.chartOptions.drilldown ? (this.chartOptions.drilldown.series = dataDrilldownSeries) : noop();
    }
    this.updateFromInput = true;
  }

  setChartInstance(chart: Chart) {
    this.chartInstance = chart;
    setTimeout(() => {}, 100);
  }

  drillUp() {
    let i: number = 1;
    while (i < this.chartConfig.drillDownLevels) {
      i++;
      this.chartInstance ? this.chartInstance.drillUp() : noop();
    }
  }
}
