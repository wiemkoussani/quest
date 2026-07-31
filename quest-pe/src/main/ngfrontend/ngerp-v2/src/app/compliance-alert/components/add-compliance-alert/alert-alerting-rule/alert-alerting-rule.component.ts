import { Component, Input, OnInit } from '@angular/core';
import { ComplianceAlert } from 'src/app/compliance-alert/models/compliance-alert';
import { ComplianceEntity, getFields, Rule } from 'models-lib';
import { RuleService } from 'src/app/custom-rule/services/rule.service';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-alert-alerting-rule',
  templateUrl: './alert-alerting-rule.component.html',
  styleUrls: ['./alert-alerting-rule.component.css'],
})
export class AlertAlertingRuleComponent implements OnInit {
  constructor(private ruleService: RuleService, private languageService: LanguageService) {}

  @Input() scope: ComplianceEntity;
  @Input() alert: ComplianceAlert;
  @Input() data;

  ruleList: Rule[];
  searchTerm: string;
  submitted = false;
  showNoRuleErrorMsg: boolean = false;

  ngOnInit(): void {
    this.getRules();
  }
  get lang(): string {
    return this.languageService.lang;
  }
  validateData(): boolean {
    return this.ruleList.length > 0 && this.alert.rule !== null && this.alert.rule !== undefined;
  }
  selectRule(rule: Rule) {
    if (this.data?.isReadOnlyAccessRights || this.data?.readOnly) {
      return;
    }
    this.alert.rule = rule;
  }

  search() {
    this.ruleService.loadRulesByNameAndScopeId(1, 30, this.scope.id, this.searchTerm).subscribe((res) => {
      this.ruleList = res.results;
    });
  }
  getRelatedFields(rule: Rule) {
    return getFields(rule, this.lang);
  }

  formatHtmlToString(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }
  getRules() {
    this.ruleService.loadRulesByNameAndScopeId(1, 30, this.scope.id, '').subscribe((res) => {
      this.showNoRuleErrorMsg = res.results.length <= 0;
      return (this.ruleList = res.results);
    });
  }
}
