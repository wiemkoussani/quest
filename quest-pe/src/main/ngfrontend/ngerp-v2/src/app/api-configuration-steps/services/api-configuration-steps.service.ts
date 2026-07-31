import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class ApiConfigurationStepsService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  uploadGoogleCredentialsJSONFile(file: File): Observable<any> {
    const formData: FormData = new FormData();
    formData.append('file', file);
    const headers = new HttpHeaders();
    headers.append('Content-Type', 'multipart/form-data');
    let uri = `${this.baseResourceURI}/api-configuration/google/credentials`;

    return this.httpClient.post(uri, formData, { headers });
  }
  uploadGoogleContactCredentialsJSONFile(file: File): Observable<any> {
    const formData: FormData = new FormData();
    formData.append('file', file);
    const headers = new HttpHeaders();
    headers.append('Content-Type', 'multipart/form-data');
    let uri = `${this.baseResourceURI}/api-configuration/google/contact/credentials`;

    return this.httpClient.post(uri, formData, { headers });
  }

  activateGoogleContactApi(): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/contact`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  configureZoomApi(zoomCredentials: any): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/zoom`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, zoomCredentials, options);
  }
  saveZoomCredentials(zoomCredentials: any): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/save/zoom/credentials`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, zoomCredentials, options);
  }

  configureMicrosoftApi(microsoftCredentials: any): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/microsoft`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, microsoftCredentials, options);
  }
  saveMicrosoftCredentials(microsoftCredentials: any): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/save/microsoft/credentials`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, microsoftCredentials, options);
  }
  getGoogleCalendarsUrl(): Observable<any> {
    let uri = `${this.baseResourceURI}/calendars/google/url`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
  saveGoogleCredentials(file: File, configName: string): Observable<any> {
    const formData: FormData = new FormData();
    formData.append('file', file);
    formData.append('configName', configName);
    const headers = new HttpHeaders();
    headers.append('Content-Type', 'multipart/form-data');
    let uri = `${this.baseResourceURI}/api-configuration/save/google/credentials`;

    return this.httpClient.post(uri, formData, { headers });
  }

  public getCalendarsOptionsPerConfiguration(calendarConfiguration: any, calendarAPIProvider): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/configuration/calendars`;
    let options = { ...this.options };
    let params: any = { calendarAPIProvider };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, calendarConfiguration, options);
  }
  public authorizeGoogleCalendar(configuration): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/calendar`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }
  public authorizeGoogle(configuration): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/authorize/google`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }
  public checkConfigNameExists(configName): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/check/config/existance`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = { configName };
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  public authorizeGoogleDrive(configuration): Observable<any> {
    let uri = `${this.baseResourceURI}/api-drive/authorize/google/drive`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }

  public getDocumentsOptionsPerConfiguration(calendarConfiguration: any, calendarAPIProvider): Observable<any> {
    let uri = `${this.baseResourceURI}/api-drive/configuration/documents`;
    let options = { ...this.options };
    let params: any = { calendarAPIProvider };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, calendarConfiguration, options);
  }

  public downloadDocumentsFromDrive(selectFilesToDownload): Observable<any> {
    let uri = `${this.baseResourceURI}/api-drive/download`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, selectFilesToDownload, options);
  }
  public authorizeGoogleContact(configuration): Observable<any> {
    let uri = `${this.baseResourceURI}/api-configuration/contact`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.params = {};
    return this.httpClient.post<Observable<any>>(uri, configuration, options);
  }
}
