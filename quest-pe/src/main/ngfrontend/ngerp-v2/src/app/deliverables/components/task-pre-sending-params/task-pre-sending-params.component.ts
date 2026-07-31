import { Component, Input, OnInit } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';
import { SelectItemGroup } from 'primeng/api';
import { SearchableEntityEnum } from 'utils-lib';

@Component({
  selector: 'app-task-pre-sending-params',
  templateUrl: './task-pre-sending-params.component.html',
  styleUrls: ['./task-pre-sending-params.component.css'],
})
export class TaskPreSendingParamsComponent implements OnInit {
  @Input() task: any;
  submitted: boolean = false;
  constructor(public searchService: SearchService) {}

  ngOnInit() {}

  validCombination(sentToModel, includedModel): boolean {
    return (!isNil(sentToModel) && sentToModel.length != 0) || (!isNil(includedModel) && includedModel.length != 0);
  }

  clearIncludedUsersBeforeSending() {
    this.task.includedUsersBeforeSending = null;
  }
}
