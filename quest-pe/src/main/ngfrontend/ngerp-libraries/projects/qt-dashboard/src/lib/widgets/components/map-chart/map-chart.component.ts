import {Component, Input, OnInit} from '@angular/core';
import {ChartOptions} from '../../../models/chart-utils';
import * as Highcharts from 'highcharts';
import MapModule from 'highcharts/modules/map';
import {isNil} from 'lodash';
import worldMap from '@highcharts/map-collection/custom/world.geo.json';


MapModule(Highcharts);

@Component({
    selector: 'map-chart',
    templateUrl: './map-chart.component.html',
    styleUrls: ['./map-chart.component.css']
})
export class MapChartComponent implements OnInit {

    @Input() set dataSource(data: any[]) {
        if (!isNil(data)) {
            this.emptyDataSet = data.length == 0;
            this.updateMapChart(data);
        }
    }
    @Input() isLoading: boolean;

    Highcharts = Highcharts;
    mapChart = ChartOptions.MAP_CHART_OPTIONS(worldMap);
    mapChartInstance: Highcharts.Chart;
    emptyDataSet: boolean = false;
    updateFromInput: boolean = false;

    constructor() {
    }

    ngOnInit() {
    }

    updateMapChart(data: any[]) {
        this.mapChart.series[1].data = data;
        this.updateFromInput = true;
    }

    setMapChartInstance(chart: Highcharts.Chart) {
        this.mapChartInstance = chart;
        this.reflow();
    }

    reflow() {
        setTimeout(() => {this.mapChartInstance.reflow()}, 100);
    }
}
