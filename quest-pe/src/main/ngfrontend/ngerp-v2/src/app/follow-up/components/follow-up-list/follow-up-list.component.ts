import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import {
  INTRO_CONFIG_FUNDRAISING,
  ConfirmationDialogService,
  WindowConfigService,
  WindowService,
  INTRO_CONFIG_CONTACT,
} from 'window-lib';
import { AuditComponent, MEDIUM, TableDirective } from 'utils-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FollowUp } from '../../models/follow-up';
import { FollowUpService } from '../../services/follow-up.service';
import { PageQuery, TableUtil, NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { TableConfig } from '../../follow-up-config';
import { AddFollowUpComponent } from '../add-follow-up/add-follow-up.component';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-activity-follow-up-list',
  templateUrl: './follow-up-list.component.html',
  styleUrls: ['./follow-up-list.component.css'],
})
export class ActivityFollowUpListComponent extends AuditComponent implements OnInit {
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    private followUpService: FollowUpService,
    private permissionService: PermissionService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  @Input() relatedTo;
  @Input() activity;
  @Input() data;

  followUps: FollowUp[] = [];
  tableDirective: TableDirective;

  ngOnInit(): void {}

  loadFollowUps = (pageRequested: PageQuery) => {
    return this.followUpService.loadFollowUp(pageRequested, this.relatedTo?.id, this.activity?.id);
  };

  tableUtil = new TableUtil(
    this.loadFollowUps,
    TableConfig.getFollowUpTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );

  addFollowUp() {
    let data = {
      relatedTo: this.relatedTo != null ? this.relatedTo : null,
      activity: this.activity != null ? this.activity : null,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    const windowConf = {
      ...MEDIUM,
      tutoInfo: INTRO_CONFIG_CONTACT.followUp,
    };

    this.windowService
      .openWindow(AddFollowUpComponent, data, this.windowConfigService.createConfig(windowConf, 'Add Follow Up'))
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          this.tableDirective.reloadTable();
        }),
      );
  }

  editFollowUp(followUp: FollowUp) {
    let data = {
      followUp,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      readOnly: this.data.readOnly,
      relatedTo: this.relatedTo != null ? this.relatedTo : null,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    const windowConf = {
      tutoInfo: INTRO_CONFIG_CONTACT.followUp,
    };

    this.windowService
      .openWindow(AddFollowUpComponent, data, this.windowConfigService.createConfig(windowConf, 'Edit Follow Up'))
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        }),
      );
  }

  deleteFollowUp(followUp: FollowUp) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this Follow Up ?')
      .subscribe((res) => {
        this.followUpService.removeFollowUp(followUp.id).subscribe(
          (res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Follow Up deleted',
              'Success',
            );
            this.tableDirective.reloadPage();
          },
          (error) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Follow Up delete Failed',
              'Failure',
            );
            this.tableDirective.reloadPage();
          },
        );
      });
  }

  viewHistory(followUp?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: followUp, entityName: EntityAuditEnum.FOLLOW_UP };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  formatHtmlToString(strInputCode): string {
    if (strInputCode != null) return strInputCode.replace(/<\/?[^>]+(>|$)/g, '');
    return '';
  }
  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
