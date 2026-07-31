import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { AuditComponent, MEDIUM, TableDirective } from 'utils-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_COMPLIANCE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { AddComplianceAlertComponent } from '../add-compliance-alert/add-compliance-alert.component';
import { TableConfig } from '../../compliance-alert-list-config';
import { ComplianceAlert } from '../../models/compliance-alert';
import { ComplianceAlertService } from '../../services/compliance-alert.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum, PageQuery } from 'models-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { PageRequest } from 'src/app/utils/models/page-request';
import { isNil } from 'lodash';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-compliance-alert-list',
  templateUrl: './compliance-alert-list.component.html',
  styleUrls: ['./compliance-alert-list.component.css'],
})
export class ComplianceAlertListComponent extends AuditComponent implements OnInit {
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private complianceAlertService: ComplianceAlertService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @Input() relatedTo;
  @Input() data;

  alerts: ComplianceAlert[] = [];
  tableDirective: TableDirective;
  hasUpdateAccess: boolean = true;
  ngOnInit(): void {}

  loadAlert = (pageRequested: PageQuery) => {
    let monitoringTargets = this.relatedTo?.id ? [this.relatedTo?.id] : [];
    return this.complianceAlertService.loadAlerts(pageRequested, this.relatedTo?.type, monitoringTargets);
  };

  tableUtil = new TableUtil(this.loadAlert, TableConfig.getRuleTableColumns, null, TableConfig.getFieldMapping());

  addAlert() {
    let data = this.relatedTo != null ? { relatedTo: this.relatedTo } : null;
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.complianceAlert;
    this.windowService
      .openWindow(
        AddComplianceAlertComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add Compliance Alert'),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          // this.alerts.push(res);
          this.tableDirective.reloadTable();
        }),
      );
  }

  editAlert(alert: ComplianceAlert) {
    let data = { ...alert, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights, readOnly: this.data?.readOnly };
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_COMPLIANCE.complianceAlert;
    this.windowService
      .openWindow(
        AddComplianceAlertComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Edit Compliance Alert'),
      )
      .then((window) =>
        window.onDataChange.subscribe((res: ComplianceAlert) => {
          let index = this.alerts.findIndex((value) => alert.id == value.id);
          this.alerts[index] = res;
        }),
      );
  }

  getAssigneList(alert: ComplianceAlert) {
    let result = '';
    alert.alertRoles.forEach((role) => (result += `${role.fieldName},`));
    alert.assignees.forEach((user) => (result += `${user.name},`));
    result = result.slice(0, result.length - 1);
    return result;
  }

  toggleActiveAlert(event, alert: ComplianceAlert) {
    console.log('test');
    this.complianceAlertService.activateAlert(alert.id, event).subscribe(
      (res) => (alert.active = !alert.active),
      (error) => console.log(error),
    );
  }
  refreshPage() {
    this.tableDirective.reloadPage();
  }
  removeAlert(alert: ComplianceAlert) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this Alert ?')
      .subscribe((res) => {
        this.complianceAlertService.removeAlert(alert.id).subscribe(
          (res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Alert deleted',
              'Success',
            );
            this.refreshPage();
          },
          (error) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Alert delete Failed',
              'Failure',
            );
            this.refreshPage();
          },
        );
      });
  }
  formatHtmlToString(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
}
