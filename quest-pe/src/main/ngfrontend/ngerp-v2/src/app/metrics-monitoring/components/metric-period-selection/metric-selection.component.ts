import { Component, OnInit, Output } from '@angular/core';
import { TreeNode } from 'primeng/api';
import { TemplateService } from '../../../deliverables/services/template.service';
import { Window } from 'window-lib';
import { isUndefined } from 'lodash';
import { MetricMonitoringService } from '../../services/metric-monitoring.service';

@Component({
  selector: 'app-metric-period-selection',
  templateUrl: './metric-selection.component.html',
  styleUrls: ['./metric-selection.component.css'],
})
export class MetricSelectionComponent extends Window implements OnInit {
  params: { metricsByTemplateTree: TreeNode[] } = { metricsByTemplateTree: [] };
  @Output() selectedMetrics: any[] = [];
  constructor(private templateService: TemplateService) {
    super();
  }

  ngOnInit() {
    this.templateService.getAllTemplateMetrics().subscribe((metricsByTemplateName: Map<string, any[]>) => {
      Object.keys(metricsByTemplateName).map((templateName) => {
        const childMetrics: TreeNode[] = __convertChild(metricsByTemplateName[templateName]);
        const parent: TreeNode = { label: templateName, data: templateName, children: childMetrics };
        this.params.metricsByTemplateTree.push(parent);
      });
      this.params.metricsByTemplateTree.forEach((template) =>
        template.children.forEach((metric) => {
          if (MetricMonitoringService.isIn(metric, this.data.selectedMetrics)) {
            this.selectedMetrics.push(metric);
            const isAlreadyPushed = isUndefined(this.selectedMetrics.find((t) => template.label == t.label));
            if (isAlreadyPushed) {
              this.selectedMetrics.push(template);
            }
          }
        }),
      );
    });
  }

  cancel() {
    console.log(this.params.metricsByTemplateTree);
    console.log(this.selectedMetrics);
    this.closeEvent.emit();
  }

  save() {
    this.dataChangeEvent.emit(this.getSimplifiedSelectedMetrics());
    this.closeEvent.emit();
  }

  private getSimplifiedSelectedMetrics() {
    console.log(this.selectedMetrics);
    return this.selectedMetrics
      .filter((metric) => isUndefined(metric.children))
      .map((metric) => {
        return {
          template: metric.data.template,
          templateInstanceId: metric.data.templateInstanceId,
          key: metric.data.key,
          label: metric.data.label,
        };
      });
  }
}
function __convertChild(metrics: any[]): TreeNode[] {
  const result: TreeNode[] = [];
  metrics
    .filter((metric) => metric.format == 'DECIMAL')
    .map((metric) => {
      const childTreeNode: TreeNode = { label: metric.label, data: metric };
      result.push(childTreeNode);
    });
  return result;
}
