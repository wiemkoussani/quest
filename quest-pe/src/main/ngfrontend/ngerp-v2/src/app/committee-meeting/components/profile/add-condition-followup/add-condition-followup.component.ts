import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { ConditionFollowUp } from '../../../models/condition-follow-up';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SearchService } from '../../../../utils/services/search.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { isNil } from 'lodash';
import { FOLLOW_UP_STATUS } from '../../../committee-meeting.config';
import { switchMap } from 'rxjs/operators';
import { CommitteeService } from '../../../services/committee.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-add-condition-followup',
  templateUrl: './add-condition-followup.component.html',
  styleUrls: ['./add-condition-followup.component.css'],
})
export class AddConditionFollowupComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;

  conditionFollowUp: ConditionFollowUp;
  statuses: any[] = [];
  submitted: boolean;
  constructor(
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private committeeService: CommitteeService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit(): void {
    isNil(this.data) ? (this.conditionFollowUp = new ConditionFollowUp()) : this.setConditionFollowUp();
    this.getParameters();
  }
  setStattus(event) {
    console.log(event);
    this.conditionFollowUp.status = event.value;
  }
  setConditionFollowUp() {
    this.conditionFollowUp = { ...this.data };
    this.conditionFollowUp.statusObj = {
      value:
        !isNil(this.conditionFollowUp.status) && !isNil(this.conditionFollowUp.status.value)
          ? this.generateStatus(this.conditionFollowUp.status.value)
          : '',
    };
  }
  getParameters() {
    this.committeeService.getCommitteeStatusParameter().subscribe((res) => {
      this.statuses = res;
      console.log(this.statuses);
    });
  }
  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.conditionFollowUp.condition) &&
      this.conditionFollowUp.condition.length > 0 &&
      this.conditionFollowUp.owners.length > 0;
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
    // this.conditionFollowUp.status = !isNil(this.conditionFollowUp.statusObj) ? (this.conditionFollowUp.statusObj.value.length != 0) ? this.conditionFollowUp.statusObj.value.toUpperCase() : null : null;
    this.dataChangeEvent.emit(this.conditionFollowUp);
    this.closeEvent.emit();
  }
  generateStatus(status: string) {
    var word: string = status.toLowerCase();
    return word.substr(0, 1).toUpperCase() + word.substring(1);
  }
  cancel() {
    this.closeEvent.emit();
  }
}
