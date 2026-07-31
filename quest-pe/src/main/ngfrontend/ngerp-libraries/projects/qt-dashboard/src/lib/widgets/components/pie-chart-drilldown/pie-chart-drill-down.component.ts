import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import * as Highcharts from 'highcharts';
import {noop} from 'rxjs';
import {isNil} from 'lodash';
import {ChartOptions} from '../../../models/chart-utils';
import {ChartConfiguration} from '../../../models/chart-configuration';

@Component({
    selector: 'pie-chart-drilldown',
    templateUrl: './pie-chart-drill-down.component.html',
    styleUrls: ['./pie-chart-drill-down.component.css']
})
export class PieChartDrillDownComponent implements OnInit, OnChanges {

    @Input() dataSource;
    @Input() isLoading: any;
    @Input() chartConfig: any;

    Highcharts: typeof Highcharts = Highcharts;
    chartInstance: Highcharts.Chart;
    updateFromInput: boolean = false;
    pieChart = ChartOptions.PIECHART_OPTIONS(null);
    emptyDataSet: boolean = false;
    drillDownLevels: number = 1;

    constructor() {
    }

    ngOnInit() {
    }

    ngOnChanges(changes: SimpleChanges): void {
        if(!isNil(changes.dataSource.currentValue)){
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
                entry.y = n.percentage;
                entry.amountFormatted = n.amountFormatted;
                this.chartConfig.withDrilldown ?entry.drilldown = 'Drilldown ' + ' Of ' + n.name + ' Level ' + level:noop();
                seriesData.push(entry);
                this.chartConfig.withDrilldown ? this.addDrilldown(drilldownSeriesData, n, level) : noop();
            }
        }
        this.updatePieChart(seriesData, drilldownSeriesData);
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
                        y: n.percentage,
                        drilldown: 'Drilldown ' + ' Of ' + n.name + ' Level ' + nextLevel
                    }
                );
                this.addDrilldown(drilldownSeries, n, level + 1);
            }
            drilldownSeries.push(
                {
                    name: 'participation',
                    id: 'Drilldown ' + ' Of ' + node.name + ' Level ' + level,
                    size: '100%',
                    innerSize: '50%',
                    showInLegend: true,
                    dataLabels: {
                        enabled: false
                    },
                    colorByPoint: true,
                    data: data,
                }
            );
        }
    }

    updatePieChart(data: any[], drilldown: any[]) {
        this.pieChart = ChartOptions.PIECHART_OPTIONS(this.chartConfig);
        this.pieChart.series[0].data = data;
        this.pieChart.drilldown.series = drilldown;
        this.updateFromInput = true;
    }

    reflow() {
        setTimeout(() => this.chartInstance.reflow(), 100);
    }

    drillUp() {
        let i: number = 1;
        while (i < this.drillDownLevels) {
            i++;
            this.chartInstance ? this.chartInstance.drillUp() : noop();
        }
    }
}
