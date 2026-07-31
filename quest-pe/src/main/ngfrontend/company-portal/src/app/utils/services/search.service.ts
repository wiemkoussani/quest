import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class SearchService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getGlobalSearchResults(searchWord: string, isPartial: boolean): Observable<any> {
    let uri = `${this.baseResourceURI}/global-searches`;
    let options = { ...this.options };
    options.withCredentials = true;

    return this.httpClient.get<Observable<any>>(`${uri}?isPartial=${isPartial}&word=${searchWord}`, options);
  }

  search(word: string, searchObservable: (word: string) => Observable<any>): Observable<any> {
    return searchObservable(word);
  }

  searchBeneficiaryOwnerNames = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-companies-other-oompanies-contacts-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchInvestorsCompaniesOtherCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchInPortfolioCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/in-portfolio-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public getInvestorSearchResults = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchInvestors = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public getContactsSearchResults = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchFoundFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchGlobalEntity = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-companies-other-companies-contacts-users-spv`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchContactUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contacts-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public foundInvestorsCompaniesOtherCompaniesContactsTagsFunds = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investorsCompaniesOtherCompaniesContactsTagsFunds`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };
  public foundContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contactsUsers`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public foundUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/foundUsers`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };

  public getCompaniesOtherCompaniesContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/companiesOtherCompaniesContacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public getContacts = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public foundInvestorsCompaniesOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investorsCompaniesOtherCompaniesContactsUsers`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public getFoundInvestorsCompaniesOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-companies-other-companies-contacts-users`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<any>(uri, options);
  };

  public searchContactsOtherCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/other-companies-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  };

  public searchInvestorsFundsContactsCompanies = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/investors-funds-contacts-companies`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.httpClient.get(uri, options);
  };

  public searchCompaniesOtherCategoriesDealCategories = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/companies-opportunities/search`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    let observable = this.httpClient.get<any>(uri, options);
    observable.subscribe((res) => {
      console.log(res);
    });
    return observable;
  };
  public foundFundsInvestorsOtherCompaniesContactsUsers = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/funds-investors-other-companies-contacts-users`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  };
  public foundTags = (word: string): Observable<any> => {
    let uri = `${this.baseResourceURI}/africinvest-entities/tags`;
    let options = { ...this.options };
    let params: any = {};
    if (word != null) {
      params.word = word;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  };
}
