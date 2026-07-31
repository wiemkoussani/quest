import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { MetricRule } from '../../models/metric-rule';
import { ProfilesService } from 'src/app/profile/services/profiles.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { Template } from '../../models/template';
import { isNil } from 'lodash';
import { TemplatePeriod } from '../../models/template-period';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { NotificationStatusEnum, Parameter } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { RuleParameters } from '../../models/rule-parameter';
import { Carousel } from 'primeng/carousel';

@Component({
  selector: 'app-metric-rules',
  templateUrl: './metric-rules.component.html',
  styleUrls: ['./metric-rules.component.css'],
})
export class MetricRulesComponent extends Window implements OnInit {
  rule: MetricRule;
  numberOfAssociatedTemp: number = 1;
  parameters: RuleParameters;
  periodTypes = ['Month', 'Quarter', 'Half year', 'Annual'];
  submitted: boolean = false;
  associatedTemplateByCategory: Map<Parameter, TemplatePeriod[]> = new Map<Parameter, TemplatePeriod[]>();
  templateByCategory: Map<Parameter, Template[]> = new Map<Parameter, Template[]>();
  overwriteStrategies: any = [
    { label: 'None', value: 'None' },
    { label: 'By Adding', value: 'By Adding' },
    { label: 'By Replacing', value: 'By Replacing' },
  ];
  overwriteStrategy: any = 'None';
  visibilityStrategies: any = [
    { label: 'Hidden', value: 'Hidden' },
    { label: 'Shown', value: 'Shown' },
  ];
  visibilityStrategy: any = 'Hidden';

  constructor(
    private profileService: ProfilesService,
    public searchService: SearchService,
    private metricInstanceService: MetricInstanceService,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
  ) {
    super();
    this.rule = new MetricRule();
    this.parameters = new RuleParameters();
  }

  ngOnInit() {
    if (!isNil(this.data) && !isNil(this.data.rule)) {
      this.rule = { ...this.data.rule };
      this.rule.overrideable = this.rule.overrideable == true ? 'true' : 'false';
      this.rule.replaceable = this.rule.replaceable == true ? 'true' : 'false';
      this.rule.forcedVisibility = this.rule.forcedVisibility == true ? 'true' : 'false';
      if (this.rule.overrideable == 'true') this.overwriteStrategy = 'By Adding';
      else if (this.rule.replaceable == 'true') this.overwriteStrategy = 'By Replacing';
      else if (this.rule.overrideable == 'false' && this.rule.replaceable == 'false') this.overwriteStrategy = 'None';
      if (this.rule.forcedVisibility == 'true') this.visibilityStrategy = 'Shown';
      else if (this.rule.forcedVisibility == 'false') this.visibilityStrategy = 'Hidden';
    }
    this.getConfigurationsParameter();
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  getConfigurationsParameter() {
    this.metricInstanceService.getRuleParameters().subscribe((res) => {
      this.parameters = res;
      this.parameters.categories.map((category) => {
        this.associatedTemplateByCategory.set(category, [...this.extractAssociatedtemplatesByCategory(category)]);
        this.templateByCategory.set(category, []);
      });
      this.parameters.templates.map((template) => {
        Array.from(this.templateByCategory.keys())
          .filter((category) => category.id == template.categoryParam.id)
          .map((targetCategory) => {
            this.templateByCategory.get(targetCategory).push(template);
          });
      });
      this.parameters.categories = [...res.categories];
    });
  }

  getElements(category) {
    return this.associatedTemplateByCategory.get(category);
  }

  extractAssociatedtemplatesByCategory(category: Parameter) {
    let result: TemplatePeriod[] = [];
    result = this.rule.associatedTemplates.filter((rule) => rule.category.id == category.id);
    return result.length == 0 ? [new TemplatePeriod()] : [...result];
  }

  addSection(category: Parameter) {
    this.associatedTemplateByCategory.get(category).push(new TemplatePeriod());
  }

  deleteSection(category: Parameter, index: number) {
    if (this.associatedTemplateByCategory.get(category).length > 1) {
      this.associatedTemplateByCategory.get(category).splice(index, 1);
    } else if (this.associatedTemplateByCategory.get(category).length == 1)
      this.associatedTemplateByCategory.set(category, [new TemplatePeriod()]);
  }

  save(invalid: any) {
    this.submitted = true;
    if (isNil(this.rule.name) || invalid) return;
    this.rule.overrideable = this.rule.overrideable == 'true';
    this.rule.replaceable = this.rule.replaceable == 'true';
    this.rule.forcedVisibility = this.rule.forcedVisibility == 'true';
    this.rule.associatedTemplates = [];
    this.associatedTemplateByCategory.forEach((templatePeriod, category) => {
      templatePeriod
        .filter(
          (rule) =>
            !(isNil(rule.template) && isNil(rule.scenario) && isNil(rule.period)),
        )
        .forEach((rule) => {
          rule.category = category;
          this.rule.associatedTemplates.push(rule);
        });
    });
    console.log(this.rule);
    this.metricInstanceService.saveMetricRule(this.rule).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  reset() {
    this.submitted = false;
    this.rule = new MetricRule();
    this.parameters.categories.map((category) => {
      this.associatedTemplateByCategory.set(category, [new TemplatePeriod()]);
    });
  }

  getHeader(carousel: Carousel) {
    return !isNil(carousel.value) ? carousel.value[carousel.page].value : '';
  }

  updateRule() {
    if (this.overwriteStrategy == 'None') {
      this.rule.overrideable = 'false';
      this.rule.replaceable = 'false';
    } else if (this.overwriteStrategy == 'By Adding') {
      this.rule.overrideable = 'true';
      this.rule.replaceable = 'false';
    } else if (this.overwriteStrategy == 'By Replacing') {
      this.rule.overrideable = 'false';
      this.rule.replaceable = 'true';
    }
    if (this.visibilityStrategy == 'Hidden') {
      this.rule.forcedVisibility = 'false';
    } else if (this.visibilityStrategy == 'Shown') {
      this.rule.forcedVisibility = 'true';
    }
  }
}
