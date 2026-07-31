import { TranslateService } from '@ngx-translate/core';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, noop } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { UserManagement, PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { TableConfig } from '../user-management.config';

@Injectable()
export class UsersService extends BaseHttpService {
  constructor(private http: HttpClient, private translateService: TranslateService) {
    super('');
  }

  ruleId = -1;
  public getUserList(page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users`;

    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }
  public postUser(user: UserManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, options);
  }
  public deleteUser = (id: number): Observable<{}> => {
    let uri = `${this.baseResourceURI}/users/`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.delete(uri + id, options);
  };
  public getUser(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getCurrentUser(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/current`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public getCurrentUserProfile = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/users/profiles/current-user`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    options.withCredentials = true;
    return this.http.get(uri, options);
  };
  public getUserById(userId: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users/${userId}`;
    let options = { ...this.options };
    let params: any = {};
    if (userId != null) params.userId = userId;
    options.params = params;
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  public addUser(user: UserManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, user, options);
  }
  public putlockUser(user: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/lock`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, options);
  }
  public verifieUserExistence(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users/check/existence/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  }
  public roleNameValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/users/roles/validate/role-name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }
  public emailValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/company-portal/validate-mail`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }
  public userNameValidation(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/users/validate-name`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  public getUserPosition(): Observable<any> {
    let uri = `${this.baseResourceURI}/parameters/positions-types`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<any>(uri, options);
  }

  public checkValidUserEmail(data: String): Observable<any> {
    let uri = `${this.baseResourceURI}/users/validate-mail`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, data, options);
  }

  public checkJointsOnDelete = (id: number): Observable<any> => {
    let uri = `${this.baseResourceURI}/users/check-entity-joints/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get(uri, options);
  };

  public getUserLogList(userId: number, page: number, itemsPerPage: number): Observable<any> {
    let uri = `${this.baseResourceURI}/users/${userId}/log-info`;
    let options = { ...this.options };
    options.withCredentials = true;
    let params: any = {};
    if (page != null) {
      params.page = page;
    }
    if (itemsPerPage != null) {
      params.itemPerPage = itemsPerPage;
    }
    options.params = params;
    return this.http.get<Observable<any>>(uri, options);
  }

  loadUserPage = (requestedPage: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/users/page`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    !isNil(requestedPage.sortField) ? (params.sortField = requestedPage.sortField) : noop();
    if (!isNil(requestedPage.sortOrder)) {
      params.order = requestedPage.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(requestedPage.groupByField) ? (params.groupByField = requestedPage.groupByField) : noop();
    !isNil(requestedPage.searchTerm) ? (params.searchTerm = requestedPage.searchTerm) : noop();
    params.ruleId = this.ruleId;
    options.params = params;

    options.withCredentials = true;
    return this.http.get<any[]>(uri, options);
  };

  sendNewCredentials(user: UserManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/users/profiles/credentials`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.put<Observable<any>>(uri, user, options);
  }
  getUsersTableColumns = () => {
    return TableConfig.getUsersTableColumns(this.translateService);
  };

  getActiveUsers(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/active`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }

  delegateAIUserOwnership(ownerDelegation: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/ownership/delegate`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, ownerDelegation, options);
  }

  checkOwnershipDeletable(ownerDelegation: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/ownership/check`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, ownerDelegation, options);
  }

  deleteOwnership(ownerDelegation: any): Observable<any> {
    let uri = `${this.baseResourceURI}/users/ownership/delete`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<any>(uri, ownerDelegation, options);
  }
  isMultipleSubSidiary(): Observable<any> {
    let uri = `${this.baseResourceURI}/users/active/sub-sidiary`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.get<Observable<any>>(uri, options);
  }
  toggleUserStatus(user: UserManagement): Observable<any> {
    const uri = `${this.baseResourceURI}/users/disable`;
    const options = { ...this.options };
    options.withCredentials = true;

    return this.http.put(uri, [user], options);
  }
  addOktaUser(user: UserManagement): Observable<any> {
    let uri = `${this.baseResourceURI}/users/okta`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.http.post<Observable<any>>(uri, user, options);
  }
}
