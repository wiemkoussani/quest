import { Injectable } from '@angular/core';
import { PageQuery } from 'models-lib';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { isNil } from 'lodash';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';

@Injectable()
export class QTableValuationService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  filter: BehaviorSubject<any> = new BehaviorSubject<any>({});
  public getValuationsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/valuations`;
    let options = { ...this.options };
    options.withCredentials = true;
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
    return this.http.post<Observable<any>>(uri, this.filter.getValue(), options);
  };
}
