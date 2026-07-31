import { Injectable } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { MetricFilter } from '../models/metric-filter';
import { MetricInstanceService } from './metric-instance.service';
import { saveAs } from 'file-saver';
import { Review } from '../models/review';

@Injectable({
  providedIn: 'root',
})
export class MetricExcelLikeUtilsService {
  constructor(private metricInstanceService: MetricInstanceService) {}

  public static hasCrossFormula(metric) {
    return metric.formulaMembersKeys.some((key) => key.indexOf('$CrossFormula(') !== -1);
  }

  public static generateID() {
    return Math.random().toString(36).substr(2, 9);
  }

  static generateYearsFilter(startYear: number): SelectItem[] {
    let res: SelectItem[] = [];
    let y = startYear;
    for (let i = 0; i < 5; i++) {
      res.push({ label: (y - i).toString(), value: y - i });
    }
    return res;
  }

  exportMetrics(companyId: number, selectedCategory: string, filter: MetricFilter) {
    this.metricInstanceService.exportMetrics(companyId, selectedCategory, filter).subscribe((res) =>
      this.metricInstanceService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'Metrics.xlsx');
      }),
    );
  }

  exportTemplateExcel(companyId: number, categoryLabel: string, filter: MetricFilter): void {
    this.metricInstanceService.exportTemplateExcel(companyId, categoryLabel, filter).subscribe((res) => {
      this.metricInstanceService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'metricsTemplates.xlsx');
      });
    },
    (error) => { console.log(error);
    });
  }

  exportTemplateReview(companyId: number, categoryLabel: string, filter: MetricFilter): void {
    this.metricInstanceService.exportTemplateReview(companyId, categoryLabel, filter).subscribe((res) => {
      this.metricInstanceService.downloadFile(res['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, 'metricsTemplatesReview.xlsx');
      });
    });
  }

  onFileChange($event: Event) {}
}
