import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Fund } from 'models-lib';
import { TableConfig, FinancialStatementsTableConfig } from '../fund.config';
import { FinancialStatementTypeEnum } from '../models/financial-statement-type.enum';

@Injectable({
  providedIn: 'root',
})
export class FundProfileService extends BaseHttpService {
  public financialStatementType: FinancialStatementTypeEnum;

  constructor(private http: HttpClient, private translate: TranslateService) {
    super('');
  }

  public getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }
  public getFundAtSpecificRevision(id: number, revisionId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + id}/revision/${revisionId}`, options);
  }

  public getFundsByUserFundTeamBelong(ids: number[]): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/user-fund-team-belong`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, ids, options);
  }
  public getInvestorsCompaniesOtherCompanies(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFundSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveFund(fund: Fund): Observable<any> {
    let uri = `${this.baseResourceURI}/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, fund, options);
  }

  public getAllBankAccounts(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/bank-accounts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getFinancialStatementsTableColumns = () => {
    return FinancialStatementsTableConfig.getFinancialStatementTableColumns(
      this.financialStatementType,
      this.translate,
    );
  };

  checkFundShortNameExistence(shortName: string): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/check/shortname-exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, shortName, options);
  }

  checkFundNameExistence(name: string): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/check/name-exist`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, name, options);
  }
}
