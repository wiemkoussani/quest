import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';

export interface globalMessageServiceInterface {
  sendSaveNotifySuccess(componentName: string, isTranslatable: boolean);
  NotificationPopupGenerator(status: NotificationStatusEnum, type: NotificationTypeEnum, entity: EntityEnum);
  customNotificationPopupGenerator(status: NotificationStatusEnum, message: string, infoSummary?: string);
}
