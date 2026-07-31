import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TrackedListsComponent } from '../components/tracked-lists/tracked-lists.component';
import { TrackedList } from '../model/tracked_list';
import { AffinityUser } from '../model/affinity-user';

@Injectable({
  providedIn: 'root',
})
export class AffinityService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getTrackedLists(): Observable<any> {
    let uri = 'http://51.83.46.250:8088/affinity/trackedLists';
    // let uri ="http://localhost:8888/affinity/trackedLists" ;
    let options = { ...this.options };
    //options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public saveTrackedList(list: TrackedList): Observable<any> {
    let uri = 'http://51.83.46.250:8088/affinity/TrackedList';
    //let uri = "http://localhost:8888/affinity/TrackedList";
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, list, options);
  }

  public getFund(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/funds/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri + id, options);
  }

  public getFailedTasks(): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/tasks/failed`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public retryFailedTask(task: any): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/tasks/failed/retry`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, task, options);
  }

  public getAffinityUserLists(): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public saveAffinityUser(user: AffinityUser): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, user, options);
  }

  public saveAffinityUserList(users: AffinityUser[]): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/users/list`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, users, options);
  }

  public deleteAffinityUser(id: number): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete<Observable<any>>(uri + id, options);
  }
}
