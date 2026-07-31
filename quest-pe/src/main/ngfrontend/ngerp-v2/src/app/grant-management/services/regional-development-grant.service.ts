import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { TranslateService } from '@ngx-translate/core';
import { RegionalDevelopmentGrant } from '../models/RegionalDevelopmentGrant';
import { Alert } from '../../alerts/models/alert';

@Injectable({
  providedIn: 'root',
})
export class RegionalDevelopmentGrantService extends BaseHttpService {
  uri = `${this.baseResourceURI}/grant/grants/regional-development-grant`;

  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  public getRegionalDevelopmentGrantById(id: number): Observable<any> {
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<RegionalDevelopmentGrant>>(`${this.uri}/${id}`, options);
  }

  public checkForExistingInfrastructureExpenses(id: number): Observable<any> {
    let uri = `${this.uri}/check-expenses/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<RegionalDevelopmentGrant>>(uri, options);
  }

  public updateRegionalDevelopmentGrantInfrastructureRight(
    id: number,
    grantObject: RegionalDevelopmentGrant,
  ): Observable<any> {
    let uri = `${this.uri}/updateInfrastructureRight/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, grantObject, options);
  }
}
