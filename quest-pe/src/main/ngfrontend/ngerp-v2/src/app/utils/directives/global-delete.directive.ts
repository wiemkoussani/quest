import { Directive, Input, NgModule } from '@angular/core';
import { Observable } from 'rxjs';
import { PermissionService } from '../services/permission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { GlobalDeleteService } from '../services/global-delete.service';
import { isNil } from 'lodash';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { DeletionDetailsComponent } from '../components/deletion-details/deletion-details.component';
import { MEDIUM } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Directive({
  selector: '[global-delete]',
  exportAs: 'globalDeleteDirective',
})
export class GlobalDeleteDirective {
  @Input() entityId: number;
  @Input() operation: string;
  @Input() companyId: number;
  @Input() type: string;
  @Input() entityName: string;
  translateData: any;
  details: any;
  updateCheckByEntity: Map<string, any> = new Map<string, any>();

  constructor(
    private translateService: TranslateService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private globalDeleteService: GlobalDeleteService,
    private fundService: ActiveFundsService,
    private dealService: DealCompanyOverviewService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.updateCheckByEntity.set('fund', this.fundService.hasUpdateAccess);
    this.updateCheckByEntity.set('deal', this.dealService.hasUpdateAccess);
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  //sendUpdateNotification to observable to update parent entity
  remove(checkObservable: (entityId: number) => Observable<any>, deleteObservable, deleteOperationObservable?) {
    if ((!isNil(this.operation) && this.hasPermission(this.operation)) || isNil(this.operation)) {
      if (!isNil(checkObservable)) {
        checkObservable(this.entityId).subscribe(
          (res) => {
            if (!res.deletable) {
              let msg = '';
              res.conflictedJointsEntityNames.map((entity) => (msg = `${msg}<p>-${entity}</p>`));
              msg = msg.substring(0, msg.length - 1);
              this.confirmationDialogService
                .displayDetailsModal(`<p>${this.entityName} cannot be deleted!`)
                .subscribe((res1) => {
                  let data = {
                    entityName: this.entityName,
                    conflictedJointsEntites: res.conflictedJointsEntites,
                    entityId: this.entityId,
                  };
                  this.windowService.openWindowDeprecated(
                    DeletionDetailsComponent,
                    data,
                    this.windowConfigService.createConfig(MEDIUM, `${this.type} ${this.entityName} Dependencies`),
                  );
                });
            } else {
              this.confirmationDialogService
                .displayConfirmModal(`${this.translateData.DELETE_THIS + this.type}?`)
                .subscribe(async () => {
                  var hasUpdateOperationAccess: boolean = true;
                  if (['fund', 'deal'].includes(this.type.toLowerCase())) {
                    await this.updateCheckByEntity
                      .get(this.type.toLowerCase())(this.entityId)
                      .toPromise()
                      .then((res) => {
                        hasUpdateOperationAccess = res.hasUpdateOperationAccess;
                      });
                  }
                  if (!hasUpdateOperationAccess) {
                    this.globalMessageService.customNotificationPopupGenerator(
                      NotificationStatusEnum.Error,
                      this.details.NO_PERMISSION_DELETE_OPERATION,
                    );
                  } else {
                    (isNil(this.companyId)
                      ? deleteObservable(this.entityId)
                      : deleteObservable(this.companyId, this.entityId)
                    ).subscribe(
                      (res) => {
                        this.globalMessageService.customNotificationPopupGenerator(
                          NotificationStatusEnum.Success,
                          ['fund', 'deal'].includes(this.type.toLowerCase())
                            ? this.details.DELETED_TASK
                            : this.type + this.details.DELETED,
                          'Success',
                        );
                        this.globalDeleteService.sendUpdateNotification(this.entityId);
                      },
                      (err) => {
                        if (['fund', 'deal'].includes(this.type.toLowerCase()) && err.status == 404) {
                          this.globalMessageService.customNotificationPopupGenerator(
                            NotificationStatusEnum.Error,
                            this.details.CONSIDER_DEFINING_REFERRED_USER,
                          );
                        }
                        if (
                          ['fund', 'deal'].includes(this.type.toLowerCase()) &&
                          (err.status == 400 || err.status == 409)
                        ) {
                          deleteOperationObservable(this.entityId).subscribe((res) => {
                            this.globalMessageService.customNotificationPopupGenerator(
                              NotificationStatusEnum.Success,
                              `${this.type} deleted`,
                            );
                            this.globalDeleteService.sendUpdateNotification(this.entityId);
                          });
                        } else {
                          this.globalMessageService.customNotificationPopupGenerator(
                            NotificationStatusEnum.Error,
                            'Error',
                          );
                        }
                      },
                    );
                  }
                });
            }
          },
          (err) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Unable to verify entity dependencies. Please try again later.',
            );
          },
        );
      } else {
        this.confirmationDialogService
          .displayConfirmModal(`${this.translateData.DELETE_THIS + this.type}?`)
          .subscribe(() => {
            deleteObservable(this.entityId).subscribe(
              (res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  ['deal document'].includes(this.type.toLowerCase())
                    ? this.details.DELETED_TASK
                    : this.type + this.details.DELETED,
                );
                this.globalDeleteService.sendUpdateNotification(this.entityId);
              },
              (err) => {
                if (['deal document'].includes(this.type.toLowerCase()) && err.status == 404)
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    this.details.CONSIDER_DEFINING_REFERRED_USER,
                  );
                if (['deal document'].includes(this.type.toLowerCase()) && (err.status == 400 || err.status == 409)) {
                  deleteOperationObservable(this.entityId).subscribe((res) => {
                    this.globalMessageService.customNotificationPopupGenerator(
                      NotificationStatusEnum.Success,
                      this.type + this.details.DELETED,
                    );
                    this.globalDeleteService.sendUpdateNotification(this.entityId);
                  });
                }
              },
            );
          });
      }
    } else {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION);
    }
  }
  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }
}
@NgModule({
  declarations: [GlobalDeleteDirective],
  exports: [GlobalDeleteDirective],
  providers: [GlobalDeleteService, ActiveFundsService, DealCompanyOverviewService],
})
export class GlobalDeleteDirectiveModule {}
