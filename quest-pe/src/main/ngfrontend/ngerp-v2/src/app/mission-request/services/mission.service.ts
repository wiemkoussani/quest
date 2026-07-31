import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableConfig } from '../missionRequest.config';
import { Expense } from '../models/Expense';
import { Mission } from '../models/Mission';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable()
export class MissionService extends BaseHttpService {
  private missionSubject = new BehaviorSubject<any>(null);
  constructor(
    private http: HttpClient,
    private translate: TranslateService,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }
  getMissionTableColumns = () => {
    let tableColumns = TableConfig.getMissionTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.MISSION,
      tableColumns,
    );
  };
  loadMission = (requestedPage: PageQuery): Observable<any> => {
    let options = { ...this.options };
    let params: any = {};
    params.page = requestedPage.pageNumber;
    params.itemPerPage = requestedPage.pageSize;
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    console.log(params.page);

    let uri = `${this.baseResourceURI}/missions`;
    console.log(this.http.get(uri));
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  };
  public removeMission = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/missions/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public save(mission): Observable<any> {
    let uri = `${this.baseResourceURI}/missions`;
    let options = { ...this.options };
    options.withCredentials = true;
    console.log(mission);
    return this.http.post<Observable<Mission>>(uri, mission, options);
  }
  public getMissionById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/missions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<Mission>>(uri + id, options);
  }
  public submit(idMission, validator) {
    let uri = `${this.baseResourceURI}/missions/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(`${uri + idMission}/submit`, validator, options);
  }
  public saveTransportReservation(reservation, id): Observable<any> {
    let uri = `${this.baseResourceURI}/reservations/transports/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Mission>>(uri + id, reservation, options);
  }
  public saveExpenses(expenses, id): Observable<any> {
    let uri = `${this.baseResourceURI}/expenses/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Mission>>(uri + id, expenses, options);
  }
  public saveOtherReservation(reservation, id): Observable<any> {
    let uri = `${this.baseResourceURI}/reservations/others/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Mission>>(uri + id, reservation, options);
  }
  public deleteTransportReservation = (ids: number[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/reservations/transports`;
    let options = { ...this.options };
    options.withCredentials = true;
    // Construct the URL with query parameters.
    const queryParams = ids.map((id) => `ids=${id}`).join('&');
    uri += `?${queryParams}`;
    return this.http.delete(uri, options);
  };

  public deleteOtherReservation = (ids: number[]): Observable<any> => {
    let uri = `${this.baseResourceURI}/reservation/others`;
    let options = { ...this.options };
    options.withCredentials = true;
    // Construct the URL with query parameters.
    const queryParams = ids.map((id) => `ids=${id}`).join('&');
    uri += `?${queryParams}`;
    return this.http.delete(uri, options);
  };
  public saveExpense(expense, id): Observable<any> {
    let uri = `${this.baseResourceURI}/expenses` + `/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Expense>>(uri + id, expense, options);
  }
  public validExpense(status, id): Observable<any> {
    let uri = `${this.baseResourceURI}/expenses/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Expense>>(`${uri + id}/validate`, status, options);
  }
  public deleteExpense = (id): Observable<any> => {
    let uri = `${this.baseResourceURI}/expenses/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public getExpenseByMissionId = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/expenses/missions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };
  public getGroupedExpenseByMissionId = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/expenses/missions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(`${uri + id}/grouped`, options);
  };
  public saveWork(work, id): Observable<any> {
    let uri = `${this.baseResourceURI}/works/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Expense>>(uri + id, work, options);
  }
  public getWorkList(start: string, end: string, id): Observable<any> {
    let uri = `${this.baseResourceURI}/works/missions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (start != null) {
      params.startDate = start;
    }
    if (end != null) {
      params.endDate = end;
    }
    options.params = params;
    return this.http.get<any>(uri + id, options);
  }
  public deleteWork = (id): Observable<any> => {
    let uri = `${this.baseResourceURI}/works/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public updateFeedback(idMission, feedback): Observable<any> {
    let uri = `${this.baseResourceURI}/missions/${idMission}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Mission>>(`${uri}/feedback`, feedback, options);
  }
  getMissionSubjectById(id: number) {
    // Simulate API call and data retrieval
    const fakeMissionData = { id, name: 'Mission Name' };
    this.missionSubject.next(fakeMissionData);
  }

  /////////////////////////// Mission ADVANCES
  public saveAdvance(expenses, id, send: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-advances/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Mission>>(`${uri + id}/${send}`, expenses, options);
  }

  public deleteAdvance = (id): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-advances/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public approveOrRejectAdvances = (ids, approve: boolean): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-advances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(`${uri}/response/${approve}`, ids, options);
  };
  public deleteAdvancesList = (ids): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-advances`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, ids, options);
  };
  printMissionDocument(id): Observable<any> {
    let uri = `${this.baseResourceURI}/missions/documents`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.get(`${uri}/${id}`, options);
  }
  printMissionExpensesDocument(id): Observable<any> {
    let uri = `${this.baseResourceURI}/missions/expenses/document`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.get(`${uri}/${id}`, options);
  }
  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.http.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }
}
