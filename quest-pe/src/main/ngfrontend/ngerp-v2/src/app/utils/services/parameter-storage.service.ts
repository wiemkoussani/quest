import { Injectable } from '@angular/core';
import { DealService } from 'src/app/deal/services/deal.service';
import { ParametersService } from './parameters.service';
import { Observable, of, Subject } from 'rxjs';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class ParameterStorageService extends BaseHttpService {
  /**
   * remove undefined access to deal filter parameters by accessing the res of the subject
   */
  dealFilterParameters$ = new Subject();
  dealFilterParameters: any;
  contactFilterParameters: any;
  companySummaryParameters: any;
  fundRaisingsParameters: any;
  periodsParameters: any;
  edmCategories: any;
  companyParameters: any;
  dealOverviewParameters: any;
  private lastUpdateDate: Date = new Date();

  constructor(
    private httpClient: HttpClient,
    private dealService: DealService,
    private parametersService: ParametersService,
  ) {
    super('');
  }

  refreshDealFilterParameters() {
    this.getDealFilterParameters().subscribe((res) => {
      this.dealFilterParameters = res;
      this.dealFilterParameters$.next(res);
    });
    this.getContactFilterParameters().subscribe((res) => {
      this.contactFilterParameters = res;
    });
    this.getCompanySummaryParameters().subscribe((res) => {
      this.companySummaryParameters = res;
    });
    this.getFundRaisingsParameters().subscribe((res) => {
      this.fundRaisingsParameters = res;
    });
    this.getPeriodsParameters().subscribe((res) => {
      this.periodsParameters = res;
    });
    this.getEdmCategories().subscribe((res) => {
      this.edmCategories = res;
    });
    this.getCompanyParameters().subscribe((res) => {
      this.companyParameters = res;
    });
    this.getDealOverviewParameters().subscribe((res) => {
      this.dealOverviewParameters = res;
    });
  }

  checkForUpdates() {
    this.parametersService.checkForUpdates(this.lastUpdateDate).subscribe((res: boolean) => {
      if (res) {
        this.updateParameters();
      }
    });
  }

  updateParameters() {
    this.refreshDealFilterParameters();
    this.lastUpdateDate = new Date();
  }

  private getDealFilterParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/filter`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }
  private getContactFilterParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/contacts/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
  private getCompanySummaryParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/companies/summary`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  public getFundRaisingsParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-raisings`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  private getPeriodsParameters(): Observable<any> {
    let url = `${this.baseResourceURI}/parameters/periods`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }
  private getEdmCategories(): Observable<any> {
    let uri = `${this.baseResourceURI}/edm/categories`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  private getCompanyParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/company`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  private getDealOverviewParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-overview`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
