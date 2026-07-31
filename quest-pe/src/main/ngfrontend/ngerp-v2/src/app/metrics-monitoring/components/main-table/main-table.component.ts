import { Component, OnInit } from '@angular/core';
import {
  WindowService,
  WindowConfigService,
  Window,
  ConfirmationDialogService,
  INTRO_CONFIG_DELIVERABLE,
} from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CompaniesSelectionComponent } from '../companies-selection/companies-selection.component';
import { LARGE } from 'utils-lib';

import { MetricSelectionComponent } from '../metric-period-selection/metric-selection.component';
import { Aggregation } from '../../model/aggregation';
import { MetricMonitoringService } from '../../services/metric-monitoring.service';
import { AggregationFlatted } from '../../model/aggregation-flatted';
import { PeriodSelectionComponent } from '../period-selection/period-selection.component';

@Component({
  selector: 'app-main-table',
  templateUrl: './main-table.component.html',
  styleUrls: ['./main-table.component.css'],
})
export class MainTableComponent extends Window implements OnInit {
  selectedCompanies: { selected: any[]; unselected: any[] } = { selected: [], unselected: [] };
  selectedMetrics: any[] = [];
  selectedPeriods: any[] = [];
  aggregationResult: Aggregation[] = [];
  flatted: any[] = [];
  operation: 'MAX' | 'MIN' | 'SUM' | 'AVG' = 'MAX';
  criteria: 'FUND' | 'SECTOR' | 'REGION' | 'OFFICE_IN_CHARGE' | 'INTERNAL_SECTOR' = 'OFFICE_IN_CHARGE';
  cols: any[] = [];
  exportParamRequest: any;
  vue: 'PARAMS' | 'RESULT' = 'PARAMS';
  isParametersVisible: boolean = false;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private metricMonitoringService: MetricMonitoringService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
  }

  ngOnInit() {}
  openAddCompaniesWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.manageCompanySelection;
    this.windowService
      .openWindowDeprecated(
        CompaniesSelectionComponent,
        { selectedCompanies: this.selectedCompanies },
        this.windowConfigService.createConfig(windowConf, 'Companies Selection'),
      )
      .then((window) => {
        window.onDataChange.subscribe((selectedCompanies) => {
          this.selectedCompanies = selectedCompanies;
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Companies had been added successfully',
            'Success',
          );
        });
      });
  }

  openAddMetricsWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.manageMetricSelection;
    this.windowService
      .openWindowDeprecated(
        MetricSelectionComponent,
        { selectedMetrics: this.selectedMetrics },
        this.windowConfigService.createConfig(windowConf, 'Metrics'),
      )
      .then((window) => {
        window.onDataChange.subscribe((selectedMetrics) => {
          this.selectedMetrics = selectedMetrics;
          this.selectedMetrics.map((metric) => {
            return { label: metric.label, key: metric.key };
          });
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Metrics had been added successfully',
            'Success',
          );
        });
      });
  }

  openAddPeriodWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.manageAssociatedPeriod;
    this.windowService
      .openWindowDeprecated(
        PeriodSelectionComponent,
        { selectedPeriods: this.selectedPeriods },
        this.windowConfigService.createConfig(windowConf, 'Periods'),
      )
      .then((window) => {
        window.onDataChange.subscribe((selectedPeriods) => {
          this.selectedPeriods = selectedPeriods;
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Periods had been added successfully',
            'Success',
          );
        });
      });
  }

  apply() {
    let message = '';
    if (this.selectedPeriods.length == 0 || this.selectedMetrics.length == 0) {
      if (this.selectedPeriods.length == 0) {
        message += `No periods has been selected. <br>`;
      }
      if (this.selectedMetrics.length == 0) {
        message += `No metrics has been selected. <br>`;
      }
      this.confirmationDialogService.displayAlertModal(message);
      return;
    }
    const params = {
      selectedCompany: {
        selected: this.selectedCompanies.selected.map((company) => company.id),
        unselected: this.selectedCompanies.unselected.map((company) => company.id),
      },
      selectedPeriodMetric: { selectedMetrics: this.selectedMetrics, selectedPeriods: this.selectedPeriods },
      operator: this.operation,
      groupBy: this.criteria,
    };
    this.initCols();
    this.exportParamRequest = params;
    this.metricMonitoringService.applyAggregation(params).subscribe((res: Aggregation[]) => {
      this.aggregationResult = res;
      this.flatted = this.flat(this.aggregationResult);
      this.vue = 'RESULT';
    });
  }

  private initCols() {
    this.cols = [];
    this.cols.push({ field: 'Criteria', header: 'Criteria' });
    this.cols.push({ field: 'Company', header: 'Company' });
    this.selectedPeriods.map((period) => {
      this.selectedMetrics.map((metric) => {
        this.cols.push({ field: `${period} ${metric.label}`, header: `${period} ${metric.label}` });
      });
    });
    this.cols.push({ field: '', header: '' });
  }

  flat(aggregationList: Aggregation[]): AggregationFlatted[] {
    const result: any[] = [];
    aggregationList.forEach((group) => {
      group.companies.forEach((company) => {
        const row: any = {};
        row.group = group.groupName;
        row.groupSize = 1 + group.companies.length;
        row.company = company.label;
        company.periods.forEach((period) => {
          period.metrics.forEach((metric) => {
            row[`${period.label}_${metric.key}`] = metric.value;
          });
        });
        row.hAggregation = company.hAggregation.value;
        result.push(row);
      });
      const row: any = {};
      row.group = group.groupName;
      row.groupSize = 1;
      row.company = group.vAggregation.label;
      group.vAggregation.periods.forEach((period) => {
        period.metrics.forEach((metric) => {
          row[`${period.label}_${metric.key}`] = metric.value;
        });
      });
      row.hAggregation = group.vAggregation.hAggregation.value;
      result.push(row);
    });
    return result;
  }

  exportTable() {
    this.metricMonitoringService.exportTable(this.exportParamRequest);
  }

  backToQueryParameters() {
    // this.isParametersVisible = !this.isParametersVisible;
    this.vue = 'PARAMS';
  }
}
