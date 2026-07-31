import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';

@Component({
  selector: 'app-company-task-list',
  templateUrl: './company-task-list.component.html',
  styleUrls: ['./company-task-list.component.css'],
})
export class CompanyTaskListComponent extends Window implements OnInit {
  constructor() {
    super();
  }

  ngOnInit() {
    console.log(this.data);
  }

  responseIconList(state: string): string {
    switch (state) {
      case 'Rejected':
        return 'fa fa-times response-item';
      case 'Pending':
        return 'fa fa-refresh response-item';
      case 'In Progress':
        return 'fa fa-refresh response-item';
      case 'Waiting for validation':
        return 'fa fa-check response-item';
      case 'Validated':
        return 'fa fa-check response-item';
      case 'Finished':
        return 'fa fa-check response-item';
      case 'Pre-Sending':
        return 'fa fa-ban response-item';
    }
  }
  responseClassMap(state: string): string {
    switch (state) {
      case 'Rejected':
        return 'times';
      case 'Pending':
        return 'refresh';
      case 'In Progress':
        return 'refresh';
      case 'Waiting for validation':
        return 'check-transparent';
      case 'Validated':
        return 'check';
      case 'Finished':
        return 'check';
      case 'Pre-Sending':
        return 'ban';
    }
  }
  getStateClass(state: any): string {
    switch (state) {
      case 'In Progress':
        return 'in-progress';
      case 'Finished':
        return 'finished';
      case 'Pre-Sending':
        return 'paused';
    }
  }
}
