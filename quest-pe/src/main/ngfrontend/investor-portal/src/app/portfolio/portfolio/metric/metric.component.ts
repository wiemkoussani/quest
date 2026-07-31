import { Component, ComponentFactoryResolver, Input, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { CompanyService } from '../../services/company.service';
import * as Highcharts from 'highcharts';
import { SelectItem } from 'primeng/api';
import { isNil } from 'lodash';
import { WindowService } from '../../../shared/components/window/service/window.service';
import { ExcelLikeMetricsEditOnlyComponent } from './excel-like-metrics-edit-only/excel-like-metrics-edit-only.component';

@Component({
  selector: 'app-metric',
  templateUrl: './metric.component.html',
  styleUrls: ['./metric.component.css'],
})
export class MetricComponent implements OnInit {
  @Input() company: any; //need Id only
  @Input() showMoreDetails: boolean = true;
  @Input() showCategories: boolean = true;
  @Input() withinFieldset: boolean = true;
  @Input() layout: '6' | '12' = '6';

  metricsSummary: MetricsSummary[] = [];
  metricSummaryTable: MetricRow[] = [];
  @ViewChild('metricComponent', { read: ViewContainerRef, static: true })
  metricComponentRef: ViewContainerRef;
  Highcharts = Highcharts;
  categories: any[] = [];
  series: { name: string; data: number[] }[] = [
    { name: 'At Entry', data: [] },
    { name: 'As Of Date/Exit', data: [] },
  ];
  display: boolean;
  categoriesList: SelectItem[] = [];
  selectedCategory: any = null;
  hideSummary: boolean = false;
  @ViewChild('containerRef', { read: ViewContainerRef, static: true })
  containerRef: ViewContainerRef;
  constructor(
    private cfr: ComponentFactoryResolver,
    private companyService: CompanyService,
    private windowService: WindowService,
  ) {}

  ngOnInit() {
    this.companyService.getMetricsCategories().subscribe((res) => {
      this.categoriesList = [{ label: 'All', value: null }];
      res.map((category) => this.categoriesList.push({ label: category.value, value: category }));
    });
    this.loadMetricSummaryData();
  }

  getAtEntryValue = (value: MetricRowData) => {
    return value.isAtEntry;
  };
  getAtAsOfDateValue = (value: MetricRowData) => {
    return !value.isAtEntry;
  };
  options: any = {
    chart: {
      type: 'column',
    },
    title: {
      text: 'Summary',
    },
    subtitle: {
      text: 'Key Metrics',
    },
    xAxis: {
      categories: [],
      crosshair: true,
    },
    yAxis: {
      min: 0,
      title: {
        text: 'Value',
      },
    },
    tooltip: {
      headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
      pointFormat:
        '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
        '<td style="padding:0"><b>{point.y:.1f} mm</b></td></tr>',
      footerFormat: '</table>',
      shared: true,
      useHTML: true,
    },
    plotOptions: {
      column: {
        pointPadding: 0.2,
        borderWidth: 0,
      },
    },
    series: [],
  };

  changeMetricCategory() {
    if (!isNil(this.selectedCategory)) this.selectedCategory = this.selectedCategory.value;
    this.loadMetricSummaryData(this.selectedCategory);
  }

  private loadMetricSummaryData(category: string = 'null') {
    this.display = false;
    this.metricsSummary = [];
    this.metricSummaryTable = [];
    this.companyService.getSummaryMetricsByCompanyId(this.company.id, category).subscribe((res) => {
      this.metricsSummary = res;
      console.log(this.metricsSummary);
      this.metricsSummary
        .find((periodSummary) => periodSummary.identifier == 'At Entry')
        .metrics.map((metric) => {
          const metricRow: MetricRow = {
            key: metric.key,
            format: metric.format,
            group: metric.group,
            label: metric.label,
            template: metric.template,
            values: [],
          };
          this.metricSummaryTable.push(metricRow);
        });
      this.metricSummaryTable.map((metricRow) => {
        const metric = this.metricsSummary
          .find((periodSummary) => periodSummary.identifier == 'At Entry')
          .metrics.find((metric) => metric.key == metricRow.key);
        if (metric != undefined) {
          metricRow.values.push({
            periodIdentifier: metric.periodIdentifier,
            value: metric.value,
            isAtEntry: true,
          });
        }
      });
      this.metricSummaryTable.map((metricRow) => {
        const metric = this.metricsSummary
          .find((periodSummary) => periodSummary.identifier != 'At Entry')
          .metrics.find((metric) => metric.key == metricRow.key);
        if (metric != undefined) {
          metricRow.values.push({
            periodIdentifier: metric.periodIdentifier,
            value: metric.value,
            isAtEntry: false,
          });
        }
      });
      console.log(this.metricSummaryTable);
      this.categories = [];
      this.series = [
        { name: 'At Entry', data: [] },
        { name: 'As Of Date/Exit', data: [] },
      ];
      this.metricSummaryTable
        .filter((metric) => metric.format == 'DECIMAL')
        .map((metric) => {
          this.categories.push(metric.label);
          const atEntryValue = metric.values.find((metric) => metric.periodIdentifier == 'At Entry')
            ? +metric.values.find((metric) => metric.periodIdentifier == 'At Entry').value
            : null;
          this.series.find((serie) => serie.name == 'At Entry').data.push(atEntryValue);
          const atAsOfDateValue = metric.values.find((metric) => metric.periodIdentifier != 'At Entry')
            ? +metric.values.find((metric) => metric.periodIdentifier != 'At Entry').value
            : null;
          this.series.find((serie) => serie.name != 'At Entry').data.push(atAsOfDateValue);
        });
      this.options.xAxis.categories = this.categories;
      this.options.series = this.series;
      console.log(this.options);
      this.display = true;
    });
  }

  openExcelLikeReadOnly() {
    console.log(this.company);
    this.containerRef.clear();
    const factory = this.cfr.resolveComponentFactory(ExcelLikeMetricsEditOnlyComponent);
    const metricComponent = factory.create(this.containerRef.parentInjector);
    metricComponent.instance.data.company = this.company;
    metricComponent.instance.data.isGlobal = true;
    this.hideSummary = true;
    this.containerRef.insert(metricComponent.hostView);
  }

  back() {
    this.containerRef.clear();
    this.hideSummary = false;
  }
}

interface MetricsSummary {
  identifier: any;
  metrics: MetricData[];
}

interface MetricData {
  format: string;
  group: string;
  label: string;
  periodIdentifier: string;
  template: string;
  value: string;
  key: string;
}

interface MetricRow {
  format: string;
  group: string;
  label: string;
  template: string;
  key: string;
  values: MetricRowData[];
}

interface MetricRowData {
  periodIdentifier: string;
  value: string;
  isAtEntry: boolean;
}
