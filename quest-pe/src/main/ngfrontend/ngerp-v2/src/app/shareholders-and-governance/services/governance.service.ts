import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { noop } from 'jquery';

@Injectable({
  providedIn: 'root',
})
export class GovernanceService extends BaseHttpService {
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  constructor(private http: HttpClient) {
    super('');
  }

  getCompanyGovernanceCommittees(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + dealId, options);
  }
  getCompanyGovernanceCommitteesAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }
  getCompanyGovernanceCommitteesRuleRelated = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    options.withCredentials = true;
    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, {}, options);
  };

  getGovernanceCommittees(comapnyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/committee-members`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + comapnyId, options);
  }

  public removeGovernance(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.shareholdingId = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }
  // public getParameters(): Observable<any> {
  //   let uri = this.baseResourceURI + '/parameters/company';
  //   let options = { ...this.options };
  //   options.withCredentials = true;
  //   return this.http.get<Observable<any>>(uri, options);
  // }

  public getCommitteeMembersParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committee-members-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  saveCompanyGovernance(companyId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(`${uri + companyId}/company-governance/`, entity, options);
  }
  saveCompanyGovernanceWithLink(companyId: number, dealId: number, entity: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/committee-members/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(`${uri + companyId}/company-governance/${dealId}`, entity, options);
  }
}
