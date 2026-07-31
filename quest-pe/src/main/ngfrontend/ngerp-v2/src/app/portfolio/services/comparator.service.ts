import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { FinancialAnalysis } from '../models/financial-analysis';
import { ComparatorConfiguration } from '../models/comparator-configuration';

@Injectable({
  providedIn: 'root',
})
export class ComparatorService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getFinancialComparatorParams(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/financials-parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFinancialComparatorCompanies(analysis: FinancialAnalysis): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/financials`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, analysis, options);
  }

  public getFinancialFunds(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getComparatorClassicFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/classic/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorBankingFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/banking/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorInsuranceFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/insurances/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorClassicImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/classic/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public getComparatorBankingImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/banking/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public getComparatorInsuranceImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/insurances/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public saveComparatorConfiguration(config: ComparatorConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/portal-configs`;
    let options = { ...this.options };
    let params: any = {};
    if (config != null) {
      params.body = config;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, config, options);
  }

  public getFinancialComparatorConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/financial-configs`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getImpactDataComparatorConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/impact-data-configs`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFinancialComparatorConfigurationById(configId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/configurations/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + configId, options);
  }

  public getInvestorFunds(): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getImpactDataComparatorCompanies(analysis: FinancialAnalysis): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/comparator/filter`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, analysis, options);
  }
}
