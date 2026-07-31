import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { Observable } from 'rxjs';
import { DisplayConfig } from '../models/display-config';

@Injectable()
export class DisplayConfigService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }
  public getDisplayConfiguration(): Observable<any> {
    let uri = `${this.baseResourceURI}/display-config`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public addDisplayConfiguration(displayConfig: DisplayConfig) {
    let uri = `${this.baseResourceURI}/display-config`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<DisplayConfig>>(uri, displayConfig, options);
  }
  public updateDisplayConfiguration(displayConfig: DisplayConfig) {
    let uri = `${this.baseResourceURI}/display-config`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<DisplayConfig>>(uri, displayConfig, options);
  }
}
