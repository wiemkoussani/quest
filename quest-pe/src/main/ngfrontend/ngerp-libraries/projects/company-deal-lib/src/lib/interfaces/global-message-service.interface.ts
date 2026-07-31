import { NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';

export interface globalMessageServiceInterface {
  NotificationPopupGenerator(status: NotificationStatusEnum, type: NotificationTypeEnum, entity: EntityEnum);

  customNotificationPopupGenerator(status: NotificationStatusEnum, message: string, infoSummary?: string);
}
