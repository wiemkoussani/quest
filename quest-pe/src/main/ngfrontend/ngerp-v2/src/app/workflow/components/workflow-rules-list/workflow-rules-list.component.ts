import { Component, OnInit, ViewChild } from '@angular/core';
import { RULE_DIALOG_WINDOW } from '../../../deliverables/config/rules-config';
import { WindowService, WindowConfigService } from 'window-lib';
import { WorkflowRulesDetailsComponent } from '../workflow-rules-details/workflow-rules-details.component';
import { WorkflowRule } from '../../models/workflow-rule';
import { WorkflowService } from '../../services/workflow.service';
import { Table } from 'primeng/table';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-workflow-rules-list',
  templateUrl: './workflow-rules-list.component.html',
  styleUrls: ['./workflow-rules-list.component.css'],
})
export class WorkflowRulesListComponent implements OnInit {
  @ViewChild('Table', { static: true }) table: Table;
  rules: WorkflowRule[] = [];
  nbOfRows: number = 10;
  totalRecords: number = 0;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private workflowService: WorkflowService,
  ) {}
  ngOnInit() {
    this.getAllRules();
  }
  onPageChange($event: any) {}
  displayRuleDetailsWindow(rule?: any) {
    let data: any = { rule, totalRecords: this.totalRecords };
    this.windowService
      .openWindowDeprecated(
        WorkflowRulesDetailsComponent,
        data,
        this.windowConfigService.createConfig(RULE_DIALOG_WINDOW, 'Workflow Rules Details'),
      )
      .then((ruleWindow) => {
        ruleWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Workflow Rule has been saved',
            'Success',
          );
          this.getAllRules();
        });
      });
  }
  getAllRules() {
    this.workflowService.getAllWorkflowRules().subscribe((res) => {
      this.rules = [...res];
      this.totalRecords = this.rules.length;
    });
  }
  edit(rule: WorkflowRule) {
    let data: any = { rule, totalRecords: this.totalRecords };
    this.windowService
      .openWindowDeprecated(
        WorkflowRulesDetailsComponent,
        data,
        this.windowConfigService.createConfig(RULE_DIALOG_WINDOW, 'Workflow Rules Details'),
      )
      .then((ruleWindow) => {
        ruleWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Workflow Rule has been saved',
            'Success',
          );
          this.getAllRules();
        });
      });
  }
  delete(rule: WorkflowRule) {
    this.workflowService.deleteWorkflowRule(rule.id).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Workflow Rule has been deleted',
        'Success',
      );
      this.getAllRules();
    });
  }

  advance(rule) {
    this.workflowService.changeWorkflowRuleRank(rule.id, 'up').subscribe(() => this.getAllRules());
  }

  retreat(rule) {
    this.workflowService.changeWorkflowRuleRank(rule.id, 'down').subscribe(() => this.getAllRules());
  }
}
