import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { AfricInvestEntityDto, ComponentIdentifierForVisibilityEnum, Contact, PageQuery } from 'models-lib';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { FilterContact } from '../models/filterContact';
import { isNil } from 'lodash';
import { ContactEmail } from '../models/contact-eamil';
import { TableConfig } from '../crm-contacts.config';
import { Relation } from 'src/app/investors/models/Relation';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { TableColumn } from '../../utils/models/table-column';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { ExportBackendService } from '../../utils/services/export/export.backend.service';
import { CompanyService } from '../../company/services/company.service';

@Injectable()
export class ContactService extends BaseHttpService {
  filterInit: FilterContact;
  filter: BehaviorSubject<FilterContact | null> = new BehaviorSubject<FilterContact | null>(new FilterContact());
  //audit related
  readOnly: boolean;
  revisionId: number;
  entityId: number;
  private tableColumnEditorType = ComponentIdentifierForVisibilityEnum.CONTACT;

  constructor(
    private http: HttpClient,
    private companyService: CompanyService,
    private exportBackendService: ExportBackendService,
    private auditsService: AuditsService,
    private translate: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
  ) {
    super('');
  }

  public saveContact(contact): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, contact, options);
  }

  public saveContactToEntityMainContacts(contacts: AfricInvestEntityDto[], entityId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/entity-main-contact/${entityId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, contacts, options);
  }

  public setContactsEmployer(contacts: AfricInvestEntityDto[], companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/employee/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, contacts, options);
  }

  public saveContactKyc(contactKyc): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/kyc`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, contactKyc, options);
  }

  public getContactById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<Contact>>(uri + id, options);
  }

  public getContactOverviewById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/overview/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<Contact>>(uri + id, options);
  }
  public getContactByIdAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<Contact>>(`${uri + id}/revision/${revisionId}`, options);
  }
  public getContactOverviewByIdAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/overview/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<Contact>>(`${uri + id}/revision/${revisionId}`, options);
  }
  private setSearchTerm(requestedPage: PageQuery, params: any) {
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
  }

  private setGroupByField(requestedPage: PageQuery, params: any) {
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
  }

  private setOrder(requestedPage: PageQuery, params: any) {
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
  }

  private setSortFiled(requestedPage: PageQuery, params: any) {
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
  }

  public exportAllContacts() {
    let uri = `${this.baseResourceURI}/contacts/export`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post(uri, null, options);
  }

  public getContactParameters() {
    let uri = `${this.baseResourceURI}/parameters/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public getRelationParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/contacts/relations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }

  public removeContact = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/contacts/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public removeCompanyContact = (companyId: number, contactId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/contacts/${companyId}/${contactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  };

  public verifieExistenceContact(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/check/existence/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  }

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/contacts/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri + id, options);
  };

  testMailValidation(email: string): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/validate-mail`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.http.post(uri, email, options);
  }

  getContactsByInvestor(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getOtherContacts(id: number, type: string, page: number = null, itemPerPage: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/${type}/${id}/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getContactsByDeal(id: number, page: number = null, itemPerPage: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/contacts/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getContactsByCompany(id: number, page: number = null, itemPerPage: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/contacts/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }

    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  loadContacts = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    let uri;
    if (this.readOnly) {
      uri = `${this.baseResourceURI}/contacts/page/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = `${this.baseResourceURI}/contacts/page`;
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  };

  public checkContactInfo(id: number, info: string, type: string): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/${id}/infos/validate`;
    let options = { ...this.options };
    let params: any = {};
    params.contactType = type;
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, info, options);
  }

  public manageContactFollowers(id: number, isFollowed: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/${id}/follow`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<Contact>>(uri, isFollowed, options);
  }

  public getContactsEmployedByInvestors(investors: AfricInvestEntityDto[]): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/employed-by-investors`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, investors, options);
  }

  public getAllContactsEmployedByInvestors(): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/employed-by-investors`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public getContactsById(contacts: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/ids`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, contacts, options);
  }

  public sendEmail(contactEmail: ContactEmail): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/email`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, contactEmail, options);
  }

  checkContactFullNameExistence(fullName: any): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/check/full-name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, fullName, options);
  }

  getContactsTableColumns = () => {
    let tableColumns = TableConfig.getContactsTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(this.tableColumnEditorType, tableColumns);
  };
  getContactsMailingTableColumns = () => {
    return TableConfig.getContactsMailingTableColumns(this.translate);
  };

  public getDocuments(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/documents`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, id, options);
  }

  public getRelatedRelations(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/relations/related`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, id, options);
  }

  public saveRelation(relation: Relation, owner: number) {
    let uri = `${this.baseResourceURI}/contacts/relations`;
    let options: any = { ...this.options };
    let params: any = {};
    params.owner = owner;
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, relation, options);
  }

  getCountries() {
    let uri = `${this.baseResourceURI}/countries`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, options);
  }

  getMainInfos(id: number) {
    let uri = `${this.baseResourceURI}/contacts/main-info/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri + id, options);
  }

  deleteAddress(id: number) {
    let uri = `${this.baseResourceURI}/address/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  getAddressByContact(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/address/contacts/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  getAllContactLinks(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/links/${id}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getAllContactLinksAtSpecificRevision(id: number, revisionId): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/links/${id}/revision/${revisionId}`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public removeRelationContact(id: number) {
    let uri = `${this.baseResourceURI}/contacts/relations/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri, options);
  }

  public getContactsForMassMailById(ids: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/mass-mail`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, ids, options);
  }

  public getAllContactsIds(): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/all-contacts-ids`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getAllContactsIdsByFilter(): Observable<any> {
    let currentFilter = this.filter.getValue();
    let uri = `${this.baseResourceURI}/contacts/all-contacts-ids-by-filter`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any[]>(uri, currentFilter, options);
  }

  updateTableColumns(tableColumns: TableColumn) {
    return this.tableColumnEditorBackendService.updateTemplate(tableColumns, this.tableColumnEditorType);
  }

  getDynamicLinkCategories(): Observable<any> {
    let uri = `${this.baseResourceURI}/dynamic-links/categories/all`;
    return this.http.get<any[]>(uri);
  }

  getCompanyDetails(id: number) {
    return this.companyService.getCompany(id);
  }
}
