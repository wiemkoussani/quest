import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { MessageService } from 'primeng/api';
import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { isNil } from 'lodash';

@Injectable({
  providedIn: 'root',
})
export class GlobalMessageService {
  constructor(private translateService: TranslateService, private messageService: MessageService) {}

  NotificationPopupGenerator(status: NotificationStatusEnum, type: NotificationTypeEnum, entity: EntityEnum) {
    let entityName: string = this.separateCapitalLetters(entity);
    this.translateService.get('COMMON').subscribe((translation) => {
      let message: string = this.getMessage(status, type, translation);
      this.messageService.add({
        key: 'notificationKey',
        severity: status,
        summary: status.charAt(0).toUpperCase() + status.slice(1),
        detail: `${entityName} ${message}`,
      });
    });
  }
  NotificationPopupGeneratorCustomMessage(
    status: NotificationStatusEnum,
    type: NotificationTypeEnum,
    entity: EntityEnum,
    notifMessage?: string,
  ) {
    let entityName: string = this.separateCapitalLetters(entity);
    this.translateService.get('COMMON').subscribe((translation) => {
      let message: string = !isNil(notifMessage)
        ? notifMessage
        : this.getMessage(status, type, translation);
      this.messageService.add({
        key: 'notificationKey',
        severity: status,
        summary: status.charAt(0).toUpperCase() + status.slice(1),
        detail: `${entityName} ${message}`,
      });
    });
  }

  public customNotificationPopupGenerator(status: NotificationStatusEnum, message: string, infoSummary?: string) {
    this.messageService.add({
      key: 'notificationKey',
      severity: status,
      summary: infoSummary ? infoSummary : status.charAt(0).toUpperCase() + status.slice(1),
      detail: message,
    });
  }

  private getMessage(
    notificationStatus: NotificationStatusEnum,
    notificationType: NotificationTypeEnum,
    messages: any,
  ): string {
    const baseMessage = `${notificationType.toUpperCase()}${
      notificationStatus === NotificationStatusEnum.Success ? '' : '_ERROR'
    }_MESSAGE`;
    return messages[baseMessage];
  }

  private separateCapitalLetters(inputString: string) {
    const result = inputString
      .split('')
      .map((char, index) => {
        if (index === 0) {
          return char.toUpperCase();
        }
        if (index > 0 && char === char.toUpperCase() && char !== ' ') {
          return ` ${char}`;
        }
        return char;
      })
      .join('');

    return result;
  }
}
