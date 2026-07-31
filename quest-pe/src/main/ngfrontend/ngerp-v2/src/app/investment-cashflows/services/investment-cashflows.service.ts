import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient, HttpEvent, HttpParams, HttpHeaders, HttpRequest } from '@angular/common/http';
import { BehaviorSubject, noop, Observable } from 'rxjs';
import { Cashflow } from '../models/cashflow';
import { CashflowFilter } from '../models/cashflow-filter';
import { PageRequest } from '../../utils/models/page-request';
import { isNil } from 'lodash';
import { PageQuery, ComponentIdentifierForVisibilityEnum, Currency } from 'models-lib';
import { TableConfig } from '../cashflow-config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditsService } from '../../utils/services/audits.service';
import { TableColumnEditorBackendService } from '../../table/services/table-column-editor-backend.service';
import { CompanyName } from 'src/app/esg/models/company-name';
import { CashflowFieldsService } from './cashflow-fields.service';
import { AiInsightDTO } from '../../ia-chat/models/AiInsightDTO';

@Injectable()
export class InvestmentCashflowsService extends BaseHttpService {
  filter: BehaviorSubject<CashflowFilter> = new BehaviorSubject<CashflowFilter>(new CashflowFilter());
  cashflowFilter = new CashflowFilter();
  private isGlobal: boolean;
  readOnly: boolean;
  revisionId: number;
  fundId: number;
  companyId: number;
  dealRelated: boolean;
  constructor(
    private http: HttpClient,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    private auditsService: AuditsService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private cashflowFieldsService: CashflowFieldsService,
  ) {
    super('');
  }

  public setFields(data: any) {
    this.isGlobal = data.isGlobal;
    this.readOnly = data.readOnly;
    this.revisionId = data.revisionId;
    if (data.fund) this.fundId = data.fund.id;
    this.dealRelated = data.dealRelated;
    if (data.dealRelated) this.companyId = data.company.id;
    this.cashflowFilter.valuationOnly = isNil(data.isValuationRelated) ? false : data.isValuationRelated;
    if (data.fundRelated) {
      this.cashflowFilter.fund.push(data.fund);
    } else if (data.dealRelated) {
      !isNil(data.fund) ? this.cashflowFilter.fund.push(data.fund) : noop();
      !isNil(data.cofund) ? this.cashflowFilter.fund.push(data.cofund) : noop();
      let convertedCompany: CompanyName = new CompanyName();
      convertedCompany = convertedCompany.convertComapnyName(data.company);
      this.cashflowFilter.companies.push(convertedCompany);
    }
    this.filter.next(this.cashflowFilter);
  }

  public setValuationFilterFields(investmentCashflowTypes: any[]) {
    this.cashflowFilter.transactionNature = [...investmentCashflowTypes];
    this.filter.next(this.cashflowFilter);
  }

  public getCashflowsPageByFund(id: number, pageRequest: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (pageRequest.pageNumber != null) {
      params.page = pageRequest.pageNumber;
    }
    if (pageRequest.pageSize != null) {
      params.itemPerPage = pageRequest.pageSize;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  loadCashFlowPage = (requestedPage: PageQuery): Observable<any> => {
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    let uri;
    if (this.readOnly) {
      uri = `${this.baseResourceURI}/fund-cashflows/page/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = `${this.baseResourceURI}/fund-cashflows/page`;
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

  getCashflowTableColumns = () => {
    return TableConfig.getCashflowGlobalTable(this.featureToggleService, this.cashflowFieldsService).then(
      (tableColumns) =>
        this.tableColumnEditorBackendService.getTableColumnsDynamically(
          ComponentIdentifierForVisibilityEnum.CASHFLOW,
          tableColumns,
        ),
    );
  };

  public getCashflowsPage(pageRequest: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows`;
    let options = { ...this.options };
    let params: any = {};
    if (pageRequest.pageSize != null) {
      params.itemPerPage = pageRequest.pageSize;
    }
    if (pageRequest.pageNumber != null) {
      params.page = pageRequest.pageNumber;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCashflowswithlastValuation(fundId: number, companyId: number) {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/last-valution/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(`${uri + fundId}/companies/${companyId}`, options);
  }

  public getParameters(isValuation?: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/fund-cashflows`;
    let options = { ...this.options };
    let params: any = {};
    params.type = isNil(isValuation) ? 'investmentCashflow' : isValuation ? 'valuation' : 'investmentCashflow';
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCashflowFields(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/fields`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getInvestmentRateParam(): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/investmentRate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getDealInvestmentAndCashflows(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/fund/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(`${uri + fundId}/company/${companyId}`, options);
  }

  public checkCompanyFundExistence(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/validation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/companies/${companyId}`, options);
  }

  public checkCompanyFundCashflowAccess(fundId: number, companyId: number): Observable<any> {
    const uri = `${this.baseResourceURI}/fund-cashflows/company-fund/validation/${fundId}/${companyId}`;
    const options = { ...this.options, withCredentials: true };
    return this.http.post<Observable<any>>(uri, {}, options);
  }

  public checkFundShareholderInvestorFundExistence(fundId: number, fundShareholderInvestorId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/validation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/fundShareholder/${fundShareholderInvestorId}`, options);
  }

  public receivableCheckFundShareholderInvestorFundExistence(
    fundId: number,
    fundShareholderInvestorId: number,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/funds/receivable/validation/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + fundId}/fundShareholder/${fundShareholderInvestorId}`, options);
  }

  public saveCashflow(cashflow: Cashflow): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, cashflow, options);
  }

  public getFundCashflow(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public deleteCashflow(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  public getFilteredCashflowsPage(filter: CashflowFilter, pageRequest: PageRequest): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (pageRequest.pageNumber != null) {
      params.page = pageRequest.pageNumber;
    }
    if (pageRequest.pageSize != null) {
      params.itemPerPage = pageRequest.pageSize;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, filter, options);
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/fund-cashflows`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  public downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public uploadFile(file, fileName): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();
    formdata.append('file', file, fileName);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  public convertAmountFromSourceCYToTargetCY(
    amount: number,
    instrumentId: number,
    entityID: number,
    entityType: string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/convert/instrument/${instrumentId}`;
    let options = { ...this.options };
    let params = new HttpParams();
    params = params.append('entityID', entityID);
    params = params.append('entityType', entityType);
    params = params.append('amount', amount);
    options.params = params;
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, null, options);
  }

  public getCashflowAnalysis(dealId: number, fundId: number): Observable<AiInsightDTO> {
    let uri = `${this.baseResourceURI}/fund-cashflows/${dealId}/${fundId}/ai-insight`;
    const options = {
      headers: new HttpHeaders({
        'Content-Type': 'application/json',
      }),
      withCredentials: true,
    };
    return this.http.get<AiInsightDTO>(uri, options);
  }

  public getCashflowCalculationMethod(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/calculation-method/${fundId}/${companyId}`;
    let options = { ...this.options };
    options.responseType = 'text' as 'json';
    return this.http.get<Observable<any>>(uri, options);
  }
  public getInvestmentCashflowsSubFundsAndScopesByDeal(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/investment-cashflows-sub-funds-and-scopes/${fundId}/${companyId}`;
    let options = { ...this.options };
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCashflowAutoDerivedValue(
    instrumentId: number,
    fundId: number,
    companyId: number,
    date: Date,
    code: string,
    sourceFieldKey: string,
    derivedValueFromTheSameInstrument: boolean,
    cashflowSelectionCriteria:string,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/cashflow-auto-derived-value/${instrumentId}/${fundId}/${companyId}`;
    let options = { ...this.options };
    let params: any = {};
    params.code = code;
    params.date = date;
    params.sourceFieldKey = sourceFieldKey;
    params.derivedValueFromTheSameInstrument = derivedValueFromTheSameInstrument;
    params.cashflowSelectionCriteria = cashflowSelectionCriteria;


    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public existsByInstrumentId(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/exists-by-instrument/${instrumentId}`;
    let options = { ...this.options };
    options.responseType = 'text' as 'json';
    return this.http.get<Observable<any>>(uri, options);
  }

  public existsByFundId(fundId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/exists-by-fund/${fundId}`;
    let options = { ...this.options };
    options.responseType = 'text' as 'json';
    return this.http.get<Observable<any>>(uri, options);
  }
  public getFundCashflowListBydeal(fundId: number, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/by-deal`;
    let params: any = {};
    params.fundId = fundId;
    params.companyId = companyId;
    let options = { ...this.options };
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getFundCashflowListByInstrument(instrumentId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/by-instrument`;
    let params: any = {};
    params.instrumentId = instrumentId;
    let options = { ...this.options };
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getClosestForex(calculationDate: Date): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-cashflows/closestForex`;
    let params: any = {};
    params.date = calculationDate;
    let options = { ...this.options };
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
}
