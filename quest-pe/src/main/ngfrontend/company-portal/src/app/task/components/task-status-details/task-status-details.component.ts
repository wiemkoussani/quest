import { Component, OnInit } from '@angular/core';
import { DeliverableTaskStatusHistory } from '../../models/deliverable-task-status-history';
import { TaskService } from '../../services/task.service';
import { Window } from 'window-lib';

@Component({
  selector: 'app-task-status-details',
  templateUrl: './task-status-details.component.html',
  styleUrls: ['./task-status-details.component.css'],
})
export class TaskStatusDetailsComponent extends Window implements OnInit {
  statusHistoryList: DeliverableTaskStatusHistory[];
  constructor(private taskService: TaskService) {
    super();
  }

  ngOnInit() {
    this.loadStatusHistory();
  }
  loadStatusHistory() {
    this.statusHistoryList = [];
    this.getAllStatus();
  }

  async getAllStatus() {
    this.taskService
      .getTaskStatusHistory(this.data.taskId)
      .toPromise()
      .then((res) => {
        res.map((statusHistory) => {
          this.statusHistoryList.push(statusHistory);
        });
      });
  }
}
