import { TableConfig } from './../company.config';
import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, noop, BehaviorSubject } from 'rxjs';
import { Company } from '../models/company';
import { PageQuery, CompanySummary, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { isNil } from 'lodash';
import { PageRequest } from '../../utils/models/page-request';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { CompanySummaryFilter } from 'src/app/grant-management/models/CompanySummaryFilter';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';

@Injectable({
  providedIn: 'root',
})
export class CompanyService extends BaseHttpService {
  ruleId: BehaviorSubject<number | null> = new BehaviorSubject<number | null>(null);
  applyAccessRights: BehaviorSubject<boolean | null> = new BehaviorSubject<boolean | null>(null);
  companyCategory: string;
  companyType: string;

  companySummaryFilter: BehaviorSubject<CompanySummaryFilter | null> = new BehaviorSubject<CompanySummaryFilter | null>(
    new CompanySummaryFilter(null),
  );

  constructor(
    private httpClient: HttpClient,
    private toggle: FeatureToggleService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private translate: TranslateService,
  ) {
    super('');
  }

  getAllCompanies(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies`;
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

  saveCompany(company: Company): Observable<any> {
    let uri = `${this.baseResourceURI}/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, company, options);
  }

  checkIsInvestorOrSicarType(companyName: string, companyShortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/is-investor-or-sicar-type`;
    let options = { ...this.options };
    let params: any = {};

    params.companyShortName = companyShortName;
    params.companyName = companyName;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  updateCompany(company: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put(uri, company, options);
  }

  getCompany(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getCompanyGroupIndustry(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/group-industry/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getCompanyAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getCompanyName(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/name/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteCompany = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.delete(uri + id, options);
  };

  public verifieExistence = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/check-entity-joints/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  };

  loadCompaniesPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/page`;
    let options = { ...this.options };
    let params: any = {};
    console.log('requested page==>', requestedPage);
    params.itemPerPage = requestedPage.pageSize;
    console.log(this.ruleId.getValue());

    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }

    if (!isNil(this.applyAccessRights.getValue())) {
      params.applyAccessRights = this.applyAccessRights.getValue();
    }

    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    options.params = params;

    options.withCredentials = true;
    console.log('params==>', params);
    return this.httpClient.get<any[]>(uri, options);
  };

  getCompaniesTableColumns = () => {
    return TableConfig.getCompaniesTableColumns(this.translate);
  };

  getFieldMapping = () => {
    return TableConfig.getFieldMapping();
  };

  getNewCompaniesTableColumns = () => {
    let tableColumns = TableConfig.getNewCompaniesTableColumns(this.toggle);
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.COMPANIES,
      tableColumns,
    );
  };

  public hasUpdateAccess(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/update-operation-access`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, companyId, options);
  }

  public checkCompanyOwner(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/owner`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, companyId, options);
  }

  public getSuggestionsForMetricsMonitoring(page: PageRequest, filter: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/page`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page.pageSize !== null) {
      params.itemsPerPage = page.pageSize;
    }
    if (page.pageNumber !== null) {
      params.page = page.pageNumber;
    }
    options.params = params;
    return this.httpClient.post<any>(uri, filter, options);
  }

  checkCompanyShortNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/shortname-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, shortName, options);
  }

  checkCompanyNameExistence(name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, name, options);
  }

  checkCompanyNameOrShortNameExistence(obj: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/shortname-or-name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, obj, options);
  }

  // getCompanySummaryParameters(): Observable<any> {
  //   let uri = this.baseResourceURI + '/parameters/companies/summary';
  //   let options = {...this.options};
  //   options.withCredentials = true;
  //   return this.httpClient.get<any[]>(uri, options);
  // }

  saveCompanySummary(companySummary: CompanySummary): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/summary`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, companySummary, options);
  }

  getCompaniesSummary = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/summary/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (!isNil(this.ruleId.getValue())) {
      params.ruleId = this.ruleId.getValue();
    } else {
      params.ruleId = -1;
    }

    if (!isNil(this.applyAccessRights.getValue())) {
      params.applyAccessRights = this.applyAccessRights.getValue();
    }

    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    if (this.companyCategory != null) params.companyCategory = this.companyCategory;
    if (this.companyType != null) params.type = this.companyType;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, this.companySummaryFilter.getValue(), options);
  };

  getAddressByCompany(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/address/companies/`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + id, options);
  }

  public getCompanyLinks = (companyId: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies/${companyId}/links`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  checkCompanyIdExistence(id: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/check/company-id-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, id, options);
  }

  getCompanyType(id: any): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/type/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  updateCompanyCurrency(id: number, currency): Observable<any> {
    let uri = `${this.baseResourceURI}/companies/${id}/currency`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.put<any>(uri, currency, options);
  }
}
