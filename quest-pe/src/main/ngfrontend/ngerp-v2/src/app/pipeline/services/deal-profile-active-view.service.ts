import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class DealProfileActiveViewService {
  private isOverviewActive$ = new BehaviorSubject<boolean>(false);

  constructor() {}

  setSubjectValue(value: boolean) {
    this.isOverviewActive$.next(value);
  }

  getSubjectValue(): boolean {
    return this.isOverviewActive$.getValue();
  }
}
