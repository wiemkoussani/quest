import { Component, OnInit } from '@angular/core';
import { AffinityService } from '../../service/affinity.service';
import { FailedTask } from '../../model/failed-tasks';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-affinity-task',
  templateUrl: './affinity-task.component.html',
  styleUrls: ['./affinity-task.component.css'],
})
export class AffinityTaskComponent implements OnInit {
  failedTasks: FailedTask[] = [];
  cols = [
    { field: 'actionType', header: 'Action Type' },
    { field: 'fieldName', header: 'Field Name' },
    { field: 'relatedTo', header: 'Related To' },
    { field: 'reasonOfFailure', header: 'Reason Of Failure' },
  ];

  constructor(private affinityService: AffinityService, private globalMessageService: GlobalMessageService) {}

  ngOnInit() {
    this.affinityService.getFailedTasks().subscribe((res) => {
      this.failedTasks = res;
    });
  }

  retryFailedTask(task: FailedTask) {
    this.affinityService.retryFailedTask(task).subscribe((res) => {
      console.log(res);
      if (res['isSuccessful']) {
        this.affinityService.getFailedTasks().subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Task had been registred successfully',
            'Success',
          );
          this.failedTasks = [];
          this.failedTasks = res;
        });
      } else {
        task.reasonOfFailure = res['reasonOfFailure'];
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          res['reasonOfFailure'],
        );
      }
    });
  }
}
