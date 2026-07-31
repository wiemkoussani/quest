import { Injectable } from '@angular/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { MissionRequest } from '../models/MissionRequest';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { ReservationConfig } from '../table-config/reservation.config';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { BudgetConfig } from '../table-config/budget.config';
import { MissionBudgetFilter } from '../models/MissionBudgetFilter';

@Injectable()
export class MissionRequestBudgetsService extends BaseHttpService {
  filter: BehaviorSubject<MissionBudgetFilter> = new BehaviorSubject<MissionBudgetFilter>(new MissionBudgetFilter());

  constructor(private http: HttpClient, private translateService: TranslateService) {
    super('');
  }

  getBudgetListTableColumns = () => {
    return BudgetConfig.getBudgetListTableColumns(this.translateService);
  };

  loadBudgetListPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-request-budgets/page`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;

    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  public saveBudget(missionRequestId, budget): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-request-budgets/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<MissionRequest>>(uri + missionRequestId, budget, options);
  }
  public deleteBudget = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-request-budgets/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  };
}
