import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageQuery } from 'models-lib';
import { BehaviorSubject, Observable } from 'rxjs';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { TableConfig } from './external-calendars-configurations-list.config';
import { TableColumnEditorBackendService } from 'src/app/table/services/table-column-editor-backend.service';

@Injectable({
  providedIn: 'root',
})
export class ExternalCalendanrsService extends BaseHttpService {
  provider;

  constructor(
    private httpClient: HttpClient,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }
  saveGooglePickedCalendar(externalGoogleCalendar: any, provider: string): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars`;
    let options = { ...this.options };
    let params: any = { provider };
    params.name = name;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, externalGoogleCalendar, options);
  }

  getPickedCalendarList(): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars`;
    let options = { ...this.options };
    let params: any = {};
    params.name = name;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri);
  }
  getExternalCalendarsChoices(): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars`;
    let options = { ...this.options };
    let params: any = {};
    params.name = name;
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri);
  }
  getConfigurationsListPerProvider(provider: string): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars/configurations`;
    let options = { ...this.options };
    let params: any = { provider };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }

  getCalendarsListPerConfiguration(configuration: any, provider: string): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars/configuration/calendars`;
    let options = { ...this.options };
    let params: any = { provider };
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, configuration, options);
  }

  savePickedCalendar(calendarConfiguration: any) {
    let uri = `${this.baseResourceURI}/external-calendars/save/picked/calendar`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, calendarConfiguration, options);
  }

  getConfigurationsList = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/external-calendars/configurations-list/${this.provider}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  };

  getCalendarsConfigTableColumns = () => {
    let tableColumns = TableConfig.getConfigsTableColumns();
    return tableColumns;
  };

  getPickdedCalendarsList = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/external-calendars/picked-calendars-list/${this.provider}`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  };

  getCalendarsTableColumns = () => {
    let tableColumns = TableConfig.getPickedColumnsTableColumns();
    return tableColumns;
  };

  getConfigurationsOptionsList(): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars/configurations-list`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public checkCalendarNameExists(configName): Observable<any> {
    let uri = `${this.baseResourceURI}/external-calendars/check/calendar/existence`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = { name: configName };
    options.params = params;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public updatePickedCalendar(calendar: any) {
    let uri = `${this.baseResourceURI}/external-calendars/update/picked/calendar`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, calendar, options);
  }
  public deleteExternalCalendar(id) {
    let uri = `${this.baseResourceURI}/external-calendars/delete/picked/calendar/`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.delete(uri + id, options);
  }
  public deleteExternalAccount(id) {
    let uri = `${this.baseResourceURI}/external-calendars/delete/account/`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.delete(uri + id, options);
  }
  public updateExternalAccount(account: any) {
    let uri = `${this.baseResourceURI}/external-calendars/update/external/account`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post(uri, account, options);
  }
}
