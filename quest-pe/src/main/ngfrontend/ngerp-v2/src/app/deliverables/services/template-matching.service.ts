import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { PageQuery } from '../models/PageQuery';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { TemplateInstanceMatching } from '../models/TemplateInstanceMatching';

@Injectable({
  providedIn: 'root',
})
export class TemplateMatchingService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getMatchingPage(requestedPage: PageQuery): Observable<any> {
    let uri = `${this.baseResourceURI}/matching`;
    let options = { ...this.options };
    let params: any = {};
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    options.params = params;
    return this.httpClient.get<any[]>(uri, options);
  }

  checkMatchingExistence(firstTemplateInstanceId: number, secondTemplateInstanceId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/matching/check/exist`;
    let options = { ...this.options };
    let params: any = {};
    params.firstTemplateInstanceId = firstTemplateInstanceId;
    params.secondTemplateInstanceId = secondTemplateInstanceId;
    options.params = params;
    return this.httpClient.get<any[]>(uri, options);
  }

  saveTemplateMatching(templateMatching: TemplateInstanceMatching): Observable<any> {
    let uri = `${this.baseResourceURI}/matching`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, templateMatching, options);
  }
}
