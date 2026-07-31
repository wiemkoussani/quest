import { Component, OnDestroy, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { MessageService, SelectItem } from 'primeng/api';
import { LARGE } from 'utils-lib';
import { INTRO_CONFIG_ADMINISTRATION, Window, WindowConfigService, WindowService } from 'window-lib';
import { isNil } from 'lodash';
import { ADD_ALERT_CONFIG, NOTIFICATION_STATUS } from '../../alerts-config';
import { AlertNotification } from '../../models/alert-notification';
import { AlertStateEnum } from '../../models/alert-state.enum';
import { AlertStatusEnum } from '../../models/alert-status.enum';
import { GenericAlertTypeEnum } from '../../models/generic-alert-type.enum';
import { AlertsService } from '../../services/alerts.service';
import { AddAlertComponent } from '../add-alert/add-alert.component';
import { AlertNotificationDetailsComponent } from '../alert-notification-details/alert-notification-details.component';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-alert-notification',
  templateUrl: './alert-notification.component.html',
  styleUrls: ['./alert-notification.component.css'],
})
export class AlertNotificationComponent extends Window implements OnInit, OnDestroy {
  notifications: AlertNotification[];
  notificationStates: SelectItem[] = NOTIFICATION_STATUS;
  selectedState: SelectItem;
  currentPage: number = 1;
  canViewMore: boolean = true;
  readonly PAGE_SIZE: number = 2 * Object.keys(GenericAlertTypeEnum).length;
  hasUpdateAccess: boolean = true;

  constructor(
    private alertService: AlertsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
  ) {
    super();
    this.notifications = [];
    this.selectedState = this.notificationStates[0];
  }

  ngOnInit(): void {
    this.getAllNotifications(AlertStateEnum.ALL);
    this.subscribeToWindowCloseEvent();
  }

  getAllNotifications(state: AlertStateEnum, page?: number) {
    this.alertService.getAllNotifications(state, isNil(page) ? this.currentPage : page).subscribe((res) => {
      if ((isNil(page) ? this.currentPage : page) == 1) {
        this.notifications = [...res];
        this.canViewMore = true;
        this.sortNotificationByCreationDate(this.notifications);
      } else {
        this.notifications = this.notifications.slice(0, (this.currentPage - 1) * this.PAGE_SIZE);
        this.notifications.push(...res);
        this.canViewMore = res.length != 0;
        this.sortNotificationByCreationDate(this.notifications);
      }
    });
  }
  sortNotificationByCreationDate(notifications) {
    notifications.sort((a, b) => {
      const dateA = new Date(a.creationDate).getTime();
      const dateB = new Date(b.creationDate).getTime();
      return dateB - dateA;
    });
  }

  notificationTypeToString(notificationType: GenericAlertTypeEnum, title?): string {
    if (GenericAlertTypeEnum.RECEIVABLE == notificationType) {
      return title || GenericAlertTypeEnum.toString(notificationType);
    }
    return GenericAlertTypeEnum.toString(notificationType);
  }

  showMoreOptionOverlay(event, moreOptions, notification) {
    event.stopPropagation();
    moreOptions.notification = notification;
    moreOptions.toggle(event);
  }

  getNbOfDaysRemaining(dueDate: number) {
    var diff = new Date(dueDate).getTime() - new Date().getTime();
    var diffDays = Math.ceil(diff / (1000 * 3600 * 24));
    return diffDays > 0 ? diffDays : 0;
  }

  getDetails(notification: AlertNotification) {
    this.alertService.getNotificationDetails(notification.id, notification.genericType).subscribe((res) => {
      this.windowService
        .openWindowDeprecated(
          AlertNotificationDetailsComponent,
          { notification: res, alertNotification: notification, notificationType: notification.genericType },
          this.windowConfigService.createConfig(LARGE, this.notificationTypeToString(notification.genericType)),
        )
        .then((window) =>
          window.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Changes saved successfully',
            );
            this.getAllNotifications(this.selectedState.value);
          }),
        );
    });
  }

  markAsReadAndSeen(notification: AlertNotification) {
    this.alertService.markAsReadAndSeen(notification.id).subscribe();
  }

  getNotificationsByStatus(status) {
    this.currentPage = 1;
    this.canViewMore = true;
    this.selectedState = this.notificationStates.filter((item) => item.value == status)[0];
    this.getAllNotifications(this.selectedState.value, this.currentPage);
  }

  isActiveState(state): boolean {
    return state == this.selectedState.value;
  }

  isUnreadNotification(notification: AlertNotification): boolean {
    return notification.status == AlertStatusEnum.UNSEEN && notification.state == AlertStateEnum.UNREAD;
  }

  changeNotificationState(notification: AlertNotification) {
    if (this.isUnreadNotification(notification)) {
      notification.status = AlertStatusEnum.SEEN;
      notification.state = AlertStateEnum.READ;
      this.markAsReadAndSeen(notification);
    }
  }

  changeState(notification: AlertNotification) {
    this.alertService
      .modifyNotificationState(notification.id, AlertStateEnum.toOpposite(notification.state))
      .subscribe(() => {
        notification.state = AlertStateEnum.toOpposite(notification.state);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Changes saved successfully',
        );
        this.getAllNotifications(this.selectedState.value);
      });
  }

  discard(notification: AlertNotification) {
    this.alertService.modifyNotificationStatus(notification.id, AlertStatusEnum.DISCARDED).subscribe(() => {
      this.notifications.splice(this.notifications.indexOf(notification), 1);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Changes saved successfully',
      );
    });
  }

  subscribeToWindowCloseEvent() {
    this.reference.defaultClose.subscribe(() => {
      var notificationToBeModifiedList: AlertNotification[] = this.notifications.filter(
        (notif) => notif.status == AlertStatusEnum.UNSEEN && notif.state == AlertStateEnum.UNREAD,
      );
      notificationToBeModifiedList.forEach((notif) => {
        this.markAsReadAndSeen(notif);
      });
    });
  }

  ngOnDestroy(): void {
    this.reference.defaultClose.unsubscribe();
  }

  viewMore() {
    this.currentPage++;
    this.getAllNotifications(this.selectedState.value, this.currentPage);
  }

  addAlert() {
    let windowConf = { ...ADD_ALERT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addAlert;
    let title: string;
    let data = { isGlobal: true, alert: null };
    this.translateService.get('ALERT.ALERTS').subscribe((translation) => {
      title = translation.ADD_ALERT;
    });
    this.windowService
      .openWindowDeprecated(AddAlertComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {});
      });
  }
  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  onTabChange(event: any): void {
    const tabIndex = event.index;
    if (tabIndex === 0) {
      this.getNotificationsByStatus('ALL');
    } else if (tabIndex === 1) {
      this.getNotificationsByStatus('UNREAD');
    } else if (tabIndex === 2) {
      this.getNotificationsByStatus('READ');
    }
  }
}
