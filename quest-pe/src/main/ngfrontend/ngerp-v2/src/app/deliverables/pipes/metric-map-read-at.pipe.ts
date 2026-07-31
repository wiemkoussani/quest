import { Pipe, PipeTransform } from '@angular/core';
import { MetricValue } from '../models/metric-value';
import { MetricsTypeEnum } from '../models/Enumerations/metric.type.enum';

@Pipe({
  name: 'metricMapReadAt',
})
export class MetricMapReadAtPipe implements PipeTransform {
  transform(metricsMap: any, rowData: any, header: any): MetricValue {
    let result: MetricValue = metricsMap
      .get(header)
      .find(
        (metric) =>
          metric.label == rowData.metric && metric.template == rowData.template && metric.group == rowData.group,
      );
    if (result == undefined) {
      console.warn(`${rowData.metric} - ${header} metric doesn't exist in metricMap`);
      result = new MetricValue();
      result.templateDataId = null;
      result.key = rowData.key;
      result.value = null; //rowData.value;
      result.format = rowData.format;
      result.hasFormula = rowData.hasFormula;
      result.mutable = rowData.mutable;
      result.label = rowData.metric;
      result.group = rowData.group;
      result.template = rowData.template;
      result.withUnit = rowData.withUnit;
      metricsMap.get(header).push(result);
    }
    return result;
  }
}
