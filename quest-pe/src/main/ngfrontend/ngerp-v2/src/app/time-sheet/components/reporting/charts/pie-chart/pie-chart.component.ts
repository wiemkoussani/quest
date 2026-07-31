import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import * as Highcharts from 'highcharts';
import { noop } from 'rxjs';
import { isNil } from 'lodash';
import { ChartOptions } from '../../../../models/chart-utils';
import ExportDataModule from 'highcharts/modules/export-data';

ExportDataModule(Highcharts);

@Component({
  selector: 'pie-chart',
  templateUrl: './pie-chart.component.html',
  styleUrls: ['./pie-chart.component.css'],
})
export class PieChartComponent implements OnInit, OnChanges {
  @Input() dataSource;
  @Input() isLoading: any;
  @Input() chartConfig: any;

  Highcharts: typeof Highcharts = Highcharts;
  chartInstance: Highcharts.Chart;
  updateFromInput: boolean = false;
  pieChart = ChartOptions.PIECHART_OPTIONS(null);
  emptyDataSet: boolean = false;
  drillDownLevels: number = 1;

  colors: any[] = ['#004B5E', '#C9A964', '#1D8288', '#D9D9D9', '#997300', '#7F7F7F', '#FFC000'];

  constructor() {}

  ngOnInit() {}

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
    let i = 0;
    if (!isNil(source)) {
      for (let n of source) {
        let entry: any = {};
        entry.name = n.label;
        entry.y = n.volume;
        !isNil(this.colors[i]) ? (entry['color'] = this.colors[i]) : noop();
        this.chartConfig.withDrilldown ? (entry.drilldown = `Drilldown ` + ` Of ${n.name} Level ${level}`) : noop();
        seriesData.push(entry);
        i++;
        this.chartConfig.withDrilldown ? this.addDrilldown(drilldownSeriesData, n, level) : noop();
      }
    }
    this.updatePieChart(seriesData, drilldownSeriesData);
  }

  addDrilldown(drilldownSeries: any[], node: any, level: number) {
    this.drillDownLevels++;
    let data: any[] = [];
    let nextLevel: number = level + 1;
    if (!isNil(node.nodes) && node.nodes.length != 0) {
      for (let n of node.nodes) {
        data.push({
          name: n.label,
          y: n.percentage,
          drilldown: `Drilldown ` + ` Of ${n.name} Level ${nextLevel}`,
        });
        this.addDrilldown(drilldownSeries, n, level + 1);
      }
      drilldownSeries.push({
        name: 'participation',
        id: `Drilldown ` + ` Of ${node.name} Level ${level}`,
        size: '100%',
        innerSize: '50%',
        showInLegend: true,
        dataLabels: {
          enabled: false,
        },
        colorByPoint: true,
        data,
      });
    }
  }

  updatePieChart(data: any[], drilldown: any[]) {
    this.pieChart = ChartOptions.PIECHART_OPTIONS(this.chartConfig);
    this.pieChart.series[0].data = data;
    this.updateFromInput = true;
  }

  drillUp() {
    let i: number = 1;
    while (i < this.drillDownLevels) {
      i++;
      this.chartInstance ? this.chartInstance.drillUp() : noop();
    }
  }
}
