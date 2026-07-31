import { Injectable } from '@angular/core';
import { Observable, from } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { FundMeeting } from '../models/fund-meeting';
@Injectable({
  providedIn: 'root',
})
export class FundMeetingService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getMeetingTypes(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/meeting-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveFundMeeting(fundMeeting: FundMeeting): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-meetings`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<FundMeeting>>(uri, fundMeeting, options);
  }

  public getFundMeetingByFundIdPage(page: number, itemPerPage: number, id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-meetings/funds/`;
    let options = { ...this.options };
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;

    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }
  public getFundMeetingByFundIdPageAtSpecificRevision(
    page: number,
    itemPerPage: number,
    id: number,
    revisionId,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-meetings/funds/`;
    let options = { ...this.options };
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;

    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/revision/${revisionId}`, options);
  }

  public removeFundMeeting(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-meetings/`;
    let options = { ...this.options };
    return this.http.delete<Observable<any>>(uri + id, options);
  }
}
