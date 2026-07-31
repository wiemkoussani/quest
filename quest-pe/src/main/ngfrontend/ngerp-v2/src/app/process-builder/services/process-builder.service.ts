import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { noop, Observable } from 'rxjs';
import { ProcessDefinition } from '../models/process-definition';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class ProcessBuilderService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public saveProcessDefinition(processDefinition: ProcessDefinition): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, processDefinition, options);
  }

  public updateProcessDefinition(processDefinition: ProcessDefinition): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, processDefinition, options);
  }

  public removeProcessDefinition(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri, options);
  }

  public loadProcessDefinition = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/process/definitions/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    options.params = params;
    return this.http.get<any>(uri, options);
  };

  public getProcessDefinitionById(processDefinitionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/process/definitions/${processDefinitionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
}
