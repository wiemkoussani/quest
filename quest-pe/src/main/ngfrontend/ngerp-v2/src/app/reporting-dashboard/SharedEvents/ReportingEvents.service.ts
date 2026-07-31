import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { Filter } from '../models/Filter';
import {
  DEAL_TEMPLATES,
  INVESTEMENT_TEMPLATES,
  INVESTOR_TEMPLATES,
  FUND_RAISING_TEMPLATES,
  ESG_TEMPLATES,
  VARIOUS_TEMPLATES,
} from '../store/Charttemplates';

@Injectable({
  providedIn: 'root',
})
export class ReportingEventsService {
  choosedDashboard: BehaviorSubject<number> = new BehaviorSubject<number>(0);
  dataUpdated: Subject<any> = new Subject<any>();
  dashboardResized: Subject<any> = new Subject<any>();
  gridNumber = 0;
  updateTemplateNumber: Subject<number> = new Subject<number>();
  updatePageNumber: Subject<number> = new Subject<number>();
  onClearAll: Subject<any> = new Subject<any>();

  constructor() {}

  incrementDashboardNumber() {
    this.gridNumber = this.gridNumber + 4;
  }

  decrementDashboardNumber() {
    this.gridNumber = this.gridNumber - 4;
    this.updatePageNumber.next(4);
  }
}
