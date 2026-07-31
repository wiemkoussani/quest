import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import * as Highcharts from 'highcharts';
import {Chart} from 'highcharts';
import {noop} from 'rxjs';
import {isNil} from 'lodash';
import {ChartOptions} from '../../../models/chart-utils';

@Component({
    selector: 'grouped-bar-chart-drilldown',
    templateUrl: './grouped-bar-chart-drilldown.component.html',
    styleUrls: ['./grouped-bar-chart-drilldown.component.css']
})
export class GroupedBarChartDrilldownComponent implements OnInit, OnChanges {
    updateFromInput: boolean = false;
    @Input() dataSource: any[];
    @Input() isLoading: any;
    @Input() set chartConfig(chartConfig){
        this._chartConfig = chartConfig;
        this.chartOptions = ChartOptions.GROUPED_BAR_CHART_OPTIONS(chartConfig);
    };
    @Input() fieldNames: string[];
    emptyDataSet: boolean = false;
    Highcharts: typeof Highcharts = Highcharts;
    chartOptions = ChartOptions.GROUPED_BAR_CHART_OPTIONS(null);
    chartInstance: Chart;
    _chartConfig:any;
  drillDownLevels = 1;

    constructor() {
    }

    ngOnInit() {
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (!isNil(changes.dataSource.currentValue) && !isNil(changes.fieldNames.currentValue)) {
            this.emptyDataSet = changes.dataSource.currentValue.length == 0;
            this.drillUp();
            this.drawChart(changes.dataSource.currentValue);
        }
    }

    drawChart(source) {
        let seriesNumber: number = this._chartConfig.seriesNames.length;
        let seriesData: any[][] = [];
        for (let i = 0; i < seriesNumber; i++) {
            seriesData.push([]);
        }
        let drillDownSeries: any[] = [];
        let level: number = 1;
        for (let n of source) {
            for (let i = 0; i < seriesNumber; i++) {
                seriesData[i].push(
                    {
                        name: n.name,
                        y: n[this.fieldNames[i]],
                        drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + level + ' ' + this._chartConfig.seriesNames[i]
                    }
                );
                this.addDrillDown(drillDownSeries, n, level, this._chartConfig.seriesNames[i], this.fieldNames[i]);
            }
        }
        this.updateChart(seriesData, drillDownSeries);
    }

    addDrillDown(drilldownSeries: any[], node: any, level: number, seriesName: string, fieldName: string) {
      this.drillDownLevels ++
        let drillDownData: any[] = [];
        let nextLevel: number = level + 1;
        if (!isNil(node.nodes) && node.nodes.length != 0) {
            for (let n of node.nodes) {
                drillDownData.push(
                    {
                        name: n.name,
                        y: n[fieldName],
                        drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + nextLevel + ' ' + seriesName
                    }
                );
                this.addDrillDown(drilldownSeries, n, level + 1, seriesName, fieldName);
            }
            drilldownSeries.push(
                {
                    name: seriesName,
                    type: 'bar',
                    id: 'Drilldown ' + ' Of ' + node.name + ' Level ' + level + ' ' + seriesName,
                    data: drillDownData,
                });
        }
    }

    updateChart (seriesData: any[], drillDownSeries: any[]){
        for (let i = 0; i < seriesData.length; i++) {
            this.chartOptions.series[i].data = seriesData[i];
        }
        this.chartOptions.drilldown.series = drillDownSeries;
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

    drillUp() {
        let i: number = 0;
        while (i <= this.drillDownLevels) {
            i++;
            this.chartInstance ? this.chartInstance.drillUp() : noop();
        }
    }
}
