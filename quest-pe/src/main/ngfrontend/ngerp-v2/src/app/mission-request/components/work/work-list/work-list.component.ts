import { Component, EventEmitter, OnInit, Output, ViewChild } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Table } from 'primeng/table';
import { SMALL } from 'utils-lib';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { EventService } from 'src/app/crm-activity/services/event.service';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { isNil } from 'lodash';
import { AddWorkComponent } from '../add-work/add-work.component';

@Component({
  selector: 'app-work-list',
  templateUrl: './work-list.component.html',
  styleUrls: ['./work-list.component.css'],
})
export class WorkListComponent implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  workList: any[] = [];
  data: any;
  work: any;
  filterWord: string;
  @Output() dataChangeEvent = new EventEmitter();
  constructor(
    private missionService: MissionService,
    private moduleLoadService?: ModuleLoadService,
    private activityService?: ActivityService,
    private eventService?: EventService,
    private windowConfigService?: WindowConfigService,
    private windowService?: WindowService,
    private translateService?: TranslateService,
    private globalMessageService?: GlobalMessageService,
    private confirmationDialogService?: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.missionService.getWorkList(this.data.start, this.data.end, this.data.mission.id).subscribe((res) => {
      this.workList = res;
      res.map((w) => {});
    });
  }
  remove(work) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this task ?').subscribe(() => {
      this.missionService.deleteWork(work.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Task deleted",',
          'Success',
        );
        this.dataChangeEvent.emit(res);
      });
      this.workList.splice(this.workList.indexOf(work), 1);
    });
  }
  edit(work) {
    let window: any;
    const data = {
      work,
      mission: this.data,
    };

    this.windowService
      .openWindow(AddWorkComponent, data, this.windowConfigService.createConfig(SMALL, work.label))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.dataChangeEvent.emit(res);
          this.refresh(res);
          window.close();
        });
      });
  }

  refresh(other?) {
    let index = this.workList.findIndex((c) => c.id == other.id);
    this.workList[index] = other;
  }
  add() {
    let window: any;
    const data = {
      mission: this.data.mission,
    };
    this.windowService
      .openWindowDeprecated(AddWorkComponent, data, this.windowConfigService.createConfig(SMALL, ''))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.dataChangeEvent.emit(res);
          this.workList.push(res);
          window.close();
        });
      });
  }
  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.workList;
      this.table.totalRecords = this.workList.length;
    }
  }
}
