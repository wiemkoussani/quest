import { BaseHttpService } from '../../utils/services/base-http.service';
import { Injectable } from '@angular/core';
import { DealCheckDto, DealFilter } from 'models-lib';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { PageRequest } from '../../utils/models/page-request';

@Injectable({
  providedIn: 'root',
})
export class DealService extends BaseHttpService {
  filter: BehaviorSubject<DealFilter | null> = new BehaviorSubject<DealFilter | null>(new DealFilter());

  constructor(private httpClient: HttpClient) {
    super('');
  }
  checkFollowOnInvestment(dealNameCheckDto: DealCheckDto): Observable<any> {
    const uri = `${this.baseResourceURI}/deals/check/follow-on-investment`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }

  public getDealSourceParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/source-type`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getSnapshotFilterParameters(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/deals/snapshot/filter`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }
  getDealTeamParmaters(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/deal-teams`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getDealTeamParametersByWorkflow(workflowId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams/${workflowId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getCompanyAndDealParameters(): Observable<any> {
    const uri = `${this.baseResourceURI}/parameters/companies-and-deals`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getRelatedDealParameter(dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/companies-and-deals-opportunities/deal-related/${dealId}`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public saveOverviewIcApproval(dealId: number, overviewIcApproval: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals-opportunities/ic-approval/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewIcApproval, options);
  }
  saveNewCompanyAndDeal(companyAndDeal): Observable<any> {
    const uri = `${this.baseResourceURI}/companies-and-deals-opportunities`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, companyAndDeal, options);
  }
  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any> {
    const uri = `${this.baseResourceURI}/deals-opportunities/check/name-existence`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }

  getRejectedDealOpportunityByRejectedCompany(companyId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deals-opportunities/rejected-deal/company/${companyId}`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  getAllDeals(page: PageRequest): Observable<any> {
    const uri = `${this.baseResourceURI}/deals-opportunities`;
    const options = { ...this.options };
    const params: any = {};

    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    if (page.pageSize !== null) {
      params.itemPerPage = page.pageSize;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getDealStatusHistory(dealId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/deals-opportunities/history/${dealId}`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
}
