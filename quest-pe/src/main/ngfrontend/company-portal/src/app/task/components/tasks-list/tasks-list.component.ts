import { Component, OnInit } from '@angular/core';
import { DeliverableTask } from '../../models/deliverable-task';
import { TaskService } from '../../services/task.service';
import { WindowService, ConfirmationDialogService, Window } from 'window-lib';
import { TaskValidationComponent } from 'src/app/task/components/task-validation/task-validation.component';
import { TEMPLATE_TASK_CONFIG } from 'src/app/task/tasks-config';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SpecificTaskTypeEnum } from '../../models/specific-task-type-enum.enum';

@Component({
  selector: 'app-tasks-list',
  templateUrl: './tasks-list.component.html',
  styleUrls: ['./tasks-list.component.css'],
})
export class TasksListComponent extends Window implements OnInit {
  datesList: any[];

  taskMap: Map<string, any[]> = new Map<string, any[]>();

  tasks: DeliverableTask[];

  constructor(
    private taskService: TaskService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super();
  }

  ngOnInit() {
    let data: any = { archived: false };
    this.data = { ...data };
    this.loadTasks();
  }

  loadTasks() {
    this.tasks = [];
    this.taskService.getDeliverableTasks().subscribe((res) => {
      this.tasks = [...res['results']];
      this.initMap(this.tasks);
    });
  }
  loadArchivedTasks() {
    this.tasks = [];
    this.taskMap = new Map<string, any[]>();
    this.datesList = [];
    this.taskService.getArchivedDeliverableTasks().subscribe((res) => {
      this.tasks = [...res['results']];
      this.initMap(this.tasks);
    });
  }

  groupByl = (array, property) => {
    return array.reduce((map, obj) => {
      const key = new Date(obj[property]).toLocaleDateString(undefined, {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
      });
      if (!map.has(key)) {
        map.set(key, []);
      }
      map.get(key).push(obj);
      return map;
    }, new Map());
  };

  sortDate(list) {
    const dateObjects = list.map((dateString) => new Date(dateString));
    dateObjects.sort((a, b) => a - b);
    list = dateObjects.map((date) =>
      date.toLocaleDateString(undefined, {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
      }),
    );
  }

  initMap(tasks: DeliverableTask[]) {
    this.taskMap = new Map<string, any[]>();
    const groupedMap: Map<any, any[]> = this.groupByl(tasks, 'creationDate');
    let datesList = [];
    Array.from(groupedMap.keys()).map((date) => {
      datesList.push(date);
    });
    this.sortDate(datesList);
    this.datesList = [...datesList].reverse();
    this.datesList.map((val) => {
      this.taskMap.set(val, groupedMap.get(String(val)));
    });
    console.log(this.taskMap);
    console.log(this.datesList);
  }
  executeTask(task: DeliverableTask) {
    let data: any = {
      taskId: task.id,
      creationDate: task.creationDate,
      company: task.companyValidator,
      step: task.validationType == 'VALIDATION' ? 'Validation' : 'After Validation',
      period: task.validationType == 'VALIDATION' ? task.scenarioPeriod : null,
      edit: true,
      isMetricsList: false,
    };
    this.windowService.openWindow(TaskValidationComponent, data, TEMPLATE_TASK_CONFIG).then((window) => {
      window.onDataChange.subscribe((msg) => {
        this.displayNotificationByMessage(msg);
        this.data.archived ? this.loadArchivedTasks() : this.loadTasks();
      });
    });
  }
  archive(taskId: number) {
    // this.taskService.archiveTask(taskId).subscribe(res=>{
    //   this.messageService.add({});
    //   this.loadTasks();
    // });
  }

  displayNotificationByMessage(message: string) {
    if (message == 'Submitted') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Task submitted successfully',
        'Success',
      );
    }
    if (message == 'Unauthorized') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Task already submitted',
        'Error',
      );
    }
    if (message == 'Unspecified Period') {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please specify the period',
        'Period Required',
      );
    }
  }

  rejectTask(task: DeliverableTask) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this task ?').subscribe(() => {
      this.taskService.deleteDeliverableTask(task.id).subscribe((res) => {
        this.data.archived ? this.loadArchivedTasks() : this.loadTasks();
      });
    });
  }
  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.data.archived = false;
        this.loadTasks();
        break;
      }
      case 1: {
        this.data.archived = true;
        this.loadArchivedTasks();
        break;
      }
      default:
        break;
    }
  }

  taskTypeToString(taskType: SpecificTaskTypeEnum): string {
    return SpecificTaskTypeEnum.toString(taskType);
  }
}
