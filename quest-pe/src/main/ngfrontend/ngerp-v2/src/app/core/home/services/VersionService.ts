import { Injectable, Version } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BaseHttpService } from '../../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class VersionService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  getVersion(): Observable<any> {
    let uri = `${this.baseResourceURI}/version/number`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
}
