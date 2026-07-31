import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class GrantTeamService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getTeamByGrant(idGrant): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/teams/${idGrant}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public saveTeam(grantTeam): Observable<any> {
    let uri = `${this.baseResourceURI}/grant/teams/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, grantTeam, options);
  }
}
