import { Injectable } from '@angular/core';
import { BaseHttpService } from 'src/app/utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { ChatMessage } from '../models/chat-msg';
import { Observable, noop } from 'rxjs';
import { PageQuery } from 'models-lib';
import { isNil } from 'lodash';
import { ResultWrapper } from 'src/app/utils/models/result-wrapper.model';
import { ChatMessageGrid } from '../models/chat-msg-grid';
import { TranslateService } from '@ngx-translate/core';
import { TableConfig } from '../chat-config';

@Injectable({
  providedIn: 'root',
})
export class ChatService extends BaseHttpService {
  constructor(private httpClient: HttpClient, private translate: TranslateService) {
    super('');
  }
  getOutboxMsgTableColumns = () => {
    return TableConfig.getOutboxMsgTableColumns(this.translate);
  };

  public sendMessage(message: ChatMessage): Observable<any> {
    let uri = `${this.baseResourceURI}/chat/send-message`;
    let options: any = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.post<Observable<any>>(uri, message, options);
  }

  loadOutboxMsg = (pageRequested: PageQuery): Observable<any> => {
    let uri = `${this.baseResourceURI}/chat/outbox-message`;
    let options = { ...this.options };
    let params: any = {};
    params.itemPerPage = pageRequested.pageSize;
    params.page = pageRequested.pageNumber;

    !isNil(pageRequested.sortField) ? (params.sortField = pageRequested.sortField) : noop();
    if (!isNil(pageRequested.sortOrder)) {
      params.order = pageRequested.sortOrder == 1 ? 'ASC' : 'DESC';
    }
    !isNil(pageRequested.groupByField) ? (params.groupByField = pageRequested.groupByField) : noop();
    !isNil(pageRequested.searchTerm) ? (params.searchTerm = pageRequested.searchTerm) : noop();

    options.params = params;
    options.withCredentials = true;
    return this.httpClient.get<ResultWrapper<any>>(uri, options);
  };

  loadInboxManualTasks = (): Observable<any> => {
    let uri = `${this.baseResourceURI}/chat/inbox-message`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<ResultWrapper<ChatMessageGrid>>(uri, options);
  };
}
