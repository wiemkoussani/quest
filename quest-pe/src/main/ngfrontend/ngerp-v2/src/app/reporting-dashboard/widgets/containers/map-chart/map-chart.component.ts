import { AfterViewInit, Component, Input, OnInit } from '@angular/core';
import { ChartOptions } from '../../../models/chart-utils';
import * as Highcharts from 'highcharts';
import MapModule from 'highcharts/modules/map';
import { isNil } from 'lodash';
import { MapChartServiceService } from 'src/app/reporting-dashboard/services/mapChartService.service';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';

import * as worldMap from '@highcharts/map-collection/custom/world.geo.json';

MapModule(Highcharts);

@Component({
  selector: 'app-map-chart',
  templateUrl: './map-chart.component.html',
  styleUrls: ['./map-chart.component.css'],
})
export class MapChartComponent implements OnInit, AfterViewInit {
  @Input() isLoading: boolean;
  Highcharts = Highcharts;
  mapChart: any;
  mapChartInstance: Highcharts.Chart;
  emptyDataSet: boolean = false;
  updateFromInput: boolean = false;
  chartOption: any;
  showMap = false;
  filter: any;
  inportfolioCompanies = true;
  options = [{ name: 'In portfolio companies' }, { name: 'Exited companies' }];
  selectedOption: any = { name: 'In portfolio companies' };

  constructor(
    private mapChartService: MapChartServiceService,
    private reportingEventsService: ReportingEventsService,
  ) {}

  @Input()
  set dataSource(data: any[]) {
    if (!isNil(data)) {
      this.emptyDataSet = data.length == 0;
      this.updateMapChart(data);
    }
  }

  ngOnInit(): void {}

  ngAfterViewInit(): void {
    this.configMap();
  }
  updateMap() {
    this.configMap();
  }
  configMap() {
    this.mapChartService.getData().subscribe((data) => {
      if (this.selectedOption.name == 'In portfolio companies') {
        var chartOption = new ChartOptions().MAP_CHART_OPTIONS(worldMap, 'In portfolio companies');
        chartOption.series[0].data = [];
        data.get('inPortfolioCompanies').forEach((e) => {
          chartOption.series[0].data.push(e);
        });
      } else {
        var chartOption = new ChartOptions().MAP_CHART_OPTIONS(worldMap, 'Exited companies');
        chartOption.series[0].data = [];
        data.get('exitedCompanies').forEach((e) => {
          chartOption.series[0].data.push(e);
        });
      }

      this.mapChart = chartOption;
    });
  }


  updateMapChart(data: any[]) {
    this.mapChart.series[0].data = data;
    this.updateFromInput = true;
  }

  setMapChartInstance(chart: Highcharts.Chart) {
    this.mapChartInstance = chart;
    this.reflow();
  }

  reflow() {
    setTimeout(() => {
      this.mapChartInstance.reflow();
    }, 100);
  }

  isActive() {
    return true;
  }
}
