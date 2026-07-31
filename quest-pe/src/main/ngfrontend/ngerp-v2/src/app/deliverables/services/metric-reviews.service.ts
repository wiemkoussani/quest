import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { PageQuery } from '../models/PageQuery';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class MetricReviewsService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getReviewPage(requestedPage: PageQuery, id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-reviews/${id}/page`;
    let options = { ...this.options };
    let params: any = {};
    params.page = requestedPage.pageNumber;
    params.itemsPerPage = requestedPage.pageSize;
    options.params = params;
    return this.httpClient.get<any[]>(uri, options);
  }

  public addNewReview(id: any, review): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-reviews/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, review, options);
  }

  public updateReview(reviewId: number, review): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-reviews/${reviewId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.patch<Observable<any>>(uri, review, options);
  }

  public deleteReview(id: any): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-reviews/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getReviewById(reviewId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics-reviews/${reviewId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
