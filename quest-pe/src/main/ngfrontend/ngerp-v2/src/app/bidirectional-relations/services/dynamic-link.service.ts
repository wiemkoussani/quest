import { Injectable } from '@angular/core';
import { DynamicLinkDto } from '../models/DynamicLinkDto';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { PageQuery } from 'models-lib';
import { BehaviorSubject, Observable } from 'rxjs';
import { DynamicLinkFilter } from '../models/DynamicLinkFilter';

@Injectable({
  providedIn: 'root',
})
export class DynamicLinkService extends BaseHttpService {
  filter: BehaviorSubject<DynamicLinkFilter | null> = new BehaviorSubject<DynamicLinkFilter | null>(
    new DynamicLinkFilter(),
  );
  private uri = `${this.baseResourceURI}/dynamic-links`;
  userId = 0;

  constructor(private httpClient: HttpClient) {
    super('');
  }
  updateDynamicLink(dynamicLink: DynamicLinkDto) {
    let uri = this.uri;
    return this.httpClient.put(uri, dynamicLink);
  }

  updateUserDynamicLink(dynamicLink: DynamicLinkDto) {
    let uri = `${this.uri}/user`;
    return this.httpClient.put(uri, dynamicLink);
  }

  updateUserId(userId: number) {
    this.userId = userId;
  }

  getUserDynamicLink = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    let options = { ...this.options };
    options.params = params;
    return this.httpClient.post<any>(`${this.uri}/user/${this.userId}`, currentFilter, options);
  };

  public getDynamicLinksParameters() {
    let uri = `${this.uri}/parameters/types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
}
