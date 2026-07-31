import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ConflectedContact } from '../models/conflected-contact';
@Injectable({
  providedIn: 'root',
})
export class ConflectedContactService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getAllConflectedcontact(itemPerPage: number, page: number): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook-contact-conflict-resolver/contacts`;
    let options = { ...this.options };
    let params: any = {};

    if (itemPerPage !== null) {
      params.itemPerPage = itemPerPage;
    }
    if (page !== null) {
      params.page = page;
    }
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  discardFirst(conflectedContactId: number, identicalContactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook-contact-conflict-resolver/discard/first/${conflectedContactId}/${identicalContactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  keepFirst(contactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook-contact-conflict-resolver/keep/first/${contactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }
  keepboth(identicalContactId: number, conflectedContactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook-contact-conflict-resolver/keep/both/${identicalContactId}/${conflectedContactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  getContact(contactId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/contacts/${contactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any[]>(uri, options);
  }

  mergeContact(oldContactId: number, conflectedContactId: number, conflictContactAttributes: any): Observable<any> {
    let uri = `${this.baseResourceURI}/outlook-contact-conflict-resolver/merge/${oldContactId}/${conflectedContactId}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, conflictContactAttributes, options);
  }
}
