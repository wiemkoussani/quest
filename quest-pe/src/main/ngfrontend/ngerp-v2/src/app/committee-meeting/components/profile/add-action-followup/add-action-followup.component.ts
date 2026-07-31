import { Component, OnInit, Output, EventEmitter, Input, Renderer2, ElementRef } from '@angular/core';
import { ActionFollowUp } from 'src/app/committee-meeting/models/action-follow-up';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { FOLLOW_UP_STATUS } from 'src/app/committee-meeting/committee-meeting.config';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FollowUp } from 'src/app/committee-meeting/models/follow-up';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-action-followup',
  templateUrl: './add-action-followup.component.html',
  styleUrls: ['./add-action-followup.component.css'],
})
export class AddActionFollowupComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;

  actionFollowUp: ActionFollowUp;
  statuses = FOLLOW_UP_STATUS;
  submitted: boolean;
  searchEntitiesForFollowupOwner: SearchableEntityEnum[] = [SearchableEntityEnum.USER];

  constructor(
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    isNil(this.data) ? (this.actionFollowUp = new ActionFollowUp()) : this.setActionFollowUp();
  }

  setActionFollowUp() {
    this.actionFollowUp = { ...this.data };
    this.actionFollowUp.statusObj = {
      value: !isNil(this.actionFollowUp.status) ? this.generateStatus(this.actionFollowUp.status) : '',
    };
  }

  generateStatus(status: string) {
    var word: string = status.toLowerCase();
    return word.substr(0, 1).toUpperCase() + word.substring(1);
  }
  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.actionFollowUp.action) &&
      this.actionFollowUp.action.length > 0 &&
      this.actionFollowUp.owners.length > 0;
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.actionFollowUp.status = !isNil(this.actionFollowUp.statusObj)
      ? this.actionFollowUp.statusObj.value.length != 0
        ? this.actionFollowUp.statusObj.value.toUpperCase()
        : null
      : null;
    this.dataChangeEvent.emit(this.actionFollowUp);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
