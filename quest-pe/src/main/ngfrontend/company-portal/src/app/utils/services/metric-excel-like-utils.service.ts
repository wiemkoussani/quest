import { Injectable } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { MetricInstanceService } from '../modules/metric-excel-like/services/metric-instance.service';

@Injectable({
  providedIn: 'root',
})
export class MetricExcelLikeUtilsService {
  constructor(private metricInstanceService: MetricInstanceService) {}

  public static hasCrossFormula(metric) {
    return metric.formulaMembersKeys.some((key) => key.indexOf('$CrossFormula(') !== -1);
  }
}
