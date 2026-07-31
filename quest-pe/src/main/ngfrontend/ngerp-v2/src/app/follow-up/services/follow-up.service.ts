import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { PageQuery } from 'models-lib';
import { ResultWrapper } from 'src/app/utils/models/result-wrapper.model';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { FollowUp } from '../models/follow-up';

@Injectable({
  providedIn: 'root',
})
export class FollowUpService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public saveFollowUp(followUp: FollowUp) {
    let uri = `${this.baseResourceURI}/follow-up`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<FollowUp>>(uri, followUp, options);
  }

  public loadFollowUp = (
    pageRequested: PageQuery,
    relatedToId: number = null,
    activityId: number = null,
  ): Observable<any> => {
    let uri = `${this.baseResourceURI}/follow-up/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;
    params.order = 'DESC';
    if (relatedToId != null) {
      params.relatedToId = relatedToId;
    }
    if (activityId != null) {
      params.activityId = activityId;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<ResultWrapper<any>>(uri, options);
  };

  public removeFollowUp(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/follow-up/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  }
}
