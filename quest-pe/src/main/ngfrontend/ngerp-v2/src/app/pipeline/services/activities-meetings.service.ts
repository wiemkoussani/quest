import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Meeting } from '../models/meeting';

@Injectable({
  providedIn: 'root',
})
export class ActivitiesMeetingsService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getMeetings(dealId: number, categoryId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/deals/${dealId}/${categoryId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getMeetingsAtSpecificRevision(dealId: number, categoryId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/deals/${dealId}/${categoryId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getMeetingCategories(): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getActions(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/actions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }

  public getMeetingsParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies/meetings`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  public saveMeeting(dealId: number, meeting: Meeting): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/deals/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri + dealId, meeting, options);
  }
  public saveCompanyMeeting(companyId: number, meeting: Meeting): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri + companyId, meeting, options);
  }

  public deleteMeeting(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri + id, options);
  }

  public getActionParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies/actions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteAction(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/actions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri + id, options);
  }

  public getContactsSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getRelatedToSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies-contacts-tags-funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteActivity(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri + id, options);
  }

  public getCompanyMeetings(companyId: number, categoryId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/meetings/${companyId}/${categoryId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCompanyMeetingsAndActionsAndActivities(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(`${uri + companyId}/activities`, options);
  }
}
