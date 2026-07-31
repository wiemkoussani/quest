import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { DealCheckDto } from 'models-lib';
import { DealCompanyOverview } from '../models/deal-company-overview';
import { DealShortcut } from '../models/deal-shortcut';
import { Stakeholder } from '../models/stakeholder';
import { AiInsightDTO } from '../../ia-chat/models/AiInsightDTO';

@Injectable({
  providedIn: 'root',
})
export class DealCompanyOverviewService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  // public getParameters(): Observable<any> {
  //     let uri = this.baseResourceURI + '/parameters/deal-overview';
  //     let options = {...this.options};
  //     options.withCredentials = true;
  //     return this.httpClient.get<Observable<any>>(uri, options);
  // }

  public getIcApprovalInstrumentTypes(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/ic-approval-instruments`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCompanyProfileParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/company-profile`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealInfoParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-info`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCommitteeMembersParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committee-members-type`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCompanykeyDateParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/company-key-dates`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getOverview(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }
  public getOverviewAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }

  public getOverviewCompanyProfile(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/company-profile/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }
  public getOverviewCompanyProfileAtSpecificRevision(dealId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/company-profile/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(`${uri + dealId}/revision/${revisionId}`, options);
  }

  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }

  public saveOverviewIndicators(overview: DealShortcut): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/shortcut`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, overview, options);
  }

  public getGroupIndustriesByIndustries(ids: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/group-industries-by-industries`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, ids, options);
  }

  public getOverviewFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getAboutCompanyFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals-opportunities/fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public getAboutDealCompanyFields(companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/companies-and-deals-opportunities/fields/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + companyId, options);
  }

  public getOverviewFieldsByDealCurrentStatus(dealStatusId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/overview/fields/${dealStatusId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  // only to try
  printNoticeDocument(): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/documents`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, options);
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  public hasUpdateAccess = (dealId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/deals/check/update-operation-access`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealId, options);
  };

  public checkDealOwner(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/check/owner`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealId, options);
  }

  public checkDealVisibility(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/deal-view-visibility`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dealId, options);
  }

  public getDealStakeholderRoles(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-stakeholder-roles-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveStakeholder(dealId: number, stakeholder: Stakeholder): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/deal-stakeholders/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, stakeholder, options);
  }

  public deleteStakeholder(stakeholderId: number, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/deal-stakeholders/${stakeholderId}/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public getMainTermsParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/main-terms-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getKeyFiguresParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/key-figures-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCashInCashOut(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/cash-in-cash-out-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomKeyFigures(dealID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/form-builder/overview/custom-key-figures/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomValuationAtEntry(dealID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/form-builder/overview/custom-valuation-at-entry/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomDealInfo(dealID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/form-builder/overview/custom_deal-info/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCustomDealOverview(dealID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/form-builder/overview/custom-deal-overview/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getFieldsConfigurationByKey(key: string): Observable<any> {
    let uri = `${this.baseResourceURI}/overview-fields/configurations/fields/${key}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getValuationParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/valuation-at-entry-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getDealInfoParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-info-details`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  /** overviewIcApproval  overviewMultiples  overviewMainInformations  overviewcashin*/

  public getUnfilledCustomFieldsByRelatedOverviewIdsAndDealId(overviewIds: number[], dealID: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/form-builder/overview/${dealID}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, overviewIds, options);
  }

  public getDealAiInsight(dealId: number): Observable<AiInsightDTO> {
    let uri = `${this.baseResourceURI}/deals/${dealId}/ai-insight`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.httpClient.get<AiInsightDTO>(uri, options);
  }
}
