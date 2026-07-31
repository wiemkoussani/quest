import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../services/base-http.service';
@Injectable({
  providedIn: 'root',
})
export class OutlookContactService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getOutlookContacts(contactConfiguration: any): Observable<OutlookContact[]> {
    return this.httpClient.post<OutlookContact[]>(
      `${this.baseResourceURI}/outlook/contacts/import/list`,
      contactConfiguration,
    );
  }

  saveContacts(contacts: OutlookContact[], contactConfigurationId): Observable<any> {
    let params: any = { thirdPartyConfigurationId: contactConfigurationId };
    let options = { ...this.options };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(`${this.baseResourceURI}/microsoft/outlook/save`, contacts, options);
  }
  configureMicrosoftApi(microsoftCredentials: any): Observable<any> {
    let uri = `${this.baseResourceURI}/microsoft/outlook`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, microsoftCredentials, options);
  }

  checkContactsDuplicateNames(contacts: OutlookContact[]): Observable<any> {
    return this.httpClient.post(`${this.baseResourceURI}/microsoft/check/names-duplication`, contacts);
  }
}
export interface OutlookContact {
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
  profilePicturePath: string;
  selected: boolean;
}
