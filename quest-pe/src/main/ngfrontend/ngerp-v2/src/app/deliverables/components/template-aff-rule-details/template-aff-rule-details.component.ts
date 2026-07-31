import { Component, Input, OnInit } from '@angular/core';
import { TemplateAffectationRule } from '../../models/template-affectation-rule';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { Window } from 'window-lib';
import { TemplateService } from '../../services/template.service';

@Component({
  selector: 'app-template-aff-rule-details',
  templateUrl: './template-aff-rule-details.component.html',
  styleUrls: ['./template-aff-rule-details.component.css'],
})
export class TemplateAffRuleDetailsComponent extends Window implements OnInit {
  @Input() lastOrder: number;
  rule: TemplateAffectationRule = {
    id: null,
    templateGroups: [],
    companyProfiles: [],
    templates: [],
    companiesShortName: [],
    order: null,
  };
  parameters: any = { companyProfiles: [], companies: [], templateGroups: [], templates: [] };

  constructor(private metricInstanceService: MetricInstanceService, private templateService: TemplateService) {
    super();
  }

  ngOnInit(): void {
    this.lastOrder = this.data.lastOrder;
    if (this.data.context == 'new') {
      this.rule.order = this.lastOrder + 1;
    } else if (this.data.context == 'edit') {
      this.rule = this.data.rule;
    }
    this.getConfigurationsParameter();
  }

  getConfigurationsParameter() {
    this.templateService.getTemplateAffectationParameters().subscribe((res) => {
      this.parameters.templates = res.templates.filter((t) => t.categoryParam.value == this.data.category);
      this.parameters.templateGroups = res.templateGroups.filter((tg) => tg.category == this.data.category);
      this.parameters.companies = res.companies;
      this.parameters.companyProfiles = res.companyProfiles;
    });
  }

  save() {
    this.dataChangeEvent.emit(this.rule);
    this.closeWindow();
  }
}
