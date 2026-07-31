import { Component, Input, OnInit } from '@angular/core';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { TimeSheetService } from '../../../services/time-sheet.service';
import { MONTHS } from '../../../models/time-sheet.config';
import { isNil } from 'lodash';

@Component({
  selector: 'charts',
  templateUrl: './charts.component.html',
  styleUrls: ['./charts.component.css'],
})
export class ChartsComponent implements OnInit {
  @Input() reportingCategory: number;
  @Input() category: any;
  @Input() title: string;
  @Input() workCategories: any[];
  months = MONTHS;
  position = PositionsEnum;
  stackedBarChartData = [];
  dealChartData = [];
  associatesChartData = [];
  allChartData = [];
  stackedChartConfig;
  dealChartConfig;
  associateChartConfig;
  allChartConfig;
  parameters: any;

  constructor(public timeSheetService: TimeSheetService) {}

  ngOnInit() {
    let stackedBarFilter = { months: [], collaboratorList: [], positions: [], year: new Date().getFullYear() };
    let dealManagersFilter = { months: [], collaboratorList: [], positions: [] };
    let associatesFilter = { months: [], collaboratorList: [], positions: [] };
    this.timeSheetService.getParameters().subscribe((res: any) => {
      this.parameters = res;
      dealManagersFilter.positions.push(res.positions.filter((pos) => pos.value == 'Deal Managers')[0].id);
      associatesFilter.positions.push(res.positions.filter((pos) => pos.value == 'Associates')[0].id);
      associatesFilter.positions.push(res.positions.filter((pos) => pos.value == 'Analysts')[0].id);
      this.getStackedBarChartData(stackedBarFilter);
      this.getDealManagersData(dealManagersFilter);
      this.getAssociatesData(associatesFilter);
      this.getAllData(stackedBarFilter);
    });

    this.stackedChartConfig = ChartConfiguration.getNoDrilldownConfiguration(this.title, 'other');
    this.dealChartConfig = ChartConfiguration.getNoDrilldownConfiguration(
      `Deal Managers Cumulative ${this.title}`,
      'other',
    );
    this.associateChartConfig = ChartConfiguration.getNoDrilldownConfiguration(
      `Associates/Analysts Cumulative ${this.title}`,
      'other',
    );
    this.allChartConfig = ChartConfiguration.getNoDrilldownConfiguration(
      `Investment department Cumulative ${this.title}`,
      'other',
    );
  }

  getStackedBarChartData(filter?) {
    (isNil(this.category)
      ? this.timeSheetService.getTotalActivityMonthlyBreakDown(filter)
      : this.timeSheetService.getStackedColumnChartDataByCategory(this.category.id, filter)
    ).subscribe((res) => {
      this.stackedBarChartData = res;
      if (isNil(this.category)) {
        this.stackedBarChartData = [];
        this.workCategories.map((category) => {
          let data = res.find((item) => item.activity == category['label']);
          if (data != null) this.stackedBarChartData.push(data);
        });
      }
      this.stackedBarChartData.map((category) => {
        let monthlyDistribution = category.monthlyWorkLoadBreakDown;
        let newMonthlyDistribution = [];
        this.months.map((month) => {
          let item = monthlyDistribution.find((elt) => elt.month == month);
          newMonthlyDistribution.push(isNil(item) ? { month, volume: 0 } : item);
        });
        category.monthlyWorkLoadBreakDown = newMonthlyDistribution;
      });
    });
  }

  getDealManagersData(filter) {
    filter.positions = [];
    filter.positions.push(this.parameters.positions.filter((pos) => pos.value == 'Deal Managers')[0].id);
    (isNil(this.category)
      ? this.timeSheetService.getDealManagersDataTotalActivity(filter)
      : this.timeSheetService.getDealManagersDataByCategory(this.category.id, filter)
    ).subscribe((res: any) => (this.dealChartData = res));
  }

  getAssociatesData(filter) {
    filter.positions = [];
    filter.positions.push(this.parameters.positions.filter((pos) => pos.value == 'Associates')[0].id);
    filter.positions.push(this.parameters.positions.filter((pos) => pos.value == 'Analysts')[0].id);

    (isNil(this.category)
      ? this.timeSheetService.getAssociatesDataTotalActivity(filter)
      : this.timeSheetService.getAssociatesDataByCategory(this.category.id, filter)
    ).subscribe((res: any) => (this.associatesChartData = res));
  }

  getAllData(filter) {
    (isNil(this.category)
      ? this.timeSheetService.getAllDataTotalActivity(filter)
      : this.timeSheetService.getAllDataByCategory(this.category.id, filter)
    ).subscribe((res: any) => (this.allChartData = res));
  }
}

export enum PositionsEnum {
  DEAL_MANAGERS,
  ASSOCIATES,
}
