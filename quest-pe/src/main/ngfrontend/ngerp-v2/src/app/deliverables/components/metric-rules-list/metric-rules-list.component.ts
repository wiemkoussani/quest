import { Component, OnInit, ViewChild } from '@angular/core';
import { MetricRule } from '../../models/metric-rule';
import { Table } from 'primeng/table';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { isNil } from 'lodash';
import { MetricRulesComponent } from '../metric-rules/metric-rules.component';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { RULE_DIALOG_WINDOW } from '../../config/rules-config';

@Component({
  selector: 'app-metric-rules-list',
  templateUrl: './metric-rules-list.component.html',
  styleUrls: ['./metric-rules-list.component.css'],
})
export class MetricRulesListComponent implements OnInit {
  @ViewChild('Table', { static: false }) table: Table;
  rules: MetricRule[] = [];
  totalRecords: number;
  nbOfRows: number = 10;

  constructor(
    private permissionService: PermissionService,
    private metricService: MetricInstanceService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit() {
    this.getAllRules();
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  getAllRules() {
    this.metricService.getAllMetricRules().subscribe((res) => {
      this.rules = [...res];
      this.totalRecords = this.rules.length;
    });
  }

  displayRule(rule?) {
    let data: any = { rule };
    this.windowService
      .openWindowDeprecated(
        MetricRulesComponent,
        !isNil(rule) ? data : null,
        this.windowConfigService.createConfig(RULE_DIALOG_WINDOW, 'Add Metric Rule'),
      )
      .then((ruleWindow) => {
        ruleWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Metric Rule has been saved',
            'Success',
          );
          this.getAllRules();
        });
      });
  }

  delete(rule: MetricRule) {
    if (this.hasPermission('removeRole')) {
      this.confirmationDialogService.displayConfirmModal('Do you want to delete this rule').subscribe(() => {
        this.metricService.deleteMetricRule(rule.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Metric Rule has been deleted',
            'Success',
          );
          this.getAllRules();
        });
      });
    } else {
      this.confirmationDialogService.displayAlertModal('Sorry, You do not have the permission to delete metric rule');
    }
  }

  /*   filterDataPage(){

  } */
}
