import { Component, Input, OnInit, SimpleChanges } from '@angular/core';
import * as Highcharts from 'highcharts';
import { isNil } from 'lodash';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { ChartOptions } from '../../../models/chart-utils';

import More from 'highcharts/highcharts-more';
import Tree from 'highcharts/modules/treemap';
import Heatmap from 'highcharts/modules/heatmap';
More(Highcharts);
Tree(Highcharts);
Heatmap(Highcharts);


@Component({
  selector: 'app-tree-map-chart',
  templateUrl: './tree-map-chart.component.html',
  styleUrls: ['./tree-map-chart.component.css']
})
export class TreeMapChartComponent implements OnInit {

  updateFromInput: boolean = false;
  @Input() dataSource: any[];
  @Input() isLoading: any;
  @Input() chartConfig: ChartConfiguration;
  @Input() type: String;
  emptyDataSet: boolean = false;
  Highcharts: typeof Highcharts = Highcharts;
  chartOptions = ChartOptions.TREE_MAP_CHART_OPTIONS(null);
  chartInstance: Highcharts.Chart;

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
    let data: any = [];
    let i: number = 0;
    source.forEach(element => {
      let obj = { id: element.name, name: element.name, color: Highcharts.getOptions().colors[i] }
      i += 1;
      if (i == 9) { i = 0 };
      data.push(obj);
      element.childrens.forEach(el => {
        let ob = { name: el.name, parent: el.parentName, value: el.amount };
        data.push(ob);
      });
    });
    this.updateChart(data);
  }


  updateChart(data: any[]) {
    this.chartOptions.series[0].data = data;
    if (this.type == 'Investor') {
      this.chartOptions.title.text = 'Investor Commitments By Fund';
    }
    else {
      this.chartOptions.title.text = 'Fund Commitments By Investor';
    }
    this.updateFromInput = true;
  }

  setChartInstance(chart) {
    this.chartInstance = chart;
    setTimeout(() => {
      this.chartInstance.reflow();
    }, 100);
  }

  reflow() {
    this.chartInstance.reflow();
  }

}
