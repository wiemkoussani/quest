import { Injectable } from '@angular/core';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ProjectTableConfig } from '../project-table-config';
import { HttpClient } from '@angular/common/http';
import { TranslateService } from '@ngx-translate/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ProjectFilter } from '../models/ProjectFilter';
import { Project } from '../models/Project';

@Injectable({
  providedIn: 'root',
})
export class ProjectService extends BaseHttpService {
  promoterId: number;
  filter: BehaviorSubject<ProjectFilter> = new BehaviorSubject<ProjectFilter>(new ProjectFilter());
  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }

  public getProjects(): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/projects/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getProjectsByPromoter(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/projects/promoter/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Project[]>(uri + id, options);
  }

  public loadProjectsPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/projects/page`;
    let currentFilter = this.filter.getValue();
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
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };

  public loadProjectsPageByPromoter = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/projects/page/promoter/${this.promoterId}`;

    let currentFilter = this.filter.getValue();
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
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };

  getProjectsTableColumns = () => {
    return ProjectTableConfig.getProjectsTableColumns(this.translate);
  };

  public getProjectParameters() {
    let uri = `${this.baseResourceURI}/parameters/project`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
}
