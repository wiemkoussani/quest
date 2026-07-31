import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { TeamManagement } from 'models-lib';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class OtherTeamService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  saveTeams(team: TeamManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/other-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, team, options);
  }

  deleteTeam(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/other-teams/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }

  getTeamList(): Observable<any> {
    let uri = `${this.baseResourceURI}/other-teams`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  emailValidation(email: string): Observable<any> {
    let uri = `${this.baseResourceURI}/other-teams/validate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, email, options);
  }
}
