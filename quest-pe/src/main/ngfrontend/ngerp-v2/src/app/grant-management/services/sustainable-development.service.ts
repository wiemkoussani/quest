import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { SustainableDevelopment } from '../models/SustainableDevelopment';

@Injectable({
  providedIn: 'root',
})
export class SustainableDevelopmentService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/sustainable-development`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getSustainableDevelopmentById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<SustainableDevelopment>>(`${this.uri}/${id}`, options);
  }
}
