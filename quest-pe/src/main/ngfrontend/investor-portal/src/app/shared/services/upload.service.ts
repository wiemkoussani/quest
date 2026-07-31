import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient, HttpEvent, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';

@Injectable()
export class UploadService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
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
    // let options = {...this.options};
    // options.withCredentials = true;
    let formdata: FormData = new FormData();

    formdata.append('file', file);
    const req = new HttpRequest('POST', uri, formdata, {
      withCredentials: true,
    });
    return this.httpClient.request(req);
  }
}
