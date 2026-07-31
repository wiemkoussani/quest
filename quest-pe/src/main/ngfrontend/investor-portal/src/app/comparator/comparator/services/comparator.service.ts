import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/shared/services/base-http.service';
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
    let uri = `${this.baseResourceURI}/portfolios/comparator/inv-portal/financial-parameters`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFinancialComparatorCompanies(analysis: FinancialAnalysis): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/inv-portal/financialComparatorCompanies`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, analysis, options);
  }

  public getFinancialFunds(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvestEntity/inv-portal/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getComparatorClassicFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/classic/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorBankingFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/banking/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorInsuranceFinancial(companyId, year, report): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/insurances/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}/${report}`, options);
  }

  public getComparatorClassicImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/classic/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public getComparatorBankingImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/banking/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public getComparatorInsuranceImpact(companyId, year): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/insurances/inv-portal/comparator/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri + companyId}/${year}`, options);
  }

  public saveComparatorConfiguration(config: ComparatorConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/inv-portal/portal-configs`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (config != null) {
      params.body = config;
    }
    options.params = params;
    return this.http.post<Observable<any>>(uri, config, options);
  }

  public getFinancialComparatorConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/inv-portal/all-financial-configs`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getImpactDataComparatorConfigurations(): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/inv-portal/impact-data-configs`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getFinancialComparatorConfigurationById(configId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/portfolios/comparator/inv-portal/configurations/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + configId, options);
  }
}
