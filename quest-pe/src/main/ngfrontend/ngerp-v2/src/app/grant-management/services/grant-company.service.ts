import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, noop } from 'rxjs';
import { ProjectFilter } from '../models/ProjectFilter';
import { CompanyFilter } from '../models/CompanyFilter';
import { TranslateService } from '@ngx-translate/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Company } from 'src/app/investors/models/Company';
import { isNil } from 'lodash';
import { PageQuery } from 'models-lib';
import { ProjectTableConfig } from '../project-table-config';
import { GrantCompanyTableConfig } from '../grant-company-table.config';

@Injectable({
  providedIn: 'root',
})
export class GrantCompanyService extends BaseHttpService {
  promoterId: number;
  filter: BehaviorSubject<CompanyFilter> = new BehaviorSubject<CompanyFilter>(new CompanyFilter());
  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }

  public getGrantCompanies(): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getGrantCompaiesByPromoter(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/companies/promoter/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Company[]>(uri + id, options);
  }

  public loadCompaniesPage = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/companies/page`;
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

  public loadCompaniesPageByPromoter = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/grant/companies/page/promoter/${this.promoterId}`;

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

  getGrantCompanyTableColumns = () => {
    return GrantCompanyTableConfig.getGrantCompaniesTableColumns(this.translate);
  };
}
