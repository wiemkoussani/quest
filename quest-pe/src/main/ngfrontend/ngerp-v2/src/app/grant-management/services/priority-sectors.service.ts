import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { PrioritySectors } from '../models/PrioritySectors';

@Injectable({
  providedIn: 'root',
})
export class PrioritySectorsService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/priority-sectors`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getPrioritySectorsById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<PrioritySectors>>(`${this.uri}/${id}`, options);
  }
}
