import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { PageQuery } from 'models-lib';
import { Observable } from 'rxjs';
import { TableColumnEditorBackendService } from 'src/app/table/services/table-column-editor-backend.service';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { TableConfig } from './imap-config.config';
import { ImapConfig } from '../../models/ImapConfig';

@Injectable({
  providedIn: 'root',
})
export class ImapConfigService extends BaseHttpService {
  constructor(
    private httpClient: HttpClient,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    super('');
  }

  getConfigurationsList = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/imap-config/configurations`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, options);
  };

  getConfigTableColumns = () => {
    let tableColumns = TableConfig.getConfigsTableColumns();
    return tableColumns;
  };

  saveConfig(config: ImapConfig) {
    let uri = `${this.baseResourceURI}/imap-config/save/configuration`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, config, options);
  }
  getDefaultConfig() {
    let uri = `${this.baseResourceURI}/imap-config/default/configuration`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  deleteConfig(itemId) {
    let uri = `${this.baseResourceURI}/imap-config/delete/configuration/`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri + itemId, options);
  }
}
