import { Injectable } from '@angular/core';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class TeamService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getDealTeamParametersByOffice(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/deal-teams/default`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(`${uri}?id=${id}`, options);
  }
}
