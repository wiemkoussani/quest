import { Component, OnInit } from '@angular/core';
import { SearchService } from '../../../../utils/services/search.service';
import { DeliverableTaskService } from '../../../../deliverables/services/deliverable-task.service';
import { TemplateService } from '../../../../deliverables/services/template.service';
import { TreeNode } from 'primeng/api';
import { MetricInstanceService } from '../../../../deliverables/services/metric-instance.service';
import { CdkDragDrop } from '@angular/cdk/drag-drop';
import { Window } from 'window-lib';
import { CustomWidgetFilter } from '../../../models/custom-widget-filter';
import { CustomWidgetConfiguration } from '../../../models/custom-widget-configuration';
import { CustomWidgetFilterParameters } from '../../../models/custom-widget-filter-parameters';
import { ChartDefinition } from '../../../models/chart-definition';
import { ChartDefinitionMetric } from '../../../models/chart-definition-metric';
import { CustomWidgetFilterDto } from '../../../models/custom-widget-filter-dto';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';

@Component({
  selector: 'app-widget-builder',
  templateUrl: './widget-builder.component.html',
  styleUrls: ['./widget-builder.component.css'],
})
export class WidgetBuilderComponent extends Window implements OnInit {
  filter: CustomWidgetFilter = new CustomWidgetFilter();
  params: CustomWidgetFilterParameters = new CustomWidgetFilterParameters();
  foundMetrics: ChartDefinitionMetric[] = [];
  chartsDefinition: ChartDefinition[] = [];
  private draggedMetric: ChartDefinitionMetric;
  constructor(
    public searchService: SearchService,
    private deliverableTaskService: DeliverableTaskService,
    private templateService: TemplateService,
    private metricInstanceService: MetricInstanceService,
    private parameterStorageService: ParameterStorageService,
  ) {
    super();
  }
  ngOnInit() {
    let res = this.parameterStorageService.periodsParameters;
    this.params.scenarios = res.scenarios;
    this.filter.datePeriodFilter.selectedScenarios = [...res.scenarios];
    this.templateService.getAllTemplateMetrics().subscribe((metricsByTemplateName: Map<string, any[]>) => {
      Object.keys(metricsByTemplateName).map((templateName) => {
        const childMetrics: TreeNode[] = __convertChild(metricsByTemplateName[templateName]);
        const parent: TreeNode = { label: templateName, data: templateName, children: childMetrics };
        this.params.metricsByTemplateTree.push(parent);
      });
      if (this.data != null) {
        const loadedExtraConfig: CustomWidgetConfiguration = this.data;
        loadedExtraConfig.filter.metricFilter.selectedMetrics = this.extractSelectedReferenceFromParams(
          loadedExtraConfig.filter.metricFilter.selectedMetrics,
        );
        this.filter = loadedExtraConfig.filter;
        this.chartsDefinition = loadedExtraConfig.chartsDefinition;
      }
      if (this.chartsDefinition.length) {
        this.fetchMetrics();
      }
    });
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
  }
  cancel() {}
  fetchMetrics() {
    const filterDto = this.toDto(this.filter);
    this.metricInstanceService.fetchFinancialsMetrics(filterDto).subscribe((res) => {
      this.foundMetrics = res;
    });
  }
  pushNewChart($event: CdkDragDrop<any>) {
    this.chartsDefinition.push(new ChartDefinition(this.draggedMetric));
    this.draggedMetric = null;
  }
  pushNewMetric(chart: ChartDefinition) {
    chart.metrics.push(new ChartDefinitionMetric(this.draggedMetric));
    this.draggedMetric = null;
  }
  markDraggedMetric(metric: any) {
    this.draggedMetric = metric;
  }
  save() {
    const extraConfig = new CustomWidgetConfiguration();
    extraConfig.chartsDefinition = this.chartsDefinition;
    extraConfig.filter = this.filter;
    extraConfig.filter.metricFilter.selectedMetrics = extraConfig.filter.metricFilter.selectedMetrics
      .filter((metric) => metric.children == undefined)
      .map((metric) => metric.data);
    this.dataChangeEvent.emit(extraConfig);
    this.closeEvent.emit();
  }
  removeMetric(metric: ChartDefinitionMetric, metrics: ChartDefinitionMetric[], chart: ChartDefinition) {
    metrics.splice(metrics.indexOf(metric), 1);
    if (metrics.length == 0) {
      this.chartsDefinition.splice(this.chartsDefinition.indexOf(chart), 1);
    }
  }
  private toDto(filter: CustomWidgetFilter): CustomWidgetFilterDto {
    const filterDto: CustomWidgetFilterDto = new CustomWidgetFilterDto();
    filterDto.selectedCompanies = filter.companyFilter.selectedCompanies.map((company) => company.id);
    filterDto.selectedMetrics = filter.metricFilter.selectedMetrics
      .filter((metric) => metric.children == undefined)
      .map((metric) => {
        return {
          key: metric.data.key,
          label: metric.data.label,
          templateInstanceId: metric.data.templateInstanceId,
        };
      });
    filterDto.datePeriodFilter = {
      interval: filter.datePeriodFilter.interval,
      selectedPeriodType: filter.datePeriodFilter.selectedPeriodType,
      selectedScenarios: filter.datePeriodFilter.selectedScenarios,
    };
    return filterDto;
  }

  private extractSelectedReferenceFromParams(selectedMetrics) {
    const selectedMetricsRefFromSuggestion = [];
    this.params.metricsByTemplateTree.map((template) => {
      template.children.map((aSuggestedMetric) => {
        if (selectedMetrics.some((aSelectedMetric) => aSelectedMetric.key == aSuggestedMetric.data.key)) {
          selectedMetricsRefFromSuggestion.push(aSuggestedMetric);
          selectedMetricsRefFromSuggestion.push(template);
        }
      });
    });
    return selectedMetricsRefFromSuggestion;
  }
}
