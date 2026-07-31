import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Contact } from 'models-lib';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { PositionCalculationFilter } from '../models/positionCalculation-filter';

@Injectable({
  providedIn: 'root',
})
export class PositionService extends BaseHttpService {
  constructor(private http: HttpClient, public featureToggleService: FeatureToggleService) {
    super('');
  }

  isPositionActive(): boolean {
    return this.featureToggleService.isApplicable('POSTION_ACTIVE.YES');
  }

  getGlobalPosition(dealID): Observable<any> {
    let uri = `${this.baseResourceURI}/position/global/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getCashflowPositionById(cashflowId): Observable<any> {
    let uri = `${this.baseResourceURI}/position/cashflow/${cashflowId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  }

  getCashflowBeforePosition(cashflowData): Observable<any> {
    let uri = `${this.baseResourceURI}/position/cashflow/before`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, cashflowData, options);
  }

  getCashflowBeforeInstrumentPosition(cashflowData): Observable<any> {
    let uri = `${this.baseResourceURI}/position/instrument/cashflow/before`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, cashflowData, options);
  }

  calculatePositionByCashflow(cashflowData): Observable<any> {
    let uri = `${this.baseResourceURI}/position/calculation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, cashflowData, options);
  }

  recalculatePositionBasedOnFilter(positionCalculationFilter: PositionCalculationFilter): Observable<any> {
    let uri = `${this.baseResourceURI}/position/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, positionCalculationFilter, options);
  }
}
