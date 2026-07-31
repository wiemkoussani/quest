import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from './../investors.config';
import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable, Subject } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { ComponentIdentifierForVisibilityEnum, Investor, PageQuery } from 'models-lib';
import { Contact } from '../models/Contact';
import { Activity } from '../models/Activity';
import { Relation } from '../models/Relation';
import { isNil } from 'lodash';
import { InvestorFilter } from '../models/InvestorFilter';
import { switchMap, tap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { InvestorVehicleFilter } from '../models/investor-vehicle-filter';
import { InvestorVehicle } from '../models/investor-vehicle';
import { PageRequest } from '../../utils/models/page-request';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable({
  providedIn: 'root',
})
export class InvestorsService extends BaseHttpService {
  private subject = new Subject<any>();
  private updateNotification = new Subject<string>();
  private closeWindowNotification = new Subject<string>();

  investors: Subject<Investor[]> = new Subject<Investor[]>();
  investorsFilter: BehaviorSubject<InvestorFilter | null> = new BehaviorSubject<InvestorFilter | null>(
    new InvestorFilter(null),
  );
  investorVehiclesFilter: BehaviorSubject<InvestorVehicleFilter | null> =
    new BehaviorSubject<InvestorVehicleFilter | null>(new InvestorVehicleFilter(null));

  constructor(
    private httpClient: HttpClient,
    private translateService: TranslateService,
    private featureToggleService: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  getInvestorById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<Investor>(uri + id, options);
  }

  getInvestorByIdAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<Investor>(`${uri + id}/revision/${revisionId}`, options);
  }

  getInvestorVehicleByIdAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/vehicles/`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<InvestorVehicle>(`${uri + id}/revision/${revisionId}`, options);
  }

  getInvestorProfileParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/profile`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  updateInvestor(investor: Investor): Observable<any> {
    let uri = `${this.baseResourceURI}/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Investor>(uri, investor, options);
  }

  getInvestorKYC(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  }

  getInvestorVehicleKYC(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(`${uri + id}/kyc`, options);
  }

  getInvestorVehicleKYCRevision(id: number, revId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(`${uri + id}/kyc/revision/${revId}`, options);
  }

  getDeletedInvestorKYC(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/${revisionId}/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  }

  getKYCParmeters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/kyc-types`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get(uri, options);
  }

  getInvestmentTypeParmeters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investment-types`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get(uri, options);
  }

  getInvestorFundsSummaryPage(id: number, date: any = null, page: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/summary/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (date !== null) {
      params.date = date;
    }

    if (page !== null) {
      params.itemPerPage = page.pageSize;
    }

    if (page !== null) {
      params.page = page.pageNumber;
    }
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  getInvestorFundsSummary(id: number, date: any = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/summary`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (date !== null) {
      params.date = date;
    }
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  getInvestorFundsVehicles(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/vehicles`;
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

    return this.httpClient.get<any>(uri, options);
  }

  getInvestorFundsVehiclesAtSpecificRevision(
    id: number,
    revisionId: number,
    itemPerPage: number = null,
    page: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/vehicles/revision/${revisionId}`;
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

    return this.httpClient.get<any>(uri, options);
  }

  getDeletedVehicles(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${id}/vehicles/deleted`;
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

    return this.httpClient.get<any>(uri, options);
  }

  getVehicleById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/vehicles/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + id, options);
  }

  getRelationById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/relation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri + id, options);
  }

  getInvestorFundsVehiclesParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/vehicle`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  updateInvestorFundVehicle(vehicle: any): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/vehicles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, vehicle, options);
  }

  verifyShareholdingVehicleExistence(vehicleId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/check/shareholding-vehicle-existence/`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri + vehicleId, options);
  }

  removeInvestorFundVehicle = (vehicleId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/vehicles/${vehicleId}`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri, options);
  };

  getInvestorFundsBankAccount(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/bank-accounts/${id}`;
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

    return this.httpClient.get<any>(uri, options);
  }

  getInvestorFundsBankAccountAtSpecificRevision(
    id: number,
    revisionId: number,
    itemPerPage: number = null,
    page: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/bank-accounts/${id}/revision/${revisionId}`;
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

    return this.httpClient.get<any>(uri, options);
  }

  getBankAccountParameters(id): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/bank-account`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.investorId = id;
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  getVehicleBankAccountParameters(id): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/vehicles/bank-account`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.investorVehicleId = id;
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  getVehiclesParameters(id): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/vehicles`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.investorId = id;
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  updateBankAccount(id: number, bankAccount: any): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/bank-accounts/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, bankAccount, options);
  }

  searchFunds(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  getFundRaisingParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-raisings`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<any>(uri, options);
  }

  removeFundRaising(fundRaisingId): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-raisings/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri + fundRaisingId, options);
  }

  searchEmployers(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  }

  testMailValidation(email: string): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/validate/mail`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, email, options);
  }

  addContact(contact: Contact): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.post(uri, contact, options);
  }

  addActivity(activity: Activity): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/activities`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, activity, options);
  }

  removeActivity(activityId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/activities/`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.delete(uri + activityId, options);
  }

  getRelationParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/relation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    // let options = {...this.options};
    // options.withCredentials = true;
    let formdata: FormData = new FormData();

    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  updateKYC(kyc: any, investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, kyc, options);
  }

  saveKYCOwners(kyc: any, investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/owners/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, kyc, options);
  }

  deleteKYCOwners(investorOwnerId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/owners/${investorOwnerId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri, options);
  }

  updateVehicleKYC(kyc: any, investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/${investorId}/kyc`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, kyc, options);
  }

  saveKycDocuments(documents, investorId): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${investorId}/documents`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, documents, options);
  }

  saveVehicleKycDocuments(documents, investorVehicleId): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/${investorVehicleId}/kyc-documents`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, documents, options);
  }

  getCompanyParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  addOtherCompany(company: any): Observable<any> {
    let uri = `${this.baseResourceURI}/other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, company, options);
  }

  checkOtherCompanyNameExistence(name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/other-companies/check/name-exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, name, options);
  }

  getInvestorsSearchParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/investors/search`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.ignoreLoadingBar = '';
    return this.httpClient.get<any>(uri, options);
  }

  verifyInvestorExistence = (investorId): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/check-entity-joints/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  };

  verifyInvestorVehicleExistence = (investorVehicleId): Observable<any> => {
    let uri = `${this.baseResourceURI}/investor-vehicles/check-entity-joints/${investorVehicleId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  };

  removeInvestorCompany = (investorId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/investors/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  };
  removeInvestor = (investorId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  };

  sendRelation(relation: Relation) {
    this.subject.next(relation);
  }

  getRelation(): Observable<any> {
    return this.subject.asObservable();
  }

  sendUpdateNotification(des?: string) {
    this.updateNotification.next(des);
  }

  getUpdateNotification() {
    return this.updateNotification.asObservable();
  }

  sendCloseWindowNotification(destination?: string) {
    this.closeWindowNotification.next(destination);
  }

  getCloseWindowNotification() {
    return this.closeWindowNotification.asObservable();
  }

  downloadDocument(id: number): Observable<Blob> {
    let uri = `${this.baseResourceURI}/files/download/`;
    return this.httpClient.get(uri + id, {
      responseType: 'blob',
      headers: this.options,
      withCredentials: true,
    });
  }

  deleteDocument(docId: number, investorId): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/kyc/${investorId}/document/${docId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete(uri, options);
  }

  loadInvestors = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/page`;
    let currentFilter = this.investorsFilter.getValue();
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

  loadInvestorVehicles = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/vehicles/page`;
    let currentFilter = this.investorVehiclesFilter.getValue();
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

  exportInvestors(requestedPage: PageQuery) {
    let uri = `${this.baseResourceURI}/investors/export`;
    let currentFilter = this.investorsFilter.getValue();
    let options = { ...this.options };
    let params: any = {};
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;
    options.withCredentials = true;
    this.httpClient
      .post<Observable<any>>(uri, currentFilter, options)
      .pipe(
        switchMap((document: any) => this.downloadDocument(document['id'])),
        tap((document) => {
          const data = new Blob([document], { type: 'application/octet-stream' });
          saveAs(data, 'Investors.csv');
        }),
      )
      .subscribe();
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public getScenariosVisibility(): Observable<any> {
    let url = `${this.baseResourceURI}/investors/scenarios-visibility`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(url, options);
  }

  public saveScenariosVisibility(scenarios): Observable<any> {
    let url = `${this.baseResourceURI}/investors/scenarios-visibility`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(url, scenarios, options);
  }

  public getInvestorsByIds(investors: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/ids`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, investors, options);
  }

  public getAllBanckAccounts(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/bank-accounts/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.itemPerPage = itemPerPage;
    params.page = page;
    options.params = params;

    return this.httpClient.get<any>(uri, options);
  }

  saveBankAccount(bankAccount: any): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/bank-accounts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, bankAccount, options);
  }

  deleteBankAccount(bankAccountId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/bank-accounts/${bankAccountId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<any>(uri, options);
  }

  public hasUpdateAccess(investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/check/update-operation-access`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, investorId, options);
  }

  public checkInvestorOwner(investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/check/investor-owner`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, investorId, options);
  }

  checkInvestorNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/check/investor-name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, shortName, options);
  }

  checkInvestorVehicleNameExistence(investorId: number, name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${investorId}/vehicles/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, name, options);
  }

  getInvestorsTableColumns = () => {
    let tableColumns = TableConfig.getInvestorsTableColumns(this.featureToggleService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.INVESTOR,
      tableColumns,
    );
  };
  getInvestorVehiclesTableColumns = () => {
    let tableColumns = TableConfig.getInvestorVehiclesTableColumns(this.translateService);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.VEHICLE,
      tableColumns,
    );
  };

  public getInvestorLinks = (investorId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/investors/${investorId}/links`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  getSummaryOfInvestor(investorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/${investorId}/entity-summary`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
}
