import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, noop } from 'rxjs';
import { FinancialPositionStatement } from '../models/financial-position-statement';
import { FinancialStatementFilter } from '../models/financial-statement-filter';
import { FinancialStatementTypeEnum } from '../models/financial-statement-type.enum';
import { FinancialStatementsTableConfig } from '../fund.config';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ComprehensiveIncomeStatement } from '../models/comprehensive-income-statement';
import { ChangesInNetAssetsStatement } from '../models/changes-in-net-assets-statement';
import { CashflowsStatement } from '../models/cashflows-statement';
import { AuditsService } from '../../utils/services/audits.service';

@Injectable({
  providedIn: 'root',
})
export class FinancialStatementService extends BaseHttpService {
  filter: BehaviorSubject<FinancialStatementFilter> = new BehaviorSubject<FinancialStatementFilter>(
    new FinancialStatementFilter(),
  );
  readOnly: boolean;
  fundId: number;
  revisionId: number;
  public financialStatementType: FinancialStatementTypeEnum;
  urlByFinancialStatementType: Map<FinancialStatementTypeEnum, string> = new Map();
  entityNameByFinancialStatementType: Map<FinancialStatementTypeEnum, string> = new Map();

  constructor(
    private httpClient: HttpClient,
    private translate: TranslateService,
    private auditsService: AuditsService,
  ) {
    super('');
    this.urlByFinancialStatementType.set(
      FinancialStatementTypeEnum.FINANCIAL_POSITION,
      '/financial-statements/positions/page',
    );
    this.urlByFinancialStatementType.set(
      FinancialStatementTypeEnum.COMPREHENSIVE_INCOME,
      '/financial-statements/comprehensive-incomes/page',
    );
    this.urlByFinancialStatementType.set(
      FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS,
      '/financial-statements/changes-in-net-assets/page',
    );
    this.urlByFinancialStatementType.set(FinancialStatementTypeEnum.CASHFLOWS, '/financial-statements/cashflows/page');

    this.entityNameByFinancialStatementType.set(
      FinancialStatementTypeEnum.FINANCIAL_POSITION,
      'financialPositionStatement',
    );
    this.entityNameByFinancialStatementType.set(
      FinancialStatementTypeEnum.COMPREHENSIVE_INCOME,
      'comprehensiveIncomeStatement',
    );
    this.entityNameByFinancialStatementType.set(
      FinancialStatementTypeEnum.CHANGES_IN_NET_ASSETS,
      'changesInNetAssetsStatement',
    );
    this.entityNameByFinancialStatementType.set(FinancialStatementTypeEnum.CASHFLOWS, 'cashflowsStatement');
  }

  public saveFinancialPositionStatement(statement: FinancialPositionStatement): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-statements/positions`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statement, options);
  }

  public saveComprehensiveIncomeStatement(statement: ComprehensiveIncomeStatement): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-statements/comprehensive-incomes`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statement, options);
  }

  public saveChangesInNetAssetsStatement(statement: ChangesInNetAssetsStatement): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-statements/changes-in-net-assets`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statement, options);
  }

  public saveCashflowsStatement(statement: CashflowsStatement): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-statements/cashflows`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, statement, options);
  }

  getFinancialStatementsTableColumns = () => {
    return FinancialStatementsTableConfig.getFinancialStatementTableColumns(
      this.financialStatementType,
      this.translate,
    );
  };

  loadStatementsPage = (requestedPage: PageQuery): Observable<any> => {
    let uri;
    let currentFilter = this.filter.getValue();
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    if (this.readOnly) {
      uri = `${this.baseResourceURI + this.urlByFinancialStatementType.get(this.financialStatementType)}/revision`;
      params.revisionId = this.revisionId;
    } else {
      uri = this.baseResourceURI + this.urlByFinancialStatementType.get(this.financialStatementType);
      !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
      if (!isNil(requestedPage.sortOrder)) {
        params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
      }
      !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
      !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<any[]>(uri, currentFilter, options);
  };

  public deleteStatement(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financial-statements/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }
}
