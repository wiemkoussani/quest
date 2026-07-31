import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { NotificationStatusEnum, AIUserDto } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TasksService } from 'src/app/tasks/services/tasks.service';

import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { Expense } from '../../models/Expense';
import { MissionRequest } from '../../models/MissionRequest';
import { MissionRequestService } from '../../services/mission-request.service';

@Component({
  selector: 'app-validator',
  templateUrl: './validator.component.html',
  styleUrls: ['./validator.component.css'],
})
export class ValidatorComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  missionReq: MissionRequest = new MissionRequest();
  submitted: boolean = false;
  validator: AIUserDto;
  expense: Expense = new Expense();
  constructor(
    public taskservice: TasksService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private missionRequestService: MissionRequestService,
  ) {}

  ngOnInit(): void {
    if (!isNil(this.data.request)) this.missionReq = this.data.request;
    else {
      this.expense = this.data.expense;
    }
  }
  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }
  save(validator, validForm: boolean) {
    if (validForm == true) {
      this.missionReq.id = +localStorage.getItem('idMission');
      this.missionRequestService.submit(this.missionReq.id, validator).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Validator is defined!",',
          'Success',
        );
        this.closeEvent.emit();
        this.dataChangeEvent.emit(res);
      });
      localStorage.removeItem('idMission');
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
