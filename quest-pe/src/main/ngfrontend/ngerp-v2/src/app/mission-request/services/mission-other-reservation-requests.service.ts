import { Injectable } from '@angular/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { MissionRequest } from '../models/MissionRequest';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ReservationConfig } from '../table-config/reservation.config';
import { TranslateService } from '@ngx-translate/core';
import { TransportReservationFilter } from '../models/TransportReservationFilter';
import { OtherReservationFilter } from '../models/OtherReservationFilter';

@Injectable()
export class MissionOtherReservationRequestsService extends BaseHttpService {
  filter: BehaviorSubject<OtherReservationFilter> = new BehaviorSubject<OtherReservationFilter>(
    new OtherReservationFilter(),
  );

  constructor(private http: HttpClient, private translateService: TranslateService) {
    super('');
  }

  getMissionOtherReservationRequestsTableColumns = () => {
    return ReservationConfig.getMissionOtherReservationRequestsTableColumns(this.translateService);
  };
  loadOtherReservationPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-other-reservation-requests/page`;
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

  public saveOtherReservation(otherReservation, missionRequestId): Observable<any> {
    let uri = `${this.baseResourceURI}/mission-other-reservation-requests/${missionRequestId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<MissionRequest>>(uri, otherReservation, options);
  }

  getOtherReservationsByRequest = (id): any => {
    let uri = `${this.baseResourceURI}/mission-other-reservation-requests`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };

  public deleteOtherReservation = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/mission-other-reservation-requests/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  };

  public updateOtherReservation(otherReservation) {
    let uri = `${this.baseResourceURI}/mission-other-reservation-requests`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, otherReservation, options);
  }
}
