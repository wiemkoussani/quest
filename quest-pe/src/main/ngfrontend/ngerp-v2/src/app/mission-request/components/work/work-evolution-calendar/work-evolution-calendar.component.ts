import { Component, EventEmitter, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { CalendarComponent } from 'src/app/calendar/components/calendar/calendar.component';
import { SMALL } from 'utils-lib';
import { Mission } from 'src/app/mission-request/models/Mission';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { WindowConfigService, WindowService, ConfirmationDialogService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AddWorkComponent } from '../add-work/add-work.component';
import { WorkListComponent } from '../work-list/work-list.component';
import { isNil } from 'lodash';


import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Table } from 'primeng/table';

import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-work-evolution-calendar',
  templateUrl: './work-evolution-calendar.component.html',
  styleUrls: ['./work-evolution-calendar.component.css'],
})
export class WorkEvolutionCalendarComponent implements OnInit {
  @ViewChild('MissionCalendar', { read: ViewContainerRef })
  missionCalendarContainer: ViewContainerRef;
  @ViewChild('WorkList', { read: ViewContainerRef })
  workListContainer: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  data: any;
  mission: Mission;
  idCurrentUser: number;
  allowEdit: boolean = false;
  workList: any[] = [];
  @ViewChild('dt', { static: true }) table: Table;
  filterWord: string;
  constructor(
    private missionService: MissionService,
    private moduleLoadService?: ModuleLoadService,
    private windowConfigService?: WindowConfigService,
    private windowService?: WindowService,
    private confirmationDialogService?: ConfirmationDialogService,
    private globalMessageService?: GlobalMessageService,
    private notificationService?: NotificationService,
  ) {}

  ngOnInit(): void {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
    this.loadCalendarComponent();
    this.getTasksList();
    this.loadWORKlIST();
  }

  refreshComponent() {
    this.loadCalendarComponent();
  }

  private loadCalendarComponent() {
    this.moduleLoadService.loadModule(CalendarComponent).then(() => {
      const calendarFactory = this.moduleLoadService.cfr.resolveComponentFactory(CalendarComponent);
      const calendarComponent = calendarFactory.create(this.missionCalendarContainer.parentInjector);
      calendarComponent.instance.missionRelated = true;
      calendarComponent.instance.data = { ...this.data };
      this.missionCalendarContainer.clear(); // Clear any existing components
      this.missionCalendarContainer.insert(calendarComponent.hostView);
    });
  }
  private loadWORKlIST() {
    var start = '1483228800000';
    var end = '2215036800000';
    const data = {
      start,
      end,
      mission: this.data,
    };
    this.moduleLoadService.loadModule(WorkListComponent).then(() => {
      const workListFactory = this.moduleLoadService.cfr.resolveComponentFactory(WorkListComponent);
      const workListComponent = workListFactory.create(this.workListContainer.parentInjector);
      //calendarComponent.instance.missionRelated = true;
      workListComponent.instance.data = { ...data };
      this.missionCalendarContainer.clear(); // Clear any existing components
      this.missionCalendarContainer.insert(workListComponent.hostView);
    });
  }
  add() {
    let window: any;
    const data = {
      mission: this.data,
    };
    this.windowService
      .openWindowDeprecated(AddWorkComponent, data, this.windowConfigService.createConfig(SMALL, 'Add Task'))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.refreshComponent();
          this.getTasksList();
        });
      });
  }
  toList() {
    var start = '1483228800000';
    var end = '2215036800000';
    let window: any;
    const data = {
      start,
      end,
      mission: this.data,
    };
    this.windowService
      .openWindowDeprecated(WorkListComponent, data, this.windowConfigService.createConfig(SMALL, ''))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          this.refreshComponent();
        });
      });
  }

  onTabChange(event) {
    switch (event.index) {
      case 0: {
        this.loadCalendarComponent();
        break;
      }
      case 1: {
        //this.loadWORKlIST();
        break;
      }
      default: {
        break;
      }
    }
  }
  //////////////////////////////////////////////////////////////////
  getTasksList() {
    var start = '1483228800000';
    var end = '2215036800000';
    const data = {
      start,
      end,
      mission: this.data,
    };
    this.missionService.getWorkList(data.start, data.end, data.mission.id).subscribe((res) => {
      this.workList = res;
      this.workList.sort((a, b) => b.startDate - a.startDate);
      res.map((w) => {
        //console.log(w.id);
      });
    });
  }
  remove(work) {
    //console.log(work.id);
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this work ?').subscribe(() => {
      this.missionService.deleteWork(work.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Work deleted",',
          'Success',
        );
        //this.dataChangeEvent.emit(res);
      });
      this.workList.splice(this.workList.indexOf(work), 1);
      this.refreshComponent();
    });
  }
  edit(work) {
    let window: any;
    const data = {
      work,
      mission: this.data,
      readOnly: !this.allowEdit,
    };

    this.windowService
      .openWindow(AddWorkComponent, data, this.windowConfigService.createConfig(SMALL, work.label))
      .then((instance) => {
        window = instance;
        window.onDataChange.subscribe((res) => {
          //console.log(res);
          //this.dataChangeEvent.emit(res);
          this.refresh(res);
          this.refreshComponent();
          window.close();
        });
      });
  }

  refresh(other?) {
    let index = this.workList.findIndex((c) => c.id == other.id);
    this.workList[index] = other;
  }
  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.workList;
      this.table.totalRecords = this.workList.length;
    }
  }
}
