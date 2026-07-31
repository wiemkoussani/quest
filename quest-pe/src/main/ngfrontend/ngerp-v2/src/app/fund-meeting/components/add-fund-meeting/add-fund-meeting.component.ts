import { Component, OnInit, EventEmitter, Output, Renderer2, ElementRef } from '@angular/core';
import { FundMeeting } from '../../models/fund-meeting';
import { Parameter, NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { SearchService } from 'src/app/utils/services/search.service';
import { FundMeetingService } from '../../services/fund-meeting.service';
import { isNil } from 'lodash';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-fund-meeting',
  templateUrl: './add-fund-meeting.component.html',
  styleUrls: ['./add-fund-meeting.component.css'],
})
export class AddFundMeetingComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  fundMeeting: FundMeeting;
  fundMeetingTypes: Parameter[];
  submitted: boolean;
  windowDisplayConfig: WindowDisplayConfiguration;
  constructor(
    public searchService: SearchService,
    private fundMeetingService: FundMeetingService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
    this.fundMeeting = new FundMeeting();
    this.fundMeetingTypes = [];
  }

  ngOnInit() {
    this.fundMeetingService.getMeetingTypes().subscribe((res) => {
      this.fundMeetingTypes = [...res];
      this.selectDefaultValues();
    });
    this.fundMeeting.fund = this.data.fund;

    if (!isNil(this.data.fundMeeting)) {
      this.fundMeeting = this.data.fundMeeting;
    }
  }

  convertToName(entity) {
    return entity;
  }

  validSave(): boolean {
    return !isNil(this.fundMeeting.meetingDate) && !isNil(this.fundMeeting.type);
  }

  selectDefaultValues() {
    if (isNil(this.data.fundMeeting)) {
      this.fundMeetingTypes.forEach((type: any) => {
        if (type.defaultValue) {
          this.fundMeeting.type = type;
        }
      });
    }
  }

  saveFundMeeting(invalidForm: boolean) {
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
    this.fundMeetingService.saveFundMeeting(this.fundMeeting).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  onClear(field: string) {
    switch (field) {
      case 'Date': {
        this.fundMeeting.meetingDate = null;
        break;
      }
      case 'Type': {
        this.fundMeeting.type = null;
        break;
      }
      default:
        break;
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
