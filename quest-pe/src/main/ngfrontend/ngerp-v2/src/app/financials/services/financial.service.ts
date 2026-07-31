import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpEvent, HttpRequest, HttpHeaders } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { FinancialInsurance } from '../models/financial-insurance';
import { FinancialBanking } from '../models/financial-banking';
import { FinancialClassic } from '../models/financial-classic';
import { Financial } from '../models/financial';

@Injectable({
  providedIn: 'root',
})
export class FinancialService extends BaseHttpService {
  private subject = new Subject<any>();

  constructor(private http: HttpClient) {
    super('');
  }

  sendMessage(financial: Financial) {
    this.subject.next(financial);
  }

  clearMessage() {
    this.subject.next(true);
  }

  getMessage(): Observable<Financial> {
    return this.subject.asObservable();
  }

  public getAllgetFinancials(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getCompanyFinancials(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getParameters(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/financial-and-impact`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (dealId != null) {
      params.dealId = dealId;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getParametersByCompany(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/company/financial-and-impact`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (companyId != null) {
      params.companyId = companyId;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public checkFinancialExistence(dealId: number, financialTypeId: number, year: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/check/exists`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (dealId != null) {
      params.dealId = dealId;
    }
    if (financialTypeId != null) {
      params.financialTypeId = financialTypeId;
    }
    if (year != null) {
      params.year = year;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public checkFinancialExistenceByCompany(companyId: number, financialTypeId: number, year: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/check/company/exists`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (companyId != null) {
      params.companyId = companyId;
    }
    if (financialTypeId != null) {
      params.financialTypeId = financialTypeId;
    }
    if (year != null) {
      params.year = year;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getBankingFinacialByBankingId(bankingId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/banking/${bankingId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<FinancialBanking>>(uri, options);
  }
  public getClassicFinacialByClassicId(classicId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/classic/${classicId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<FinancialClassic>>(uri, options);
  }
  public getInsuranceFinacialByInsuranceId(insuranceId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/insurances/${insuranceId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<FinancialInsurance>>(uri, options);
  }

  public getFinancialOverview(financialId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/${financialId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public saveFinancialClassicByDeal(dealId: number, data: FinancialClassic): any {
    let uri = `${this.baseResourceURI}/financials/classic/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }
  public saveFinancialClassicByCompany(companyId: number, data: FinancialClassic): any {
    let uri = `${this.baseResourceURI}/financials/classic/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }
  public saveFinancialBankingByDeal(dealId: number, data: FinancialBanking): any {
    let uri = `${this.baseResourceURI}/financials/banking/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }
  public saveFinancialBankingByCompany(companyId: number, data: FinancialBanking): any {
    let uri = `${this.baseResourceURI}/financials/banking/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }
  public saveFinancialInsuranceByDeal(dealId: number, data: FinancialInsurance): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/insurances/deals/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }
  public saveFinancialInsuranceByCompany(companyId: number, data: FinancialInsurance): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/insurances/companies/${companyId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, data, options);
  }

  public removeFinancial(financialId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/${financialId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<any>(uri, options);
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.http.request(req);
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.http.get<any>(uri + fileId, options);
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.http.request(req);
  }
}
