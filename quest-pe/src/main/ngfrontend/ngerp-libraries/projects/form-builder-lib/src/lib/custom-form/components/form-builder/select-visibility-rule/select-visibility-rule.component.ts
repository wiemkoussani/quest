import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { getFields, Rule, VisibilityConfiguration } from 'models-lib';
import { LanguageService } from 'utils-lib';
import { RuleServiceInterface } from '../../../interfaces/rule-service.interface';

@Component({
  selector: 'app-select-visibility-rule',
  templateUrl: './select-visibility-rule.component.html',
  styleUrls: ['./select-visibility-rule.component.css'],
})
export class SelectVisibilityRuleComponent implements OnInit {
  constructor(
    @Inject('RuleService') private ruleService: RuleServiceInterface,
    private languageService: LanguageService,
  ) {}

  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  ruleList: Rule[];
  searchTerm: string;
  visibilityConfig: VisibilityConfiguration = new VisibilityConfiguration();
  ngOnInit(): void {
    if (this.data.scope == 'ESG') {
      this.data.scope = 'DEAL';
    }
    this.ruleService.loadRulesByNameAndScope(1, 30, this.data.scope, '').subscribe((res) => {
      this.ruleList = res.results;
    });
    if (this.data.config != null) {
      this.visibilityConfig = this.data.config;
    }
  }
  get lang(): string {
    return this.languageService.lang;
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit(this.visibilityConfig);
    this.closeEvent.emit();
  }
  Remove() {
    this.visibilityConfig.visibilityRule = null;
  }
  selectRule(rule: Rule) {
    this.visibilityConfig.visibilityRule = rule;
  }
  getRelatedFields(rule: Rule) {
    return getFields(rule, this.lang);
  }
  search(searchTerm) {
    console.log(searchTerm);
    this.ruleService.loadRulesByNameAndScope(1, 30, this.data.scope, searchTerm).subscribe((res) => {
      this.ruleList = res.results;
    });
  }
}
