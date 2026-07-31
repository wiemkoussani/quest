import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { CommitteeMembership } from '../models/committee-membership';
import { Committee } from '../models/committee';
import { FollowUp } from '../models/follow-up';
import { Signature } from '../models/signature';
import { PresenceForm } from '../models/presence-form';
import { CommitteeFilter } from '../models/committee-filter';
import { FilterContact } from 'src/app/crm-contact/models/filterContact';
import { FollowUpFilter } from '../models/followup-filter';
import { PageQuery, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from '../committee-config';
import { FollowUpListFilter } from '../models/follow-up-list-filter';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class CommitteeService extends BaseHttpService {
  filter: BehaviorSubject<FollowUpFilter | null> = new BehaviorSubject<FollowUpFilter | null>(new FollowUpFilter());
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  applyAccessRights: BehaviorSubject<boolean | null> = new BehaviorSubject<boolean | null>(null);

  committeeFilter: BehaviorSubject<CommitteeFilter | null> = new BehaviorSubject<CommitteeFilter | null>(
    new CommitteeFilter(),
  );

  private followUpListFilter: FollowUpListFilter;
  readOnly: boolean;
  revisionId: number;

  private committeeMode: boolean = true;
  constructor(
    private httpClient: HttpClient,
    private translate: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private featureToggleService: FeatureToggleService,
  ) {
    super('');
  }

  setFollowUpListFilter(filter: FollowUpListFilter) {
    this.followUpListFilter = filter;
  }
  setCommitteeMode(val: boolean) {
    this.committeeMode = val;
  }

  getCommitteesTableColumns = () => {
    let tableColumns = TableConfig.getCommitteeTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMMITTEE,
      tableColumns,
    );
  };
  getFollowUpsTableColumns = () => {
    return TableConfig.getFollowUpTableColumns(this.translate, this.featureToggleService, this.committeeMode);
  };
  getMembership(committeeType: string): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/memberships`;
    let options = { ...this.options };
    let params: any = {};
    if (committeeType !== null) {
      params.committeeType = committeeType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getMembershipByType(committeeType: string): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/memberships/type`;
    let options = { ...this.options };
    let params: any = {};
    if (committeeType !== null) {
      params.committeeType = committeeType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveCommitteeMembership(committeeType: string, committeeMembers: CommitteeMembership[]): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/memberships`;
    let options = { ...this.options };
    let params: any = {};

    if (committeeType !== null) {
      params.committeeType = committeeType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, committeeMembers, options);
  }

  saveCommittee(committee: Committee): Observable<any> {
    let uri = `${this.baseResourceURI}/committees`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, committee, options);
  }

  getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committees`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getParametersByMemebrTypeId(memberTypeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committees/${memberTypeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getCommittees(page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getCommitteesFollowupTopic(page: number, itemPerPage: number, typeId: any): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/topics/type/${typeId}`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  getCommitteesFollowupsByDealId(dealId: any): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/deal/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  getCommitteesFollowupsByFundId(fundId: any): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/fund/${fundId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getCommitteesFollowupsByCompanyId(companyId: any): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/company/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getCommitteesByCompany(companyId: number, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  getCommitteesByCompanyAtSpecificRevision(
    companyId: number,
    revisionId: number,
    page: number,
    itemPerPage: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/${companyId}/revision/${revisionId}`;
    let options = { ...this.options };
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  removeParticipant(committeeId: number, participantId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/participants/${committeeId}/${participantId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri, options);
  }

  checkSignatureOrPresenceFormExistence(committeeId: number, participantId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/participants/${committeeId}/check-dependencies/${participantId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveCommitteeFollowUp(committeeId: number, followUp: FollowUp): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, followUp, options);
  }

  getCommitteeFollowUps(committeeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getCommitteeFollowUpsAtSpecificRevision(committeeId: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/${committeeId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  downloadZipFile(documentIds: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.post<Observable<any>>(uri, documentIds, options);
  }

  deleteFollowUp(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  getCommitteeDetail(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/details/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getCommitteeDetailAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/details/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getCommitteeSummary(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/summary/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getCommitteesByDealId(fundId: number,companyId): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/deal/${fundId}/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  saveCommitteeDetail(commiteeDetail): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/details`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, commiteeDetail, options);
  }

  saveCommitteeParticipant(committeeId, commiteeParticipant): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/participants/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, commiteeParticipant, options);
  }

  saveCommitteeTopic(committeeId, commiteeTopic): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/topics/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, commiteeTopic, options);
  }

  getSignature(commiteeId): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/signatures/${commiteeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getSignatureAtSpecificRevision(commiteeId, revisionId): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/signatures/${commiteeId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  saveCommitteeSignature(committeeId: number, signature: Signature): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/signatures/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, signature, options);
  }

  updateCommitteeSignature(signature: Signature): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/signatures/${signature.id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<any>(uri, signature, options);
  }

  deleteSignature(id: number, committeeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/signatures/${committeeId}/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  getPresenceForms(commiteeId): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/presence-forms/${commiteeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }
  getPresenceFormsAtSpecificRevision(commiteeId, revisionId): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/presence-forms/${commiteeId}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  saveCommitteePresenceForm(committeeId: number, presForm: PresenceForm): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/presence-forms/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, presForm, options);
  }

  updateCommitteePresenceForm(presForm: PresenceForm): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/presence-forms/${presForm.id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<any>(uri, presForm, options);
  }

  deletePresenceForm(id: number, committeeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/presence-forms/${committeeId}/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  deleteCommittee(committeeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  sendAlertToOwner(actionFollowUpId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/followups/alert/${actionFollowUpId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, null, options);
  }
  public getFilteredCommittees(filter: CommitteeFilter, page: number, itemPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    if (itemPerPage != null) {
      params.itemPerPage = itemPerPage;
    }
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, filter, options);
  }

  getCommitteesPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/committees/page`;

    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();

    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }

    if (!isNil(this.applyAccessRights.getValue())) {
      params.applyAccessRights = this.applyAccessRights.getValue();
    }

    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, this.committeeFilter.getValue(), options);
  };

  loadFollowUpsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (this.readOnly) {
      uri = `${this.baseResourceURI}/committees/followups/page/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = `${this.baseResourceURI}/committees/followups/page`;
    }
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, this.followUpListFilter, options);
  };
  getCommiteeUserMembership(committeeMeetingTypeId: number, permanent: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/memberships/type/${committeeMeetingTypeId}`;
    let options = { ...this.options };
    let params: any = {};
    params.permanent = permanent;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  getCommitteMemberTypesParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committee-member-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getExecutiveCommitteeParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/executive-committee-title-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getAllCommitteeTopics(): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/topics`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getTopicsByCommitteeId(committeeId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/topics/${committeeId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  loadCommitteeTopics = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/committees/topics/page`;
    let currentFilter = this.filter.getValue();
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
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  getMembershipById(id: number, committeeType: string): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/memberships/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (committeeType !== null) {
      params.committeeType = committeeType;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  checkCommitteeTopicDealExistence(committeeId: number, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/committees/topics/${committeeId}/${dealId}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getCommitteeStatusParameter(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/committees/status`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
