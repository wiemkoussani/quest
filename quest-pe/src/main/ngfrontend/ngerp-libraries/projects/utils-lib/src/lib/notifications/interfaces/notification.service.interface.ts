import { Observable } from 'rxjs';

export interface NotificationServiceInterface {
  getTasksNumber(): Observable<any>;
  updateTasksNumber(tasksNum: number);
  getMsgNumber(): Observable<any>;
  updateMsgsNumber(msgsNum: number);
  getChatMessagesNumber(): Observable<any>;
  updateChatMessagesNumber(messagesNumber: number);
  getNotifications(): Observable<any>;
  getFailedTasks(): Observable<any>;
  getPartialNotifications(): Observable<any>;
  deleteNotifications(id: number): Observable<any>;
  constructUsername(): string;
  getUnseenNotificationCount(): Observable<any>;
  markNotificationsAsSeen(): Observable<any>;
  getUnseenMessageCount(): Observable<any>;
  getUnseenChatMessageCount(): Observable<any>;
  markMessagesAsSeen(): Observable<any>;
  markChatMessagesAsSeen(): Observable<any>;
  getPartialUnseenNotifications(): Observable<any>;
  getNewAnswerCount(): Observable<any>;
  getNewUserMentionCount(): Observable<any>;
  getUnseenChatMentionCount(): Observable<any>;
  getChatMentionsNumber(): Observable<any>;
  openQuestion(elt: any);
}
