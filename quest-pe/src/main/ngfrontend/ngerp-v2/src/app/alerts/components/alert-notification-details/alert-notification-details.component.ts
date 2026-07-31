import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { AlertStatusEnum } from '../../models/alert-status.enum';
import { AlertsService } from '../../services/alerts.service';
import { AlertStateEnum } from '../../models/alert-state.enum';

@Component({
  selector: 'app-alert-notification-details',
  templateUrl: './alert-notification-details.component.html',
  styleUrls: ['./alert-notification-details.component.css'],
})
export class AlertNotificationDetailsComponent extends Window implements OnInit {
  constructor(private alertService: AlertsService) {
    super();
  }

  ngOnInit(): void {}

  cancel() {
    this.closeEvent.emit();
  }

  modifyState() {
    this.alertService
      .modifyNotificationState(this.data.notification.id, AlertStateEnum.toOpposite(this.data.notification.state))
      .subscribe((res) => {
        this.dataChangeEvent.emit();
        this.cancel();
      });
  }

  discard() {
    this.alertService.modifyNotificationStatus(this.data.notification.id, AlertStatusEnum.DISCARDED).subscribe(() => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  getLabelAction(): string {
    return this.data.notification.state == AlertStateEnum.READ ? 'Mark as unread' : 'Mark as read';
  }

  getDescription() {
    if (this.data.notificationType == 'AFRICINVEST_RULE_ALERT') {
      if (this.data.alertNotification.relatedTo != null && this.data.alertNotification.relatedTo.length > 1) {
        return this.data.alertNotification.relatedTo[1].name;
      }
    } else {
      return this.data.notification.description;
    }
  }
}
