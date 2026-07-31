import { Component, Input, OnChanges, OnInit } from '@angular/core';
import * as Highcharts from 'highcharts';
import { Chart } from 'highcharts';
import { isNil } from 'lodash';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { ChartOptions } from '../../../models/chart-utils';
import { SimpleChanges } from '@angular/core';


@Component({
  selector: 'app-grouped-bar-line-chart',
  templateUrl: './grouped-bar-line-chart.component.html',
  styleUrls: ['./grouped-bar-line-chart.component.css']
})
export class GroupedBarLineChartComponent implements OnInit, OnChanges {

  updateFromInput: boolean = false;
  @Input() dataSource: any[];
  @Input() isLoading: any;
  @Input() chartConfig: ChartConfiguration;
  emptyDataSet: boolean = false;
  Highcharts: typeof Highcharts = Highcharts;
  chartOptions = ChartOptions.GROUPED_BAR_LINE_CHART_OPTIONS(null);
  chartInstance: Chart;
  _chartConfig: any;

  constructor() {
  }

  ngOnInit() {
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.emptyDataSet = changes.dataSource.currentValue.length == 0;
      this.drawChart(changes.dataSource.currentValue);
    }
  }

  drawChart(source) {
    let categories: any = [];
    let planifiedActions: any = [];
    let closedActions: any = [];
    let remainingActions: any = [];
    let theoricComletionRate: any = [];
    let completionRate: any = [];
    for (let n of source) {
      categories.push(n.quarter);
      planifiedActions.push(n.planifiedActions);
      closedActions.push(n.closedActions);
      remainingActions.push(n.remainingActions);
      theoricComletionRate.push(n.theoricCompletionRate);
      completionRate.push(n.completionRate);
    }
    this.updateChart(categories, planifiedActions, closedActions, remainingActions, theoricComletionRate, completionRate);
  }


  updateChart(categories: any[], planifiedActions: any[], closedActions: any[], remainingActions: any[], theoricComletionRate: any[], completionRate: any[]) {
    this.chartOptions.xAxis.categories = categories;
    this.chartOptions.series[0].data = planifiedActions;
    this.chartOptions.series[1].data = closedActions;
    this.chartOptions.series[2].data = remainingActions;
    this.chartOptions.series[3].data = theoricComletionRate;
    this.chartOptions.series[4].data = completionRate;
    this.updateFromInput = true;
  }

  setChartInstance(chart) {
    this.chartInstance = chart;
    setTimeout(() => {
      this.chartInstance.reflow();
    }
      , 100);
  }

  reflow() {
    this.chartInstance.reflow();
  }

}
