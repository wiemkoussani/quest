import { Component, Input, OnInit } from '@angular/core';
import { WorkflowService } from '../../../services/workflow.service';
import { Status, CustomWorkflow, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { Window } from 'window-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-follow-on-workflow',
  templateUrl: './follow-on-workflow.component.html',
  styleUrls: ['./follow-on-workflow.component.css'],
})
export class FollowOnWorkflowComponent extends Window implements OnInit {
  @Input() customWorkflowId: number;
  enableFollowOnStatus: Status[] = [];
  currentWorkflowStatusList: Status[] = [];
  customWorkflowList: CustomWorkflow[] = [];
  followOnWorkflow: CustomWorkflow;
  followOnWorkflowStatusList: Status[] = [];
  approvalFollowOnStatus: Status[] = [];

  constructor(private workflowService: WorkflowService, private globalMessageService: GlobalMessageService) {
    super();
  }
  ngOnInit() {
    this.workflowService.getLastStatusGroupByCustomWorkflow(this.customWorkflowId).subscribe((res) => {
      this.currentWorkflowStatusList = res.statusList;
      this.workflowService.getFollowOnConfigurationParameters(this.customWorkflowId).subscribe((res) => {
        this.customWorkflowList = res.allCustomWorkflow;
        this.workflowService.getFollowOnConfiguration(this.customWorkflowId).subscribe((res: FollowOnConfiguration) => {
          this.enableFollowOnStatus = this.currentWorkflowStatusList.filter((status) =>
            res.enableFollowOnStatus.some((resStatus) => resStatus.id == status.id),
          );
          this.followOnWorkflow = this.customWorkflowList.find(
            (workflow) => res.followOnCustomWorkflow.id == workflow.id,
          );
          this.approvalFollowOnStatus = res.approvalFollowOnStatus;
          this.loadApprovalStatusOptions(this.followOnWorkflow.id);
        });
      });
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    const followOnConfiguration: FollowOnConfiguration = {
      enableFollowOnStatus: this.enableFollowOnStatus,
      followOnCustomWorkflow: this.followOnWorkflow,
      approvalFollowOnStatus: this.approvalFollowOnStatus,
    };
    this.workflowService.saveFollowOnConfiguration(this.customWorkflowId, followOnConfiguration).subscribe(() => {
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.FOLLOW_ON,
      );
    });
  }

  loadApprovalStatusOptions(followOnWorkflowId: any) {
    this.workflowService.getLastStatusGroupByCustomWorkflow(followOnWorkflowId).subscribe((res) => {
      this.followOnWorkflowStatusList = res.statusList;
    });
  }
}
interface FollowOnConfiguration {
  enableFollowOnStatus: Status[];
  followOnCustomWorkflow: any;
  approvalFollowOnStatus: any;
}
