import { Component, EventEmitter, Input, OnInit, Output, ViewChild, ViewContainerRef } from '@angular/core';
import { DatePipe } from '@angular/common';
import { GrantManagementService } from '../../services/grant-management.service';

@Component({
  selector: 'app-grant-first-slice',
  templateUrl: './grant-first-slice.component.html',
  styleUrls: ['./grant-first-slice.component.css'],
})
export class GrantFirstSliceComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() data2 = new EventEmitter();
  @ViewChild('component', { read: ViewContainerRef, static: true }) component: ViewContainerRef;

  firstSliceData: any;
  initDateList: string[];
  finishDateList: string[];
  secondRequestDateList: string[];
  tabConfigMap: Map<number, any> = new Map<number, any>();

  constructor(private datePipe: DatePipe, private grantManagementService: GrantManagementService) {}

  ngOnInit(): void {
    this.getUnlockRequests(this.data.id);
  }
  getUnlockRequests(id: number) {
    this.grantManagementService.getUnlockRequests(id).subscribe((res) => {
      this.firstSliceData = res;
      console.log('from grant list component');
      console.log(this.firstSliceData);
      this.data2.emit(this.firstSliceData);
      this.formatDates();
    });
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
