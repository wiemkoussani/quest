import { Component, OnInit } from '@angular/core';
import { TasksService } from '../../services/tasks.service';
import { WindowService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ProcessUploadTaskGroupComponent } from './instance-task-uploder/process-upload-task-group.component';
import { MEDIUM, LARGE } from 'utils-lib';
import { ProcessValidateArtifactTaskComponent } from './instance-task-validator/process-validate-artifact-task.component';
import { noop } from 'rxjs';
import { ProcessValidateStepTaskComponent } from './intance-step-task/process-validate-step-task.component';
import { ProcessInstanceService } from '../../../pipeline/services/process-instance.service';
import { ProcessUpdateDocumentTaskComponent } from './upload-document-task/process-update-document-task.component';
import { FillMandatoryFieldsFormTaskComponent } from './fill-mandatory-fields-form-task/fill-mandatory-fields-form-task.component';
import { ChecklistTaskComponent } from './checklist-task/checklist-task.component';

@Component({
  selector: 'app-process-tasks-notifications',
  templateUrl: './process-tasks-notifications.component.html',
  styleUrls: ['./process-tasks-notifications.component.css'],
})
export class ProcessTasksNotificationsComponent implements OnInit {
  tasks: ProcessTaskHeader[] = [];
  isArchiveTabActive: boolean = false;
  constructor(
    private tasksService: TasksService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private processInstanceService: ProcessInstanceService,
  ) {}
  ngOnInit() {
    this.isArchiveTabActive ? noop() : this.loadTasks();
  }

  private loadTasks() {
    this.tasks = [];
    this.tasksService.getProcessTasks().subscribe((res) => {
      res.forEach((taskList) => {
        taskList.forEach((task) => this.tasks.push(task));
        console.log(this.tasks);
      });
    });
  }
  // private loadArchivedTasks() {
  //   this.tasksService.getArchivedProcessTasks().subscribe(
  //       res => {
  //         this.tasks = res;
  //       }
  //   );
  // }

  // archiveTask(task: UploadArtifactTaskHeader){
  //   this.tasksService.archiveProcessTask(task.id).subscribe(res=>{
  //         this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Task has been archived' })
  //       },
  //       error=>console.log(error ));
  // }

  openTask(task: ProcessTaskHeader) {
    if (ProcessTasksNotificationsComponent.getTaskType(task) == 'UPLOAD_ARTIFACT') {
      this.windowService
        .openWindowDeprecated(
          ProcessUploadTaskGroupComponent,
          { uploadArtifactTaskIdList: task.uploadArtifactTaskIdList },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.processInstanceService.emitRefreshProcess();
          });
        });
    } else if (ProcessTasksNotificationsComponent.getTaskType(task) == 'VALIDATE_ARTIFACT') {
      this.windowService
        .openWindowDeprecated(
          ProcessValidateArtifactTaskComponent,
          { validationArtifactTaskId: task.validationArtifactTaskId },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.processInstanceService.emitRefreshProcess();
          });
        });
    } else if (ProcessTasksNotificationsComponent.getTaskType(task) == 'VALIDATE_STEP') {
      this.windowService
        .openWindowDeprecated(
          ProcessValidateStepTaskComponent,
          { validationStepTaskId: task.validationStepTaskId },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.processInstanceService.emitRefreshProcess();
          });
        });
    } else if (ProcessTasksNotificationsComponent.getTaskType(task) == 'UPDATE_DOCUMENT') {
      this.windowService
        .openWindowDeprecated(
          ProcessUpdateDocumentTaskComponent,
          { editDocumentTaskId: task.editDocumentTaskId },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Task has been validated successfully',
              'Success',
            );
            this.processInstanceService.emitRefreshProcess();
          });
        });
    } else if (ProcessTasksNotificationsComponent.getTaskType(task) == 'VALIDATION_FORM_TASK') {
      this.windowService
        .openWindowDeprecated(
          FillMandatoryFieldsFormTaskComponent,
          { validationFormTaskId: task.validationFormTaskId },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Task has been validated successfully',
              'Success',
            );
            this.processInstanceService.emitRefreshProcess();
          });
        });
    } else if (ProcessTasksNotificationsComponent.getTaskType(task) == 'VALIDATION_CHECKLIST_TASK') {
      this.windowService
        .openWindowDeprecated(
          ChecklistTaskComponent,
          { validationChecklistTaskId: task.validationChecklistTaskId },
          LARGE,
        )
        .then((window) => {
          window.onDataChange.subscribe((msg) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Task has been validated successfully',
              'Success',
            );
            this.processInstanceService.emitRefreshProcess();
          });
        });
    }
  }

  private static getTaskType(
    task: ProcessTaskHeader,
  ):
    | 'UPDATE_DOCUMENT'
    | 'UPLOAD_ARTIFACT'
    | 'VALIDATE_ARTIFACT'
    | 'VALIDATE_STEP'
    | 'VALIDATION_FORM_TASK'
    | 'VALIDATION_CHECKLIST_TASK' {
    if (task.uploadArtifactTaskIdList != null) return 'UPLOAD_ARTIFACT';
    if (task.validationArtifactTaskId != null) return 'VALIDATE_ARTIFACT';
    if (task.validationStepTaskId != null) return 'VALIDATE_STEP';
    if (task.editDocumentTaskId != null) return 'UPDATE_DOCUMENT';
    if (task.validationFormTaskId != null) return 'VALIDATION_FORM_TASK';
    if (task.validationChecklistTaskId != null) return 'VALIDATION_CHECKLIST_TASK';
  }

  // unArchiveRequest(task: UploadArtifactTaskHeader) {
  //   this.tasksService.archiveProcessTask(task.id).subscribe(res=>{
  //         this.messageService.add({ severity: 'success', summary: 'Success', detail: 'Task has been archived' })
  //       },
  //       error=>console.log(error ));
  // }
}

class ProcessTaskHeader {
  deal: string;
  process: string;
  step: string;
  artifact: string;
  uploadArtifactTaskIdList: number[];
  validationArtifactTaskId: number;
  editDocumentTaskId: number;
  document: any;
  validated: Boolean;
  validationStepTaskId: number;
  validationFormTaskId: number;
  validationChecklistTaskId: number;
}
