import { Injectable } from '@angular/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { MissionRequest } from '../models/MissionRequest';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TableConfig } from '../../user-management/user-management.config';
import { TranslateService } from '@ngx-translate/core';
import { ReservationConfig } from '../table-config/reservation.config';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { LoanFilter } from '../../loans/models/loan-filter';
import { TransportReservationFilter } from '../models/TransportReservationFilter';

@Injectable()
export class MissionTransportReservationRequestsService extends BaseHttpService {
  filter: BehaviorSubject<TransportReservationFilter> = new BehaviorSubject<TransportReservationFilter>(
    new TransportReservationFilter(),
  );

  constructor(private http: HttpClient, private translateService: TranslateService) {
    super('');
  }

  getMissionTransportReservationRequestsTableColumns = () => {
    return ReservationConfig.getMissionTransportReservationRequestsTableColumns(this.translateService);
  };

  loadTransportReservationPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-transport-reservation-requests/page`;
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

  public saveTransportReservation(transportReservation, missionRequestId): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-transport-reservation-requests/${missionRequestId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<MissionRequest>>(uri, transportReservation, options);
  }

  getTransportReservationsByRequest = (missionReq): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-transport-reservation-requests/missions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, missionReq, options);
  };

  public deleteTransportReservation = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-transport-reservation-requests/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  };

  public updateTransportReservation(transportReservation) {
    let uri = `${this.baseResourceURI}/mission-transport-reservation-requests`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, transportReservation, options);
  }
}
