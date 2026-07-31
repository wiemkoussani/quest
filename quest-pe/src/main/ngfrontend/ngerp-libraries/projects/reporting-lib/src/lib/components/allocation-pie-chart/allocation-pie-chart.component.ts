import { Component, Input, OnChanges, OnInit, SimpleChanges } from '@angular/core';
import { ChartService } from '../../services/chart.service';
import * as Highcharts from 'highcharts';
import { ChartConfig } from 'models-lib';

@Component({
  selector: 'lib-allocation-pie-chart',
  templateUrl: './allocation-pie-chart.component.html',
  styleUrls: ['./allocation-pie-chart.component.css'],
})
export class AllocationPieChartComponent implements OnInit, OnChanges {
  @Input() data: any[];
  @Input() type: string;
  @Input() height: number;
  @Input() width: number;
  @Input() legendPosition: any;
  @Input() title: string;

  pieChartOptions: any;
  Highcharts = Highcharts;
  chartConstructor = 'chart';
  constructor(private chartService: ChartService) {}

  ngOnInit(): void {
    this.drawChart(this.type, this.data);
  }

  ngOnChanges(changes: SimpleChanges) {
    if (changes.data) {
      this.drawChart(this.type, this.data);
    }
  }

  drawChart(type: String, source: any[]) {
    let chartConfig: ChartConfig;
    let dataSeries: any[] = [];
    let dataDrilldownSeries: any[] = [];
    let level: number = 0;
    for (let n of source) {
      dataSeries.push({
        name: n.name,
        y: n.percentage,
        drilldown: n.nodes.length == 0 ? null : `drill_${level}_${n.name}`,
      });
      this.addDrilldown(dataDrilldownSeries, n, level);
    }
    chartConfig = new ChartConfig(
      dataSeries,
      dataDrilldownSeries,
      this.width,
      this.height,
      this.legendPosition,
      this.title,
    );
    if (type == 'sector') this.updateSectorPieChartSeries(chartConfig);
    if (type == 'country') this.updateCountryPieChartSeries(chartConfig);
  }

  addDrilldown(drilldownSeries: any[], node: any, level: number) {
    let data: any[] = [];
    let nextLevel: number = level + 1;
    if (level < 3) {
      for (let n of node.nodes) {
        data.push({
          name: n.name,
          y: n.percentage,
          drilldown: n.nodes.length == 0 ? null : `drill_${nextLevel}_${n.name}`,
        });
        this.addDrilldown(drilldownSeries, n, level + 1);
      }
      drilldownSeries.push({
        name: node.name,
        id: `drill_${level}_${node.name}`,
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
  updateSectorPieChartSeries(chartConfig: ChartConfig) {
    this.pieChartOptions = this.chartService.updateSectorPieChartSeries(chartConfig);
  }
  updateCountryPieChartSeries(chartConfig: ChartConfig) {
    this.pieChartOptions = this.chartService.updateCountryPieChartSeries(chartConfig);
  }
}
