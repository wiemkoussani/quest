import { Injectable } from '@angular/core';
import { BaseHttpService } from './base-http.service';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject, forkJoin } from 'rxjs';
import { TasksService } from 'src/app/tasks/services/tasks.service';
import { CommentListComponent } from '../../forum/components/comment-list/comment-list.component';
import { PostService } from '../../forum/services/post.service';
import { WindowService } from 'window-lib';

@Injectable({
  providedIn: 'root',
})
export class NotificationService extends BaseHttpService {
  public size: number;
  public msgSize: number;
  public chatMessageSize: number;
  public notificationList: any[] = [];
  public user: any;
  public tasksSize: number;
  public alertNotificationsSize: number;
  private tasks = new Subject<any>();
  private msgs = new Subject<any>();
  private alertNotificationsCount = new Subject<any>();
  private chatMessages = new Subject<any>();
  private chatMentions = new Subject<any>();
  public userInactivityUpdate = new Subject<any>();

  constructor(private httpClient: HttpClient, private postService: PostService, private windowService: WindowService) {
    super('');
  }

  public getTasksNumber(): Observable<any> {
    return this.tasks.asObservable();
  }

  public updateTasksNumber(tasksNum: number) {
    this.tasks.next(tasksNum);
  }

  public getMsgNumber(): Observable<any> {
    return this.msgs.asObservable();
  }

  public updateMsgsNumber(msgsNum: number) {
    this.msgs.next(msgsNum);
  }

  public getAlertsNumber(): Observable<any> {
    return this.alertNotificationsCount.asObservable();
  }

  public updateAlertsNumber(msgsNum: number) {
    this.alertNotificationsCount.next(msgsNum);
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
  public getFailedTasks(): Observable<any> {
    let uri = `${this.integrationBaseResourceURI}/affinity/tasks/failed`;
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
    let uri = `${this.baseResourceURI}/notifications/chat/unseen-message-count`;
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
    let uri = `${this.baseResourceURI}/notifications/chat/mark-messages-as-seen`;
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

  public openQuestion(elt: any) {
    this.postService.getPostByCommentId(elt.answer.id).subscribe((res) => {
      console.log(res);
      let data = {
        post: res,
      };
      this.windowService.openWindowDeprecated(CommentListComponent, data).then();
    });
  }
}
