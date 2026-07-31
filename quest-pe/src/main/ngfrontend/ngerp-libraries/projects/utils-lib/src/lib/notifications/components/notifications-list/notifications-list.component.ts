import { Component, Inject, OnInit } from '@angular/core';
import { MessageService, SelectItem } from 'primeng/api';
import { NotificationServiceInterface } from '../../interfaces/notification.service.interface';
import { NotificationStatusEnum } from 'models-lib';
import { globalMessageServiceInterface } from '../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-notifications-list',
  templateUrl: './notifications-list.component.html',
  styleUrls: ['./notifications-list.component.css'],
})
export class NotificationsListComponent implements OnInit {
  date: Date = new Date();
  list: any[] = [];
  failedTaskList: any[] = [];
  types: SelectItem[];
  idAnswer: number;
  typeGroup: SelectItem[];
  selectedType: string[] = ['All'];
  selectedTypeGroup: string[] = [''];
  constructor(
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('NotificationService') public notificationService: NotificationServiceInterface,
    @Inject('TranslateService') public translateService: any,
  ) {}

  ngOnInit() {
    this.types = [
      { label: 'All', value: 'All' },
      { label: 'Read', value: 'Read' },
      { label: 'Unread', value: 'Unread' },
    ];
    this.typeGroup = [{ label: 'Mark group as read', value: 'Mark group as read', icon: 'icon-btn-mark' }];
    // this.getAllNotification();
    this.notificationService.getNotifications().subscribe((notification) => {
      this.list = notification.sort((a, b) => b.date - a.date);
    });
  }

  /* getAllNotification(){
    this.notificationService.getAllNotifications().subscribe(
      (notification) => {
        console.log(notification)
        this.list = notification[0];
        this.failedTaskList=notification[1];
        console.log("failed task==>",notification[1])
      }
    );
  } */
  delete(item: any) {
    var index = this.list.indexOf(item);
    this.list.splice(index, 1);
    this.notificationService.deleteNotifications(item.id).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Notification deleted',
        'Success',
      );
    });
  }
}
