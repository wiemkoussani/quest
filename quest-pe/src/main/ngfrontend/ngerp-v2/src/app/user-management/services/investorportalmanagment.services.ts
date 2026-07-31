import { Injectable } from '@angular/core';
import { noop, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Investor } from '../models/investor';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { TableConfig } from '../user-management.config';
import { TranslateService } from '@ngx-translate/core';
import { InvestorTableConfig } from '../investor-management.config';

@Injectable()
export class InvestorporatlmanagmentService extends BaseHttpService {
  constructor(private http: HttpClient, private translateService: TranslateService) {
    super('');
  }

  public getInvestorUsers(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  loadInvestorPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/page`;
    let options = { ...this.options };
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

    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  public getInvestorUserById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) params.id = id;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public postInvestorUser(investor: Investor): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, investor, options);
  }

  public deleteInvestorUser(id: number): Observable<{}> {
    let uri = `${this.baseResourceURI}/users/inv-portal/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  }
  public getFoundInvestors(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-investors-names`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri}?` + `word=${word}`, options);
  }

  public emailValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/inv-portal/validate-mail`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }
  public putlockInvestor(investor: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/lock`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, investor, options);
  }

  public sendNewCredentials(investor: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/credentials`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, investor, options);
  }

  public investorPortalUsernameValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/users/inv-portal/check/name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  getInvestorsTableColumns = () => {
    return InvestorTableConfig.getUsersTableColumns(this.translateService);
  };
}
