import { Component, OnInit, Output, EventEmitter, Input, ElementRef, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { CommitteeTopic } from 'src/app/committee-meeting/models/committee-topic';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { DealService } from '../../../../deal/services/deal.service';
import { CommitteeService } from '../../../services/committee.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-add-topic',
  templateUrl: './add-topic.component.html',
  styleUrls: ['./add-topic.component.css'],
})
export class AddTopicComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;
  duplicateDeal: boolean = false;

  topic: CommitteeTopic;
  submitted: boolean;
  deals: any[];
  editedDealId: number;

  constructor(
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    private dealService: DealService,
    private committeeService: CommitteeService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    if (!isNil(this.data.deal) && !isNil(this.data.deal.id)) this.editedDealId = this.data.deal.id;
    this.topic = isNil(this.data.deal) ? new CommitteeTopic() : this.data;
    if (!isNil(this.data) && !isNil(this.data.deals)) {
      this.deals = this.data.deals;
    } else {
      this.dealService.getDeals().subscribe((res) => (this.deals = res));
    }
  }

  validSave(invalidForm: boolean): boolean {
    let validDealTopic = !isNil(this.topic.deal) && !this.duplicateDeal;
    let validTopic = !isNil(this.topic.topic) && this.topic.topic.length > 0;
    let isValid = this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')
      ? validDealTopic
      : this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')
      ? validTopic
      : false;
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
    this.dataChangeEvent.emit(this.topic);
    this.closeEvent.emit();
  }

  checkCommitteeTopicDealExistence(event) {
    console.log(event);
    if (this.featureToggleService.isVisible('COMITTEE.DEAL') && !isNil(event)) {
      if (
        (!isNil(this.data.deal) && !isNil(this.editedDealId) && this.editedDealId != event.id) ||
        isNil(this.data.deal)
      )
        this.committeeService.checkCommitteeTopicDealExistence(this.data.committeeId, event.id).subscribe((res) => {
          this.duplicateDeal = res;
        });
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
