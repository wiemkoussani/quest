import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Meeting } from '../../../../../models/meeting';
import { NotificationStatusEnum, TableFilterConfig, EntityEnum, NotificationTypeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ActivitiesMeetingsService } from '../../../../../services/activities-meetings.service';
import { saveAs } from 'file-saver';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { isNil } from 'lodash';
import { GovernanceMeetingsDialogComponent } from './governance-meetings-dialog/governance-meetings-dialog.component';
import { GOVERNANCE_MEETING_FILTER_FIELDS, GOVERNANCE_MEETINGS_CONFIG } from 'src/app/pipeline/pipeline.config';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService } from 'utils-lib';
import { noop, Observable } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { AuditsService } from '../../../../../../utils/services/audits.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-governance-meetings',
  templateUrl: './governance-meetings.component.html',
  styleUrls: ['./governance-meetings.component.css'],
})
export class GovernanceMeetingsComponent extends AuditComponent implements OnInit {
  @ViewChild('MeetingsTable', { static: true }) meetingTable: Table;

  meetings: Meeting[];
  meeting: Meeting = new Meeting();
  submitted: boolean;
  filterConfig: TableFilterConfig = new TableFilterConfig();
  hasUpdateAccess: boolean = true;
  componentName: any;
  revisionId = 0;

  constructor(
    private translateService: TranslateService,
    private activitiesMeetingService: ActivitiesMeetingsService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private auditService: AuditsService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.meetings = [];
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  async ngOnInit() {
    console.log(this.data);
    if (this.data.readOnly) this.revisionId = this.data.revisionId;
    await this.getMeetings();
    this.initFilter();
  }

  initFilter() {
    this.filterConfig.setConfig(this.meetingTable, this.meetings, GOVERNANCE_MEETING_FILTER_FIELDS);
  }

  addMeeting() {
    let windowConf = { ...GOVERNANCE_MEETINGS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addMeeting;
    this.auditService.setReadonly(false);
    let data: any = {
      dealId: this.data.dealId,
      companyId: this.data.companyId,
      category: this.data.category,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };
    this.windowService
      .openWindowDeprecated(
        GovernanceMeetingsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_MEETING),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.getMeetings();
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.MEETING,
          );
        });
      });
  }

  async getMeetings() {
    this.meetings = [];

    if (isNil(this.data.dealId)) {
      await this.activitiesMeetingService
        .getCompanyMeetings(this.data.companyId, this.data.category.id)
        .toPromise()
        .then((result) => {
          result.map((meeting) => {
            let entry: Meeting = new Meeting();
            entry.convertToMeeting(meeting);
            this.meetings.push(entry);
          });
        });
    } else {
      await this.getMeetingsFromSource(this.data.dealId, this.data.category.id, this.data.revisionId)
        .toPromise()
        .then((result) => {
          result.map((meeting) => {
            let entry: Meeting = new Meeting();
            entry.convertToMeeting(meeting);
            this.meetings.push(entry);
          });
        });
    }
  }
  getMeetingsFromSource(dealId, categoryId, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.activitiesMeetingService.getMeetings(dealId, categoryId);
    }
    return this.activitiesMeetingService.getMeetingsAtSpecificRevision(dealId, categoryId, revisionId);
  }

  editMeeting(meeting: any) {
    let windowConf = { ...GOVERNANCE_MEETINGS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addMeeting;
    this.auditService.setReadonly(false);
    let data: any = {
      meeting: { ...meeting },
      dealId: this.data.dealId,
      companyId: this.data.companyId,
      documents: [],
      category: this.data.category,
      relatedToEntity: this.data?.relatedToEntity,
    };
    if (!isNil(meeting.attachments) && meeting.attachments.length > 0) {
      meeting.attachments.forEach((attachment) => {
        data.documents.push(attachment);
      });
    }
    if (meeting) {
      data = { ...data, isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights };
    }
    this.windowService
      .openWindowDeprecated(
        GovernanceMeetingsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_MEETING),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.getMeetings();
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.MEETING,
          );
        });
      });
  }

  deleteMeeting(meeting: any) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this meeting ?').subscribe(() => {
      this.activitiesMeetingService.deleteMeeting(meeting.id).subscribe((res) => {
        this.getMeetings();
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.MEETING,
        );
      });
    });
  }

  downloadFile(fileId, fileName) {
    this.activitiesMeetingService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Document had been downloaded`',
        'Success',
      );
    });
  }

  editDblClickEventHandler(meeting) {
    this.hasUpdateAccessOperation() ? this.editMeeting(meeting) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  viewHistory(meeting?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: meeting, entityName: EntityEnum.MEETING };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
}
