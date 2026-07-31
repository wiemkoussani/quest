import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { Contact } from 'src/app/contacts/models/contact';
import { DealCheckDto } from 'models-lib';
import { FundContactCheckDto } from '../models/fund-contact-check-dto';

@Injectable({
  providedIn: 'root',
})
export class ContactsService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getContactsPage(id: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri + id, options);
  }
  public getContactsPageAtSpecificRevision(id: number, revisionId: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    options.params = params;
    return this.http.get<Observable<any>>(`${uri + id}/revision/${revisionId}`, options);
  }

  public getDeletedFundContactsPage(id: number, revisionNumber: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts/funds/${id}/${revisionNumber}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (page != null) {
      params.page = page;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getInvestorSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-investors-names`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getContactsSearchResults(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};

    if (word != null) {
      params.word = word;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  public searchFoundFunds(word: string): Observable<any> {
    let uri = `${this.baseResourceURI}/africinvest-entities/found-funds`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    params.word = word;
    options.params = params;
    return this.http.get<any>(uri, options);
  }

  public saveFundContact(contact: Contact): Observable<any> {
    let uri = `${this.baseResourceURI}/fund-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, contact, options);
  }

  public getFundContactsByInvestorId(id: number, itemPerPage: number = null, page: number = null): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/fund-contacts/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getFundContactsByInvestorVehicleId(
    id: number,
    itemPerPage: number = null,
    page: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/${id}/fund-contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  public getFundContactsByInvestorVehicleIdAtSpecificRevision(
    id: number,
    revisionId: number,
    itemPerPage: number = null,
    page: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/investor-vehicles/${id}/fund-contacts/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }
  public getFundContactsByInvestorIdAtSpecificRevision(
    id: number,
    revisionId: number,
    itemPerPage: number = null,
    page: number = null,
  ): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/fund-contacts/${id}/revision/${revisionId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;

    return this.http.get<any>(uri, options);
  }

  saveInvestorFundContact(investorId: number, contact: Contact): Observable<any> {
    let uri = `${this.baseResourceURI}/investors/fund-contacts/${investorId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, contact, options);
  }

  checkFundContactExistence(fundContactCheckDto: FundContactCheckDto): Observable<any> {
    const uri = `${this.baseResourceURI}/fund-contacts/check/existence`;
    const options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, fundContactCheckDto, options);
  }

  public deleteContact = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/fund-contacts/`;
    let options = { ...this.options };
    let params: any = {};
    if (id != null) {
      params.id = id;
    }
    options.params = params;
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
}
