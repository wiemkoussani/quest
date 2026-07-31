import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CompanyDetails, NotificationStatusEnum, DealCheckDto } from 'models-lib';
import { FinancialMetricSummaryComponent } from '../components/deal-details/profile/financial-metric-summary/financial-metric-summary.component';
import { COMPANY_DEAL_DIALOG_CONFIG } from '../pipeline.config';
import { INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { CompanyDealComponent } from '../components/deal-details/profile/company-deal/company-deal.component';
import { ModuleLoadService } from '../../utils/services/module-load.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Injectable({
  providedIn: 'root',
})
export class AboutTheCompanyService extends BaseHttpService {
  constructor(
    private httpClient: HttpClient,
    private moduleLoadService: ModuleLoadService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
  ) {
    super('');
  }

  public getCompany(dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + dealId, options);
  }

  // public getParameters(): Observable<any> {
  //   let uri = this.baseResourceURI + '/parameters/company';
  //   let options = { ...this.options };
  //   options.withCredentials = true;
  //   return this.httpClient.get<Observable<any>>(uri, options);
  // }

  public getSummarizedParameters(companyId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deals/summarized/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri + companyId, options);
  }

  public getInvestorsCompaniesOtherCompaniesSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getCompaniesOtherCompaniesContactsSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies-other-companies-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  uploadFile(file): Observable<HttpEvent<{}>> {
    let uri = `${this.baseResourceURI}/files/upload`;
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

  public saveCompany(company: CompanyDetails, dealId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/deal-companies/${dealId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, company, options);
  }

  checkDealNameExistence(dealNameCheckDto: DealCheckDto): Observable<any> {
    let uri = `${this.baseResourceURI}/deals/check/name-existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, dealNameCheckDto, options);
  }
  injectMetricsComponent = (metricsContainer, companyId) => {
    if (metricsContainer != undefined) {
      this.moduleLoadService.loadModule(FinancialMetricSummaryComponent).then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(FinancialMetricSummaryComponent);
        const metricComponent = factory.create(metricsContainer.parentInjector);
        metricComponent.instance.showCategories = false;
        metricComponent.instance.showMoreDetails = false;
        metricComponent.instance.layout = '12';
        metricComponent.instance.company = { id: companyId };
        metricsContainer.insert(metricComponent.hostView);
      });
    }
  };

  addDeal(company, deal) {
    let windowConf = { ...COMPANY_DEAL_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addDeal;
    let data: any = { companyId: deal.company.id };
    this.windowService
      .openWindowDeprecated(
        CompanyDealComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add Company Deal'),
      )
      .then((companyDealWindow) => {
        companyDealWindow.onDataChange.subscribe((res) => {
          res.office = company.office;
          res.country = company.country;
          company.deals.push(res);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company deal saved',
            'Success',
          );
        });
      });
  }
}
