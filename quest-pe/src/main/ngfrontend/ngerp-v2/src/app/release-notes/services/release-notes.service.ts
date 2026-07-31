import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';

@Injectable({
  providedIn: 'root',
})
export class ReleaseNotesService extends BaseHttpService {
  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getDeltas(): Observable<any> {
    let uri = `${this.baseResourceURI}/release-notes/build/deltas`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public getTags(): Observable<any> {
    let uri = `${this.baseResourceURI}/release-notes/build/tags`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<any>(uri, options);
  }

  public saveBuild(build): Observable<any> {
    let uri = `${this.baseResourceURI}/release-notes/build`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, build, options);
  }

  public saveCommit(commit): Observable<any> {
    let uri = `${this.baseResourceURI}/release-notes/commit`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, commit, options);
  }

  mergeBuildWithRecentOne(id) {
    let uri = `${this.baseResourceURI}/release-notes/build/merge/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<any>(uri, options);
  }
}
