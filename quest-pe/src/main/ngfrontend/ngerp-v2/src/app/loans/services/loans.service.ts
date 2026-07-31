import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { ComponentIdentifierForVisibilityEnum, PageQuery } from 'models-lib';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { isNil } from 'lodash';
import { HttpClient } from '@angular/common/http';
import { LoanFilter } from '../models/loan-filter';
import { Loan } from '../models/loan';
import { LoanSimulationVariation } from '../models/loan-simulation-variation';
import { TableConfig } from '../loans-config';
import { LoanValuation } from '../models/loan-valuation';
import { LoanConfiguration } from '../models/loan-configuration';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { LoanPortion } from '../models/loan-portion';
import { FeatureToggleService } from '../../utils/services/feature-toggle.service';
import { TableColumnFilterUtilService } from '../../utils/services/table/TableColumnFilterUtilService';

@Injectable()
export class LoansService extends BaseHttpService {
  filter: BehaviorSubject<LoanFilter> = new BehaviorSubject<LoanFilter>(new LoanFilter());
  valueChangeSubject: BehaviorSubject<any> = new BehaviorSubject<any>({});
  isGlobal: boolean = false;
  readonly: boolean;
  revisionId: number;
  fundId: number;
  companyId: number;
  constructor(
    private httpClient: HttpClient,
    private translateService: TranslateService,
    private toggle: FeatureToggleService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private auditsService: AuditsService,
  ) {
    super('');
  }
  updatedData(data: any) {
    this.valueChangeSubject.next(data);
  }
  getData(): Observable<any> {
    return this.valueChangeSubject;
  }

  public loadLoansPage = (pageRequested: PageQuery): Observable<any> => {
    if (this.readonly) {
      return this.auditsService.getLoansPageAtSpecificRevision(
        pageRequested.pageNumber,
        pageRequested.pageSize,
        this.fundId,
        this.revisionId,
      );
    }
    let uri = `${this.baseResourceURI}/loans/page`;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();
    options.params = params;
    return this.httpClient.post<Observable<any>>(uri, currentFilter, options);
  };

  getLoanTableColumns = () => {
    let tableColumns = TableConfig.getLoanTableColumns(this.toggle);
    if (!this.isGlobal) {
      tableColumns = this.tableColumnFilterUtilService.removeElementWithKeyEqual(tableColumns, 'header', [
        TableConfig.beneficiary,
      ]);
    }
    return this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.LOAN,
      tableColumns,
    );
  };

  saveLoan(loan: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, loan, options);
  }

  checkLoanPortionsChanges(loan: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/check/portions/change`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, loan, options);
  }

  getLoanSimulation(loan: Loan): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/simulation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, loan, options);
  }

  simulateLoan(simulation: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/simulate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, simulation, options);
  }

  deleteLoanPortion(variation: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/portions/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, variation, options);
  }

  addLoanPortion(variation: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/portions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, variation, options);
  }

  saveLoanSimulation(variation: LoanSimulationVariation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/simulation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, variation, options);
  }

  public deleteLoan = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/loans/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  };

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/loans/check-entity-joints/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri + id, options);
  };

  public getAllLoans(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public checkCompanyFundCombination(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/validation/fund/${fundId}/company/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  valuateLoan(dto: LoanValuation): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/valuation`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dto, options);
  }

  public getLoanParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/loan`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getLoanConfiguration(): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveLoanConfiguration(dto: LoanConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, dto, options);
  }

  public getLoanById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/${id}`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) params.loanId = id;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getLoanNames(): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/names`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  convertLoanPortionsValues(loanPortions: LoanPortion[], loanCurrencyId, relatedFundId, currency): Observable<any> {
    let uri = `${this.baseResourceURI}/loans/portions/conversion/currency/${currency}`;
    let options = { ...this.options };
    let params: any = {};
    params.loanCurrencyId = loanCurrencyId;
    params.fundId = relatedFundId;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, loanPortions, options);
  }
}
