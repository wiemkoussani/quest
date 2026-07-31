import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../services/base-http.service';
export interface GoogleContact {
  id: string;
  givenName: string;
  familyName: string;
  phoneNumber: string;
  emailAddress: string[];
  city: string;
  country: string;
  countryCode: string;
  postalCode: string;
  streetAddress: string;
  birthdays: string;
  tag: string;
  selected: boolean;
  profilePicturePath: string;
}
@Injectable({
  providedIn: 'root',
})
export class GoogleContactService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }
  getGoogleContacts(): Observable<GoogleContact[]> {
    let uri = `${this.baseResourceURI}/api-configuration/contacts`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<GoogleContact[]>(uri);
  }
  saveContacts(contacts: GoogleContact[]): Observable<any> {
    let uri = `${this.baseResourceURI}/google/save`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, contacts, options);
  }
  checkContactsDuplicateNames(contacts: GoogleContact[]): Observable<any> {
    let uri = `${this.baseResourceURI}/google/check/names-duplication`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, contacts, options);
  }
}
