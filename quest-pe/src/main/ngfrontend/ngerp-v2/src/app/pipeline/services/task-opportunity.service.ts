import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { PageQuery } from 'models-lib';
import { noop, Observable } from 'rxjs';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class TaskOpportunityService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  public loadFundRaisingActivitiesPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/tasks-opportunities`;

    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    // !isNil(requestedPage.searchTerm)? params.searchTerm = requestedPage.searchTerm : noop();
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  };
}
