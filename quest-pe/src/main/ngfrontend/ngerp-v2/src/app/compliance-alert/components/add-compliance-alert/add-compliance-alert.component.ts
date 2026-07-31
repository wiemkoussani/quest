import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ComplianceEntity, NotificationStatusEnum } from 'models-lib';
import { RuleService } from 'src/app/custom-rule/services/rule.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { ComplianceAlert } from '../../models/compliance-alert';
import { ComplianceAlertService } from '../../services/compliance-alert.service';
import { AlertAlertingRuleComponent } from './alert-alerting-rule/alert-alerting-rule.component';
import { AlertBasicInfoComponent } from './alert-basic-info/alert-basic-info.component';
import { AlertMonitoringTargetComponent } from './alert-monitoring-target/alert-monitoring-target.component';
import { AlertNotificationRuleComponent } from './alert-notification-rule/alert-notification-rule.component';
import { LanguageService, LARGE, TableDirective } from 'utils-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_COMPLIANCE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AddRuleComponent } from 'src/app/custom-rule/components/add-rule/add-rule.component';
import { TranslateService } from '@ngx-translate/core';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'app-add-compliance-alert',
  templateUrl: './add-compliance-alert.component.html',
  styleUrls: ['./add-compliance-alert.component.css'],
})
export class AddComplianceAlertComponent implements OnInit {
  constructor(
    public searchService: SearchService,
    private ruleService: RuleService,
    private complianceAlertService: ComplianceAlertService,
    private translate: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private permissionService: PermissionService,
    private globalMessageService: GlobalMessageService,
  ) {}

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  alert: ComplianceAlert = new ComplianceAlert();
  translationData: any;

  steps: any = [
    { label: 'Basic Info' },
    { label: 'Monitoring Target' },
    { label: 'Alerting Rule' },
    { label: 'Notification Rule' },
  ];
  selectedStepIndex: number = 0;
  selectedScope: ComplianceEntity;
  @ViewChild('basicInfo') basicInfoComponent: AlertBasicInfoComponent;
  @ViewChild('monitoringTarget') monitoringTargetComponent: AlertMonitoringTargetComponent;
  @ViewChild('alertingRule') alertingRuleComponent: AlertAlertingRuleComponent;
  @ViewChild('notificationRule') notificationRuleComponent: AlertNotificationRuleComponent;
  @Input() data: any;
  lock = false;
  async ngOnInit() {
    this.translationData = this.translate.instant('RULE_LIST');
    if (this.data?.relatedTo != null) {
      this.selectedScope = await this.ruleService.getComplianceEntityUsingEnum(this.data.relatedTo.type).toPromise();
      this.alert.monitoringTargets = [this.data?.relatedTo];
      this.alert.monitoringTargetingType = 'INCLUDE';
      this.lock = true;
    }
    if (this.data != null && this.data.relatedTo == null) {
      this.alert = this.data;
      this.selectedScope = this.alert.rule.scope;
    }
  }

  save() {
    let valid: boolean = this.notificationRuleComponent.validateData();
    let isMinimumFrequency: boolean = this.notificationRuleComponent.isMinimumFrequency();
    if (!valid) {
      if (!isMinimumFrequency) {
        this.sendMinimumFrequencyMessage(this.translationData.MINIMUM_ALERT_FREQUENCY);
      }
      return;
    }
    this.complianceAlertService.saveAlert(this.alert).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  sendMinimumFrequencyMessage(msg: string): void {
    this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Info, msg, 'Info');
  }

  cancel() {
    this.closeEvent.emit();
  }

  next() {
    let valid = false;
    if (this.selectedStepIndex == 0) {
      valid = this.basicInfoComponent.validateData();
      if (this.selectedScope != this.basicInfoComponent.scope) {
        this.selectedScope = this.basicInfoComponent.scope;
        this.alert.monitoringTargets = [];
      }
    } else if (this.selectedStepIndex == 1) {
      valid = this.monitoringTargetComponent.validateData();
    } else if (this.selectedStepIndex == 2) {
      valid = this.alertingRuleComponent.validateData();
    }
    if (valid) {
      this.selectedStepIndex++;
    }
  }
  back() {
    this.selectedStepIndex--;
  }
  addRule() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.addComplianceRule;
    this.windowService
      .openWindow(
        AddRuleComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.translationData.ADD_RULE),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          if (this.alertingRuleComponent) this.alertingRuleComponent.getRules();
        }),
      );
  }
  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
