import { Component, OnInit, ViewChild } from '@angular/core';
import { DeliverableTaskHistory } from '../../models/deliverable-task-history';
import { TaskService } from '../../services/task.service';
import { isNil } from 'lodash';
import { PageRequest } from '../../../utils/models/page-request';
import { Table } from 'primeng/table';
import { WindowService } from 'window-lib';
import { TaskValidationComponent } from '../task-validation/task-validation.component';
import { TASKS_STATUS_HISTORY_CONFIG, TEMPLATE_TASK_CONFIG } from '../../tasks-config';
import { TaskStatusDetailsComponent } from '../task-status-details/task-status-details.component';

@Component({
  selector: 'app-tasks-history',
  templateUrl: './tasks-history.component.html',
  styleUrls: ['./tasks-history.component.css'],
})
export class TasksHistoryComponent implements OnInit {
  @ViewChild('Table') table: Table;
  tasks: DeliverableTaskHistory[];
  totalRecords: number;
  disabled: Boolean = false;
  nbOfRows: number = 20;
  selectedTask: any = {};
  isEmptyData: boolean = false;
  event: any;

  constructor(private taskService: TaskService, private windowService: WindowService) {}

  ngOnInit() {
    this.loadTasks();
  }

  loadTasks() {
    this.tasks = [];
    this.getAllTasks();
  }

  async getAllTasks() {
    if (!isNil(this.table)) {
      this.table.first = 0;
    }
    await this.taskService
      .getDeliverableTasksHistory(new PageRequest(1, this.nbOfRows))
      .toPromise()
      .then((res) => {
        res.results.map((task) => {
          this.tasks.push(task);
        });
        this.totalRecords = res.count;
        this.isEmptyData = this.tasks.length == 0;
      });
  }
  onPageChange(event) {
    this.event = event;
    this.taskService
      .getDeliverableTasksHistory(new PageRequest(event.first / this.nbOfRows + 1, this.nbOfRows))
      .subscribe((res) => {
        this.setPage(res['results']);
      });
  }
  setPage(data) {
    this.tasks = [];

    data.map((task) => {
      this.tasks.push(task);
    });
  }
  showTaskDetails(task: DeliverableTaskHistory) {
    let data: any = {
      taskId: task.id,
      creationDate: task.creationDate,
      company: task.companyValidator,
      step: 'After Validation',
      period: null,
      edit: false,
    };
    this.windowService.openWindow(TaskValidationComponent, data, TEMPLATE_TASK_CONFIG);
  }
  showTaskStatusHistory(taskId: number) {
    this.windowService.openWindow(TaskStatusDetailsComponent, { taskId }, TASKS_STATUS_HISTORY_CONFIG);
  }
}
