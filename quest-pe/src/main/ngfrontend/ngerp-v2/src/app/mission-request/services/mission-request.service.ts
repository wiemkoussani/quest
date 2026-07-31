import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { noop, Observable } from 'rxjs';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableConfig } from '../missionRequest.config';
import { MissionRequest } from '../models/MissionRequest';
import { OtherReservation } from '../models/OtherReservation';
import { TransportReservation } from '../models/TransportReservation';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable()
export class MissionRequestService extends BaseHttpService {
  transportReservation: TransportReservation;
  otherReservation: OtherReservation;

  constructor(
    private http: HttpClient,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private featureToggleService: FeatureToggleService,
    private translate: TranslateService,
  ) {
    super('');
  }
  getTransportReservation() {
    return this.transportReservation;
  }
  getMissionRequestTableColumns = () => {
    let tableColumns = TableConfig.getMissionRequestTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.MISSIONREQUEST,
      tableColumns,
    );
  };
  getTransportReservationTableColumns = () => {
    return TableConfig.getTransportReservationTableColumns();
  };
  getOtherReservationTableColumns = () => {
    return TableConfig.getOtherReservationTableColumns();
  };
  loadMissions = (requestedPage: PageQuery): Observable<any> => {
    let options = { ...this.options };
    let params: any = {};
    params.page = requestedPage.pageNumber;
    params.itemPerPage = requestedPage.pageSize;
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    let uri = `${this.baseResourceURI}/mission-requests`;
    options.params = params;
    options.withCredentials = true;
    this.http.get(uri, options).subscribe((data) => {});

    return this.http.get(uri, options);
  };
  public removeRequest = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-requests/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public save(missionReq): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-requests`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<MissionRequest>>(uri, missionReq, options);
  }

  public getRequestById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-requests/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<MissionRequest>>(uri + id, options);
  }
  getCountries() {
    let uri = `${this.baseResourceURI}/countries`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, options);
  }
  public getCurrencies(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/currencies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public submit(requestId, validator) {
    let uri = `${this.baseResourceURI}/mission-requests/tasks/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(`${uri + requestId}/submit`, validator, options);
  }
  public submitExpense(id, validator) {
    let uri = `${this.baseResourceURI}/mission-requests/expense-tasks/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri + id, validator, options);
  }

  removeRequestTask(id: number) {
    let uri = `${this.baseResourceURI}/mission-requests/tasks/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
}
