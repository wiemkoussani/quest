import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { CashInOut } from '../models/overview/cash-in-out';
import { CompanyProfile } from '../models/overview/company-profile';
import { CompanySize } from '../models/overview/company-size';
import { DealInfo } from '../models/overview/deal-info';
import { MainInformations } from '../models/overview/main-informations';
import { Multiples } from '../models/overview/multiples';
import { OverviewIcApprovalDto } from '../models/overview/overview-ic-approval';
import { OverviewMainterms } from 'models-lib';

@Injectable({
  providedIn: 'root',
})
export class OverviewService extends BaseHttpService {
  fieldsSubsets: any = ['ALL_FIELDS', 'DEAL_MAIN_TERMS', 'COMPANY_MAIN_TERMS', 'DEAL_MAIN_INFORMATION'];
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getFieldsSubsets() {
    return this.fieldsSubsets;
  }
  public saveOverviewCompanyProfile(dealId: number, companyProfile: CompanyProfile): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/company-profile/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, companyProfile, options);
  }

  public saveCompanySize(dealId: number, companySize: CompanySize): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/company-size/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, companySize, options);
  }

  public saveDealInfo(companyId: number, dealId: number, dealInfo: DealInfo): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/deal-information/${companyId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealInfo, options);
  }

  public saveOverviewMainTerms(
    companyId: number,
    dealId: number,
    overviewMainTerms: OverviewMainterms,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/main-terms/${companyId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewMainTerms, options);
  }

  public saveOverviewIcApproval(dealId: number, overviewIcApproval: OverviewIcApprovalDto): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/ic-approval/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewIcApproval, options);
  }

  public saveOverviewMultiples(dealId: number, overviewMultiples: Multiples): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/multiples/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewMultiples, options);
  }

  public saveOverviewMainInformation(dealId: number, overviewMainInformations: MainInformations): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/main-information/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewMainInformations, options);
  }

  public saveOverviewCashIn(dealId: number, overviewcashin: CashInOut): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/cash-in/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewcashin, options);
  }

  public saveoverviewMainTerms(companyId, dealId: number, overviewMainTerms: OverviewMainterms): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/main-terms/${companyId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewMainTerms, options);
  }

  public saveoverviewCustomFields(dealId: number, overviewCustomFields: any): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/custom-fields/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewCustomFields, options);
  }
  overviewFieldsConfiguration;

  public getOverviewFieldsConfigurationByDealCurrentStatus(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/configurations/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getOverviewFieldsConfigurationByDealCurrentStatusAtSpecificRevision(
    dealId: number,
    revisionId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-company-overviews/configurations/${dealId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
