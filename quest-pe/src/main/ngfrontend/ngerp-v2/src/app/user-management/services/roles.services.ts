import { Injectable } from '@angular/core';
import { Observable, forkJoin } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { Role } from 'models-lib';
import { RoleType } from '../models/role-type.enum';

@Injectable()
export class RolesService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public getRole(roleType: RoleType): Observable<any> {
    let uri = `${this.baseResourceURI}/roles`;
    let options = { ...this.options };
    let params: any = {};
    params.roleType = roleType;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getRoleById(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(`${uri}/${id}`, options);
  }
  public getOperations(): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/operations`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCommitteeOperationsMap(): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/operations/committees/map`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getMetricOperationsMap(): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/operations/metrics/map`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public getCommitteeOperations(): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/operations/committees`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  getAllOperations(): Observable<any> {
    return forkJoin(this.getOperations(), this.getCommitteeOperationsMap());
  }
  public getUserRole(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  public postNewRole(role: Role): Observable<any> {
    let uri = `${this.baseResourceURI}/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, role, options);
  }
  public putRole(role: Role): Observable<any> {
    let uri = `${this.baseResourceURI}/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, role, options);
  }
  public disableRoles(role: any): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/disable`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, role, options);
  }

  public putUpdateUserRole(user: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, options);
  }

  getParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/roles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getUserParameters(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/users`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  getAllStaticRoles(): Observable<any> {
    let uri = `${this.baseResourceURI}/roles/static`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }
}
