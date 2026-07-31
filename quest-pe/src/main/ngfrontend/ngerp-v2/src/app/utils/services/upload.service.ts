import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';
import { INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { REVISIONS_LIST_CONFIG } from '../config/audits.config';
import { RevisionsListComponent } from '../components/revisions-list/revisions-list.component';

@Injectable()
export class UploadService extends BaseHttpService {
  constructor(
    private httpClient: HttpClient,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    super('');
  }

  downloadFile(fileId): Observable<any> {
    let uri = `${this.baseResourceURI}/files/download/`;
    let options = { ...this.options };
    options.withCredentials = true;
    options.responseType = 'blob';
    return this.httpClient.get<any>(uri + fileId, options);
  }

  uploadFile(file, isPrivate?: boolean): Observable<HttpEvent<{}>> {
    isPrivate = !isNil(isPrivate) ? isPrivate : false;
    let uri = `${this.baseResourceURI}/files/upload/${isPrivate}`;
    let formdata: FormData = new FormData();
    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }

  viewHistory(document?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: document, entityName: 'Document' };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
}
