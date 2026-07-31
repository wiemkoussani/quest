import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';
import { MetricFilter } from 'src/app/deliverables/models/metric-filter';

@Injectable({
  providedIn: 'root',
})
export class ImportService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public importFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/files`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    return this.httpClient.post(uri, formData, {
      withCredentials: true,
      responseType: 'text',
    });
  }

  public importTemplateFile(
    type: string,
    file: any,
    relatedData?: string,
    relatedId?: number,
    filter?: MetricFilter,
  ): Observable<any> {
    switch (type) {
      case 'CONTACT': {
        return this.importContacts(file);
      }
      case 'FUND': {
        return this.importFundFile(file);
      }
      case 'COMPANY': {
        return this.importCompanyFile(file);
      }
      case 'FUNDCASHFLOW': {
        return this.importFundCashflowsFile(file);
      }
      case 'VALUATION': {
        return this.importFundValuationsFile(file);
      }
      case 'CAPITALCALL': {
        return this.importCapitalCallsAndDistFile(file);
      }
      case 'PORTFOLIO_LOAN': {
        return this.importPortfolioLoan(file);
      }
      case 'INVESTOR_LOAN': {
        return this.importInvestorLoan(file);
      }
      case 'DEAL': {
        return this.importDeal(file);
      }
      case 'INVESTOR': {
        return this.importInvestor(file);
      }
      case 'IMPACT': {
        return this.importImpacts(file);
      }
      case 'NOTICE': {
        return this.importNotices(file);
      }
      case 'SHAREHOLDING': {
        return this.importShareholding(file, relatedData, relatedId);
      }
      case 'FINANCIAL': {
        return this.importFinancialFile(file);
      }
      case 'METRIC': {
        return this.importTemplateDataExcelFile(file, relatedData, relatedId, filter);
      }
      case 'OTHER_COMPANY': {
        return this.importOtherCompanies(file);
      }
      case 'REVIEW': {
        return this.importTemplateReviewsFile(file, relatedData, relatedId, filter);
      }
      default: {
        break;
      }
    }
  }

  public importContacts(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/contacts`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importFundFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/funds`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importCompanyFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/companies`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importFundCashflowsFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/fund-cashflows`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importFundValuationsFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/valuations`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importCapitalCallsAndDistFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/capital-calls-and-dists`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importPortfolioLoan(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/loans/portfolio`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importInvestorLoan(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/loans/investor`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importInvestor(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/investors`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importDeal(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/import/deals`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importShareholding(file: any, shareHoldingData: any, companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/import/shareholders/captables/${shareHoldingData}/companies/${companyId}`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importNotices(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/notices/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importFinancialFile(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/financials/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importImpacts(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/impacts/import`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importTemplateDataExcelFile(
    file: any,
    selectedCategory: string,
    companyId: number,
    filter: MetricFilter,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics/imports/${companyId}/${selectedCategory}/excel-like`;
    let formData: FormData = new FormData();
    const mData = JSON.stringify(filter);
    formData.append('file', file, file.name);
    formData.append('filter', mData);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importOtherCompanies(file: any): Observable<any> {
    let uri = `${this.baseResourceURI}/other-companies/importOtherCompanies`;
    let formData: FormData = new FormData();
    formData.append('file', file, file.name);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  public importTemplateReviewsFile(
    file: any,
    selectedCategory: string,
    companyId: number,
    filter: MetricFilter,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/metrics/imports/${companyId}/${selectedCategory}/review`;
    let formData: FormData = new FormData();
    const mData = JSON.stringify(filter);
    formData.append('file', file, file.name);
    formData.append('filter', mData);
    const req = new HttpRequest('POST', uri, formData, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }
}
