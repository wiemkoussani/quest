import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';
import { GrantOrderComponent } from '../grant-order/grant-order.component';
import { LARGE } from 'utils-lib';
import { GrantManagementService } from '../../services/grant-management.service';

@Component({
  selector: 'app-grant-second-slice',
  templateUrl: './grant-second-slice.component.html',
  styleUrls: ['./grant-second-slice.component.css'],
})
export class GrantSecondSliceComponent implements OnInit {
  @Input() data: any;

  @Output() closeEvent = new EventEmitter();
  @Output() data2 = new EventEmitter();

  @ViewChild('component', { read: ViewContainerRef, static: true }) component: ViewContainerRef;
  tabConfigMap: Map<number, any> = new Map<number, any>();

  secondSliceData: any;
  initDateList: string[];
  finishDateList: string[];
  secondRequestDateList: string[];
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private datePipe: DatePipe,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getUnlockRequests(this.data.id);
  }
  getUnlockRequests(id: number) {
    this.grantManagementService.getUnlockRequests(id).subscribe((res) => {
      this.secondSliceData = res;
      this.data2.emit(this.secondSliceData);
      this.formatDates();
    });
  }
  onTabChange(tab: number) {
    this.tabConfigMap.get(tab).injectionHandler();
  }
  show(component) {
    this.windowService.setViewContainer(this.component);
    switch (component) {
      case 'generation': {
        this.windowService.openWindow(
          GrantOrderComponent,
          this.secondSliceData,
          this.windowConfigService.createConfig(LARGE, 'Grant order generation'),
        );
        break;
      }

      default: {
        break;
      }
    }
  }

  formatDates() {
    let initTimestamps = this.data.firstRequestInitiationDays;
    this.initDateList = initTimestamps.map((timestamp) => this.datePipe.transform(timestamp, 'dd/MM/yyyy'));

    let finishTimestamps = this.data.finishDays;
    this.finishDateList = finishTimestamps.map((timestamp) => this.datePipe.transform(timestamp, 'dd/MM/yyyy'));

    let secondRequestTimestamps = this.data.secondRequestInitiationDays;
    this.secondRequestDateList = secondRequestTimestamps.map((timestamp) =>
      this.datePipe.transform(timestamp, 'dd/MM/yyyy'),
    );
  }
}
