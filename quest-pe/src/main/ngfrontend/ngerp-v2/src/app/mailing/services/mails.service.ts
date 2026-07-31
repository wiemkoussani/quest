import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageQuery } from 'models-lib';
import { BaseHttpService } from '../../utils/services/base-http.service';
import { MailInjector } from './mail-injector.service';

@Injectable({ providedIn: 'root' })
export class MailsService extends BaseHttpService {
  currentUserId: number;
  userId: number;
  userType: string;
  constructor(private http: HttpClient, private mailInjector: MailInjector) {
    super('');
  }

  loadMailHistoriesPage = (requestedPage: PageQuery): Observable<any> => {
    this.mailInjector.getUserId().subscribe((userId) => (this.userId = userId));
    this.mailInjector.getUserType().subscribe((userType) => (this.userType = userType));
    let uri = `${this.baseResourceURI}/mail-reporter`;
    let options = { ...this.options };
    let params: any = {};
    options.params = params;
    params.itemPerPage = requestedPage.pageSize;
    params.page = requestedPage.pageNumber;
    options.withCredentials = true;
    this.currentUserId = this.userId;
    options.params['mailReceiverId'] = this.userId;
    options.params['mailReceiverType'] = this.userType;
    return this.http.get<any[]>(uri, options);
  };
}
