import { Component, Input, OnChanges, OnInit } from '@angular/core';
import * as Highcharts from 'highcharts';
import { Chart } from 'highcharts';
import { isNil } from 'lodash';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { ChartOptions } from '../../../models/chart-utils';
import { SimpleChanges } from '@angular/core';

import Exporting from 'highcharts/modules/exporting';
import funnel from 'highcharts/modules/funnel';

Exporting(Highcharts);
funnel(Highcharts);

@Component({
  selector: 'app-funnel-chart',
  templateUrl: './funnel-chart.component.html',
  styleUrls: ['./funnel-chart.component.css']
})
export class FunnelChartComponent implements OnInit {

  @Input() dataSource: any[];
  @Input() isLoading: boolean;
  @Input() chartConfig: ChartConfiguration;

  Highcharts: typeof Highcharts = Highcharts;
  updateFromInput: boolean = false;
  emptyDataSet: boolean = false;
  chartInstance: Highcharts.Chart;
  chartOptions: any = ChartOptions.FUNNEL_CHART_OPTIONS(null);

  constructor() {
  }

  ngOnInit(): void {
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!isNil(changes.dataSource.currentValue)) {
      this.drawChart(changes.dataSource.currentValue);
    }
  }

  drawChart(source: any[]) {
    this.emptyDataSet = source.length == 0;
    let series: any[] = [];
    if (this.chartConfig.title == 'Investors') {
      for (let i = source.length - 1; i >= 0; i--)
        series.push([source[i].status, source[i].value])
    }
    else {
      for (let n of source) {
        series.push([n.status, n.value]);
      }
    }
    this.updateFunnelChart(series);
  }

  updateFunnelChart(series: any[]) {
    this.chartOptions = ChartOptions.FUNNEL_CHART_OPTIONS(this.chartConfig);
    this.chartOptions.series[0].data = series;
    console.log({ series: this.chartOptions.series });
    this.updateFromInput = true;
  }

  setChartInstance(chartInstatnce: Chart) {
    this.chartInstance = chartInstatnce;
    console.log({ instance: chartInstatnce });
    setTimeout(() => {
      this.reflow();
    }, 100);
  }

  reflow() {
    this.chartInstance.reflow();
    console.log('refloww')
  }

  ngOnDestroy(): void {
  }
}
