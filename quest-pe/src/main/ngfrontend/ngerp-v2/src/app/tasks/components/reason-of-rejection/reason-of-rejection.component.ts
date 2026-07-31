import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { TasksService } from '../../services/tasks.service';
import { Window } from 'window-lib';
import { DeliverableTaskInstanceRejected } from '../../models/deliverable-task-instance-rejected';

@Component({
  selector: 'app-reason-of-rejection',
  templateUrl: './reason-of-rejection.component.html',
  styleUrls: ['./reason-of-rejection.component.css'],
})
export class ReasonOfRejectionComponent extends Window implements OnInit {
  reasonOfRejection: string = '';
  isReSend: boolean = false;

  constructor(private taskService: TasksService) {
    super();
  }

  ngOnInit() {}

  sendTaskRejection() {
    switch (this.data.taskType) {
      case 'WORKFLOW_TASK': {
        this.taskService.rejectDynamicRequest(this.data.taskId, this.reasonOfRejection).subscribe(() => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
        break;
      }
      case 'DELIVERABLE_TASK_INSTANCE_VALIDATION': {
        let taskRejected: DeliverableTaskInstanceRejected = new DeliverableTaskInstanceRejected();
        taskRejected.isReSend = this.isReSend;
        taskRejected.comment = this.reasonOfRejection.length == 0 ? null : this.reasonOfRejection;
        taskRejected.id = this.data.taskId;

        this.taskService.rejectDeliverableTask(taskRejected).subscribe(() => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
        break;
      }
      case 'DEAL_VALIDATION_TASK': {
        let taskOpportunity = {
          taskId: this.data.task.id,
          companyId: this.data.task.dealDetails.companyDetails.id,
          dealId: this.data.task.dealDetails.id,
          isReSend: this.isReSend,
          comment: this.reasonOfRejection.length == 0 ? null : this.reasonOfRejection,
        };
        this.taskService.rejectTaskOpportunity(taskOpportunity).subscribe((res) => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        });
        break;
      }
      default: {
        break;
      }
    }
  }

  exitWindow() {
    this.closeEvent.emit();
  }
}
