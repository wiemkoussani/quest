import { Component, OnInit } from '@angular/core';
import { TableDirective } from 'utils-lib';
import { TableUtil } from '../../../utils/models/table-util';
import { TaskOpportunityService } from '../../services/task-opportunity.service';
import { TableConfig } from '../../pipeline.config';
import { isNil } from 'lodash';

@Component({
  selector: 'app-task-opportunity-history',
  templateUrl: './task-opportunity-history.component.html',
  styleUrls: ['./task-opportunity-history.component.css'],
})
export class TaskOpportunityHistoryComponent implements OnInit {
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.taskOpportunityService.loadFundRaisingActivitiesPage,
    TableConfig.getTaskOpportunityHistoryColumns,
    null,
    TableConfig.getTaskOpportunityHistoryFieldMapping(),
  );

  constructor(private taskOpportunityService: TaskOpportunityService) {}

  ngOnInit(): void {}

  getUsers(evaluations: any[]) {
    let users: string[] = [];
    for (let v of evaluations) {
      users.push(v.concernedUser.name);
    }
    return users;
  }
  truncateComment(comment: string): string {
    const maxLength = 15;
    if (!isNil(comment) && comment.length > maxLength) {
      return `${comment.substring(0, maxLength)}...`;
    }
    return comment;
  }
}
