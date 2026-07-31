import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { ComparatorConfiguration } from '../models/comparator-configuration';

@Injectable({
  providedIn: 'root',
})
export class ComparatorService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  getCompanies(category: string, comparatorFilter: any): Observable<any> {
    let uri = `${this.baseResourceURI}/comparator/${category}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, comparatorFilter, options);
  }

  saveComparatorConfiguration(configuration: ComparatorConfiguration): Observable<any> {
    let uri = `${this.baseResourceURI}/comparator/configurations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post(uri, configuration, options);
  }

  getConfigurationByCategory(category: string): Observable<any> {
    let uri = `${this.baseResourceURI}/comparator/configurations/${category}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get(uri, options);
  }
}
