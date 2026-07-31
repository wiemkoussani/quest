import {Component, Input, OnChanges, OnInit} from '@angular/core';
import * as Highcharts from 'highcharts';
import {noop} from 'rxjs';
import {isNil} from 'lodash';
import {ChartOptions} from '../../../models/chart-utils';
import {ChartConfiguration} from '../../../models/chart-configuration';
import {SimpleChanges} from '@angular/core';

@Component({
  selector: 'column-chart-drilldown',
  templateUrl: './column-chart-drilldown.component.html',
  styleUrls: ['./column-chart-drilldown.component.css']
})
export class ColumnChartDrilldownComponent implements OnInit, OnChanges {

  @Input() dataSource: any[];
  @Input() isLoading: any;
  @Input() chartConfig: any;

  Highcharts: typeof Highcharts = Highcharts;
  barChartInstance: Highcharts.Chart;
  barChart = ChartOptions.BARCHART_OPTIONS(null);
  updateFromInput: boolean = false;
  emptyDataSet: boolean = false;
  drillDownLevels: number = 1;

  constructor() {
  }

  ngOnInit() {
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.drawChart(changes.dataSource.currentValue);
    }
  }

  drawChart(source: any[]) {
    this.emptyDataSet = source.length == 0;
    this.drillUp();
    let seriesData: any[] = [];
    let drilldownSeriesData: any[] = [];
    let level: number = 1;
    if (!isNil(source)) {
      for (let n of source) {
        let entry: any = {};
        entry.name = n.name;
        entry.y = n.amount;
        entry.amountFormatted = n.amountFormatted;
        this.chartConfig.withDrilldown ? entry.drilldown = 'Drilldown  Of ' + n.name + ' Level ' + level : noop();
        seriesData.push(entry);
        this.chartConfig.withDrilldown ? this.addDrilldown(drilldownSeriesData, n, level) : noop();
      }
    }
    this.updateBarChart(seriesData, drilldownSeriesData);
  }

  addDrilldown(drilldownSeries: any[], node: any, level: number) {
    this.drillDownLevels ++;
    let data: any[] = [];
    let nextLevel: number = level + 1;
    if (!isNil(node.nodes) && node.nodes.length != 0) {
      for (let n of node.nodes) {
        data.push(
          {
            name: n.name,
            y: n.amount,
            amountFormatted: n.amountFormatted,
            drilldown: 'Drilldown  Of ' + n.name + ' Level ' + nextLevel
          }
        );
        this.addDrilldown(drilldownSeries, n, level + 1);
      }
      drilldownSeries.push(
        {
          name: this.chartConfig.seriesName,
          id: 'Drilldown  Of ' + node.name + ' Level ' + level,
          showInLegend: true,
          dataLabels: {
            enabled: false
          },
          colorByPoint: true,
          data: data,
        }
      )
    }
  }

  updateBarChart(data: any[], drilldown: any[]) {
    this.barChart = ChartOptions.BARCHART_OPTIONS(this.chartConfig);
    this.barChart.series[0].data = data;
    this.barChart.drilldown.series = drilldown;
    this.updateFromInput = true;
  }

  setBarChartInstance(chart: Highcharts.Chart) {
    this.barChartInstance = chart;
    this.reflow();
  }

  reflow() {
    setTimeout(() => this.barChartInstance.reflow(), 100);
  }

  drillUp() {
    let i: number = 1;
    while (i < this.drillDownLevels) {
      i++;
      this.barChartInstance ? this.barChartInstance.drillUp() : noop();
    }
  }
}
