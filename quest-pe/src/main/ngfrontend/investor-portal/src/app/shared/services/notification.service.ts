import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject, forkJoin } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class NotificationService extends BaseHttpService {
  public size: number;
  public msgSize: number;
  public chatMessageSize: number;
  public notificationList: any[] = [];
  public user: any;
  private msgs = new Subject<any>();
  private chatMessages = new Subject<any>();
  private chatMentions = new Subject<any>();

  constructor(private httpClient: HttpClient) {
    super('');
  }

  public getMsgNumber(): Observable<any> {
    return this.msgs.asObservable();
  }

  public updateMsgsNumber(msgsNum: number) {
    this.msgs.next(msgsNum);
  }

  public getChatMessagesNumber(): Observable<any> {
    return this.chatMessages.asObservable();
  }

  public updateChatMessagesNumber(messagesNumber: number) {
    this.chatMessages.next(messagesNumber);
  }

  public getNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public getPartialNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/partial`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  public deleteNotifications(id: number): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/${id}`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.delete<Observable<any>>(uri, options);
  }

  public constructUsername(): string {
    return this.user ? `${this.user.firstName} ${this.user.lastName}` : '';
  }

  getUnseenNotificationCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/unseen-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  markNotificationsAsSeen(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/mark-as-seen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.patch<Observable<any>>(uri, options);
  }

  getUnseenMessageCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/unseen-message-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getUnseenChatMessageCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/chat/investor/unseen-message-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  markMessagesAsSeen(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/mark-messages-as-seen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.patch<Observable<any>>(uri, options);
  }
  markChatMessagesAsSeen(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/chat/investor/mark-messages-as-seen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.patch<Observable<any>>(uri, options);
  }
  getPartialUnseenNotifications(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/partial/unseen`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getNewAnswerCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/forum/answers-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }
  getNewUserMentionCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/forum/user-mentions-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getUnseenChatMentionCount(): Observable<any> {
    let uri = `${this.baseResourceURI}/notifications/chat/unseen-mentions-count`;
    let options = { ...this.options };
    options.withCredentials = true;
    return this.httpClient.get<Observable<any>>(uri, options);
  }

  getChatMentionsNumber(): Observable<any> {
    return this.chatMentions.asObservable();
  }
}
