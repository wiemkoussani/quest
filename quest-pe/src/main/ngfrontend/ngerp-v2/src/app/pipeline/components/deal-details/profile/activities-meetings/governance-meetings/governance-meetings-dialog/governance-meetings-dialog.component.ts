import { Component, OnInit, Input, Output, EventEmitter, ɵConsole, ElementRef, Renderer2 } from '@angular/core';
import { Meeting } from 'src/app/pipeline/models/meeting';
import { isNil } from 'lodash';
import { ActivitiesMeetingsService } from 'src/app/pipeline/services/activities-meetings.service';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { GovernanceMeetingParameters } from 'src/app/pipeline/models/governance-meeting-parameters';
import { SearchService } from 'src/app/utils/services/search.service';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-governance-meetings-dialog',
  templateUrl: './governance-meetings-dialog.component.html',
  styleUrls: ['./governance-meetings-dialog.component.css'],
})
export class GovernanceMeetingsDialogComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  parameters: GovernanceMeetingParameters = new GovernanceMeetingParameters();
  meeting: Meeting = new Meeting();
  documents: any[] = [];
  submitted: boolean;
  windowDisplayConfig: WindowDisplayConfiguration;
  searchContactUser: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.USER];

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    private activitiesMeetingService: ActivitiesMeetingsService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    console.log(this.data);

    !isNil(this.data.meeting) ? this.initializeMeeting() : (this.meeting.meetingDate = new Date());
    //console.log(this.data.category.meetingTypes)
    this.getParameters();
    //  if(!isNil(this.data.category.meetingTypes))
    //  this.parameters.meetingTypes = [...this.data.category.meetingTypes]
  }

  getParameters() {
    this.activitiesMeetingService.getMeetingsParameters().subscribe((res) => {
      this.parameters.meetingTypes = [...res['types']];
    });
  }
  pushdocument() {
    if (!isNil(this.meeting.attachments) && this.meeting.attachments.length !== 0)
      this.documents.push(this.meeting.attachments);
  }

  initializeMeeting() {
    this.meeting = Object.assign(new Meeting(), this.data.meeting);
    this.initializeMeetingDocs();
  }
  initializeMeetingDocs() {
    if (!isNil(this.data.documents)) this.documents = [...this.data.documents];
  }

  validSave() {
    return !isNil(this.meeting.meetingDate) && !isNil(this.meeting.type);
  }

  saveMeeting(invalidForm: boolean) {
    this.meeting.attachments = this.documents.length != 0 ? this.documents : [];
    console.log();
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.meeting.attachments = this.documents.length != 0 ? this.documents : [];
    this.meeting.category = this.data.category;
    if (!isNil(this.data.dealId)) {
      this.activitiesMeetingService.saveMeeting(this.data.dealId, this.meeting).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    } else {
      this.activitiesMeetingService.saveCompanyMeeting(this.data.companyId, this.meeting).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (!isNil(this.data) && !isNil(this.data.documentSource)) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
