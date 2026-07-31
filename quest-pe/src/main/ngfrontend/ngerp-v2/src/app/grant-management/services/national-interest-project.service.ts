import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { NationalInterestProject } from '../models/NationalInterestProject';

@Injectable({
  providedIn: 'root',
})
export class NationalInterestProjectService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/national-interest-project`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getNationalInterestProjectById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<NationalInterestProject>>(`${this.uri}/${id}`, options);
  }
}
