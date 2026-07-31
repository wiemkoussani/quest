import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TasksService } from '../../services/tasks.service';
import { WindowService, WindowConfigService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { LARGE } from 'utils-lib';

import { ProcessInstanceService } from '../../../pipeline/services/process-instance.service';
import { noop, Subscription } from 'rxjs';
import { ManualTaskComponent } from '../manual-task/manual-task.component';
import { CalendarComponent } from 'src/app/calendar/components/calendar/calendar.component';
import { isNil } from 'lodash';
import { AddDelegationComponent } from '../add-delegation/add-delegation.component';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { Task } from '../../models/task';
import { SpecificTaskTypeEnum } from '../../models/specific-task-type.enum';
import { TaskDetailsComponent } from '../task-details/task-details.component';
import { OverlayPanel } from 'primeng/overlaypanel';

@Component({
  selector: 'app-tasks',
  templateUrl: './tasks.component.html',
  styleUrls: ['./tasks.component.css'],
  providers: [],
})
export class TasksComponent implements OnInit, OnDestroy {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  @ViewChild('ManualTasks', { read: ViewContainerRef }) manualTasksContainer: ViewContainerRef;
  @ViewChild('TaskCalendar', { read: ViewContainerRef }) taskCalendarContainer: ViewContainerRef;
  archived: Boolean = false;
  private subscription = new Subscription();
  tasks: Task[] = [];
  archivedTasks: Task[] = [];
  selectedTasks: Task[] = [];
  datesList = [];

  taskMap: Map<string, any[]> = new Map<string, any[]>();

  constructor(
    private taskService: TasksService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private notificationService: NotificationService,
    private cfr: ComponentFactoryResolver,
    private processInstanceService: ProcessInstanceService,
  ) {
    this.tasks = [];
  }

  ngOnInit() {
    this.taskService.markTasksSeen().subscribe(() => {
      this.notificationService.updateTasksNumber(0);
    });
    this.subscription.add(
      this.processInstanceService.$refreshProcess.subscribe(() => {
        this.getAllTasks();
      }),
    );
    this.getAllTasks(true);
  }

  getAllTasks(init?: boolean) {
    this.taskMap = new Map();
    this.taskService.getAllGlobalTasks().subscribe((res) => {
      [...res].forEach((task) => {
        const raw = isNil(task.deadlineDate) ? task.creationDate : task.deadlineDate;
        task.date = new Date(raw);
        task.date.setHours(0, 0, 0, 0);
      });
      this.tasks = [...res].filter((task) => isNil(task.archived) || !task.archived);
      this.archivedTasks = [...res].filter((task) => !isNil(task.archived) && task.archived);
      this.getSectionTasks();
    });
  }

  initMap(tasks: Task[]) {
    this.taskMap = new Map<string, any[]>();
    let groupedMap: Map<any, any> = new Map(Object.entries(this.groupBy(tasks, 'date')));
    let datesList = [];
    Array.from(groupedMap.keys()).map((date) => {
      datesList.push(new Date(date));
    });
    this.sortDate(datesList);
    this.datesList = [...datesList].reverse();
    this.datesList.map((val) => {
      this.taskMap.set(val, groupedMap.get(String(val)));
    });
  }

  ngOnDestroy(): void {
    this.subscription.unsubscribe();
  }

  delegateTask(task: any) {
    console.log(task);

    this.windowService
      .openWindowDeprecated(
        AddDelegationComponent,
        { entities: [task], type: 'TASK' },
        this.windowConfigService.createConfig(ACTIONS_CONFIG, 'Delegation'),
      )
      .then((delegationWindow) => {
        delegationWindow.onDataChange.subscribe((res) => {
          this.getAllTasks();
        });
      });
  }

  onTabChange(event) {
    this.getAllTasks();
    switch (event.index) {
      case 0: {
        this.archived = false;
        this.getSectionTasks();
        break;
      }
      case 1: {
        this.archived = false;
        this.insertManualTasksSection();

        break;
      }
      case 2: {
        this.archived = false;
        this.insertTaskCalendarComponent();
        break;
      }
      case 3: {
        this.archived = true;
        this.getSectionTasks();
        break;
      }
      default: {
        break;
      }
    }
  }

  insertManualTasksSection() {
    this.manualTasksContainer.clear();
    const manualTaskFactory = this.cfr.resolveComponentFactory(ManualTaskComponent);
    const manualTaskComponent = manualTaskFactory.create(this.manualTasksContainer.parentInjector);
    manualTaskComponent.instance.dataChangeEvent.subscribe(() => {
      this.getAllTasks();
    });
    this.manualTasksContainer.insert(manualTaskComponent.hostView);
  }
  insertTaskCalendarComponent() {
    this.taskCalendarContainer.clear();
    const factory = this.cfr.resolveComponentFactory(CalendarComponent);
    const component = factory.create(this.taskCalendarContainer.parentInjector);
    component.instance.taskRelated = true;
    this.taskCalendarContainer.insert(component.hostView);
  }

  getTaskGenericType(
    taskType: SpecificTaskTypeEnum,
  ):
    | 'WORKFLOW_TASK'
    | 'MANUAL_TASK'
    | 'DELIVERABLE_TASK'
    | 'PROCESS_TASK'
    | 'UPDATE_DOCUMENT'
    | 'MISSION_TASK'
    | 'GRANT_TASK'
    | 'TASK_OPPORTUNITY' {
    if ([SpecificTaskTypeEnum.DELETE, SpecificTaskTypeEnum.RBAC, SpecificTaskTypeEnum.MANUAL].includes(taskType))
      return 'MANUAL_TASK';
    if (
      [
        SpecificTaskTypeEnum.DELIVERABLE_TASK_DISPATCH,
        SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE,
        SpecificTaskTypeEnum.DELIVERABLE_TASK_INSTANCE_VALIDATION,
      ].includes(taskType)
    )
      return 'DELIVERABLE_TASK';
    if (
      [SpecificTaskTypeEnum.DYNAMIC_VALIDATION_REQUEST, SpecificTaskTypeEnum.DYNAMIC_MORE_INFORMATION_REQUEST].includes(
        taskType,
      )
    )
      return 'WORKFLOW_TASK';
    if (
      [
        SpecificTaskTypeEnum.UPLOAD_ARTIFACT_TASK,
        SpecificTaskTypeEnum.FILL_MANDATORY_FIELDS_FORM_TASK,
        SpecificTaskTypeEnum.CHECKLIST_TASK,
        SpecificTaskTypeEnum.VALIDATION_CHECKLIST_TASK,
        SpecificTaskTypeEnum.VALIDATION_ARTIFACT_TASK,
        SpecificTaskTypeEnum.UPDATE_DOCUMENT_REQUEST,
        SpecificTaskTypeEnum.VALIDATION_STEP_TASK,
      ].includes(taskType)
    )
      return 'PROCESS_TASK';
    if ([SpecificTaskTypeEnum.UPDATE_DOCUMENT].includes(taskType)) return 'UPDATE_DOCUMENT';
    if ([SpecificTaskTypeEnum.MISSION_REQUEST_VALIDATION_TASK].includes(taskType)) return 'MISSION_TASK';
    if (
      [
        SpecificTaskTypeEnum.GRANT_CHECKLIST_TASK,
        SpecificTaskTypeEnum.GRANT_VALIDATION_TASK,
        SpecificTaskTypeEnum.GRANT_UPLOAD_DOCUMENT_TASK,
      ].includes(taskType)
    )
      return 'GRANT_TASK';
    if ([SpecificTaskTypeEnum.DEAL_VALIDATION_TASK, SpecificTaskTypeEnum.DEAL_EVALUATION_TASK].includes(taskType))
      return 'TASK_OPPORTUNITY';
  }

  taskTypeToString(taskType: SpecificTaskTypeEnum): string {
    return SpecificTaskTypeEnum.toString(taskType);
  }

  getNbOfDaysRemaining(deadline: number) {
    var diff = Math.abs(new Date(deadline).getTime() - new Date().getTime());
    var diffDays = Math.ceil(diff / (1000 * 3600 * 24));
    return diffDays > 1 ? diffDays : 0;
  }

  archiveTask(task: Task, changeToCurrent: Boolean) {
    this.taskService.archiveTask(task.id, task['type'], changeToCurrent).subscribe((res) => {
      this[changeToCurrent ? 'archivedTasks' : 'tasks'].push(res);
      this[changeToCurrent ? 'tasks' : 'archivedTasks'].splice(
        this[changeToCurrent ? 'tasks' : 'archivedTasks'].indexOf(task),
        1,
      );
      this.getAllTasks();
    });
  }

  getSectionTasks(): Task[] {
    this.selectedTasks = [];
    this.selectedTasks = this.archived ? this.archivedTasks : this.tasks;
    this.initMap(this.selectedTasks);
    return this.selectedTasks;
  }

  async getTaskDetails(task: Task) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.taskprocess;
    if (
      task.type != 'GRANT_CHECKLIST_TASK' &&
      task.type != 'GRANT_VALIDATION_TASK' &&
      task.type != 'GRANT_ORDER_GENERATION_TASK' &&
      task.type != 'GRANT_UPLOAD_DOCUMENT_TASK'
    ) {
      await this.taskService
        .getTaskDetails(task.id, task['type'])
        .toPromise()
        .then((res) => {
          console.log(res);
          this.windowService
            .openWindowDeprecated(
              TaskDetailsComponent,
              { task: res },
              this.windowConfigService.createConfig(windowConf, this.taskTypeToString(task['type'])),
            )
            .then((window) =>
              window.onDataChange.subscribe((res) => {
                this.getAllTasks();
              }),
            );
        });
    } else {
      await this.taskService
        .getGrantTaskDetails(task.id)
        .toPromise()
        .then((res) => {
          console.log(res);
          this.windowService
            .openWindowDeprecated(
              TaskDetailsComponent,
              { task: res },
              this.windowConfigService.createConfig(LARGE, this.taskTypeToString(task['type'])),
            )
            .then((window) =>
              window.onDataChange.subscribe((res) => {
                this.getAllTasks();
              }),
            );
        });
    }
  }

  groupBy = (taskList, key) => {
    return taskList.reduce((result, currentItem) => {
      (result[currentItem[key]] = result[currentItem[key]] || []).push(currentItem);
      return result;
    }, {});
  };
  sortDate(list) {
    list.sort((a: Date, b: Date) => {
      return a.getTime() - b.getTime();
    });
  }

  showMoreOptionOverlay(event, moreOptions, task) {
    event.stopPropagation();
    moreOptions.task = task;
    moreOptions.toggle(event);
  }
}
