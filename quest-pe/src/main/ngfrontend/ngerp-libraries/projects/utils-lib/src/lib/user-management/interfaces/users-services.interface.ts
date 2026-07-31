import { Observable } from 'rxjs';
import { UserManagement, PageQuery } from 'models-lib';

export interface UsersServiceInterface {
  getUserList(page: number, itemsPerPage: number): Observable<any>;
  postUser(user: UserManagement): Observable<any>;
  deleteUser: (id: number) => Observable<{}>;
  getUser(): Observable<any>;
  getCurrentUser(): Observable<any>;
  getCurrentUserProfile: () => Observable<any>;
  getUserById(userId: number): Observable<any>;
  addUser(user: UserManagement): Observable<any>;
  putlockUser(user: any): Observable<any>;
  verifieUserExistence(id: number): Observable<any>;
  roleNameValidation(data: String): Observable<any>;
  emailValidation(data: String): Observable<any>;
  userNameValidation(data: String): Observable<any>;
  getUserPosition(): Observable<any>;
  checkValidUserEmail(data: String): Observable<any>;
  checkJointsOnDelete: (id: number) => Observable<any>;
  getUserLogList(userId: number, page: number, itemsPerPage: number): Observable<any>;
  loadUserPage: (requestedPage: PageQuery) => Observable<any>;
  senNewCredentials(user: UserManagement): Observable<any>;
  getUsersTableColumns: () => Observable<any>;
  getActiveUsers(): Observable<any>;
}
