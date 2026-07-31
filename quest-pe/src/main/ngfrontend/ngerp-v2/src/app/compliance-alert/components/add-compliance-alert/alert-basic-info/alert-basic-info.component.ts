import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChange, SimpleChanges } from '@angular/core';
import { ComplianceAlert } from 'src/app/compliance-alert/models/compliance-alert';
import { ComplianceEntity } from 'models-lib';
import { RuleService } from 'src/app/custom-rule/services/rule.service';

@Component({
  selector: 'app-alert-basic-info',
  templateUrl: './alert-basic-info.component.html',
  styleUrls: ['./alert-basic-info.component.css'],
})
export class AlertBasicInfoComponent implements OnInit {
  constructor(private ruleService: RuleService) {}
  @Input() scope: ComplianceEntity;
  @Input() alert: ComplianceAlert;
  @Input() lock = false;
  @Input() data;
  alertScopes: ComplianceEntity[] = [];
  alertScopesSuggestions: ComplianceEntity[] = [];

  submitted = false;

  severityList = [
    { label: 'Minor', value: 'MINOR' },
    { label: 'Major', value: 'MAJOR' },
    { label: 'Critical', value: 'CRITICAL' },
  ];

  ngOnInit(): void {
    this.ruleService.getRuleEntityList().subscribe((res) => {
      this.alertScopes = res;
      this.alertScopesSuggestions = res;
      console.log(this.alertScopes);
    });
  }

  validateData() {
    this.submitted = true;
    console.log(this.submitted);
    return this.alert.name != null && this.alert.active != null && this.scope != null;
  }
  searchAlertScopes(searchTerm: string) {
    this.alertScopesSuggestions = [
      ...this.alertScopes.filter((entity) => entity.name.toLowerCase().includes(searchTerm.toLowerCase())),
    ];
  }
}
