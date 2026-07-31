import { Component, Input, OnInit, Output } from '@angular/core';
import { RULE_DIALOG_WINDOW } from '../../config/rules-config';
import { WindowConfigService, WindowService, ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TemplateAffRuleDetailsComponent } from '../template-aff-rule-details/template-aff-rule-details.component';
import { TemplateAffectationRule } from '../../models/template-affectation-rule';
import { TemplateAffectationService } from '../../services/template-affectation.service';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { TemplateService } from '../../services/template.service';

@Component({
  selector: 'app-template-affectation-rules',
  templateUrl: './template-affectation-rules.component.html',
  styleUrls: ['./template-affectation-rules.component.css'],
})
export class TemplateAffectationRulesComponent implements OnInit {
  @Output() rules: TemplateAffectationRule[] = [];
  @Output() deletedRules: TemplateAffectationRule[] = [];
  @Input() _category;
  get category() {
    return this._category;
  }
  set category(value) {
    this._category = value;
    this.templateService.getTemplateAffectationRules(this.category).subscribe((res) => {
      this.rules = res;
    });
  }
  constructor(
    private templateAffectationService: TemplateAffectationService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private metricInstanceService: MetricInstanceService,
    private templateService: TemplateService,
  ) {}

  ngOnInit(): void {
    this.templateService.getTemplateAffectationRules(this.category).subscribe((res) => {
      this.rules = res;
    });
  }

  edit(rule: TemplateAffectationRule) {
    let windowConf = { ...RULE_DIALOG_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.manageAffectationRule;
    this.windowService
      .openWindow(
        TemplateAffRuleDetailsComponent,
        { context: 'edit', rule, category: this.category },
        this.windowConfigService.createConfig(windowConf, 'Template Affectation Rule Details'),
      )
      .then((ruleWindow) =>
        ruleWindow.onDataChange.subscribe((rule: TemplateAffectationRule) => {
          const oldRule = this.rules.find((r: TemplateAffectationRule) => r.order == rule.order);
          if (oldRule != undefined) {
            oldRule.templateGroups = [...rule.templateGroups];
            oldRule.templates = [...rule.templates];
            oldRule.companyProfiles = [...rule.companyProfiles];
            oldRule.companiesShortName = [...rule.companiesShortName];
          }
        }),
      );
  }

  delete(rule: TemplateAffectationRule) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this rule ?').subscribe(() => {
      if (rule.id == null) {
        this.sortRulesList(rule);
      } else {
        this.templateService.deleteTemplateAffectationRules(rule.id).subscribe(() => {
          this.sortRulesList(rule);
        });
      }
    });
  }

  private sortRulesList(rule: TemplateAffectationRule) {
    this.rules.splice(this.rules.indexOf(rule), 1);
    this.deletedRules.push(rule);
    this.recalculateOrder();
  }

  displayRuleDetailsWindow() {
    let windowConf = { ...RULE_DIALOG_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.manageAffectationRule;
    this.windowService
      .openWindow(
        TemplateAffRuleDetailsComponent,
        { context: 'new', lastOrder: this.rules.length, category: this.category },
        this.windowConfigService.createConfig(windowConf, 'Template Affectation Rule Details'),
      )
      .then((ruleWindow) => {
        ruleWindow.onDataChange.subscribe((rule) => {
          this.rules.push(rule);
        });
      });
  }

  // private refresh() {
  //     this.ngOnInit();
  // }

  recalculateOrder() {
    let order = 1;
    this.rules.forEach((rule) => {
      rule.order = order;
      order++;
    });
  }

  convertToCompaniesObj(companies: any) {
    return companies.map((companyShortName) => {
      return { name: companyShortName };
    });
  }

  wrapperFunction(stuff: any) {
    return [...stuff];
  }
}
