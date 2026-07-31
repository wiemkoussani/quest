import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { FollowUp } from '../../../models/follow-up';
import { FOLLOW_UP_STATUS, COMMITTEE_ADD_CONFIG } from '../../../committee-meeting.config';
import { CommitteeService } from '../../../services/committee.service';
import { switchMap } from 'rxjs/operators';
import { CommitteeParameters } from '../../../models/committee-parameters';
import { Observable, of, noop } from 'rxjs';
import { isNil } from 'lodash';
import { SearchService } from 'src/app/utils/services/search.service';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  Window,
  WindowService,
  ConfirmationDialogService,
  WindowConfigService,
  INTRO_CONFIG_COMMITEE,
} from 'window-lib';
import { AddTopicComponent } from '../add-topic/add-topic.component';
import { AddActionFollowupComponent } from '../add-action-followup/add-action-followup.component';
import { ActionFollowUp } from 'src/app/committee-meeting/models/action-follow-up';
import { CommitteeTopic } from 'src/app/committee-meeting/models/committee-topic';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { AddConditionFollowupComponent } from '../add-condition-followup/add-condition-followup.component';
import { DealService } from '../../../../deal/services/deal.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-add-follow-up',
  templateUrl: './add-follow-up.component.html',
  styleUrls: ['./add-follow-up.component.css'],
})
export class AddFollowUpComponent extends Window implements OnInit {
  followUp: FollowUp;
  statuses: any[];
  parameters: CommitteeParameters;
  submitted: boolean;
  topicLabel: string;
  topics: CommitteeTopic[] = [];
  actionColumns = [];
  conditionColumns = [];
  isEditMode: boolean;
  componentName: any;
  selectedDeal: any;
  deals: any[];

  duplicateDeal: boolean = false;
  editedDealId: number;
  relatedTo: any;
  constructor(
    private translateService: TranslateService,
    private dealService: DealService,
    private committeeService: CommitteeService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.parameters = new CommitteeParameters();
    this.followUp = new FollowUp();
    this.statuses = FOLLOW_UP_STATUS;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
    this.actionColumns = [
      { field: 'action', header: translateData.DECISION },
      { field: 'owners', header: translateData.OWNERS },
      { field: 'comment', header: translateData.COMMENT },
    ];
    if (this.featureToggleService.isVisible('TABLE.INITIAL_DEADLINE'))
      this.actionColumns.push({
        field: 'initialDeadline',
        header: translateData.INITIAL_DEADLIN,
      });
    if (this.featureToggleService.isVisible('TABLE.UPDATED_DEADLINE'))
      this.actionColumns.push({
        field: 'updatedDeadline',
        header: translateData.UPDATED_DEADLINE,
      });
    if (this.featureToggleService.isVisible('TABLE.SEND_ALERT'))
      this.actionColumns.push({ field: '', header: translateData.SEND_ALERT });
    if (this.featureToggleService.isVisible('TABLE.STATUS'))
      this.actionColumns.push({
        field: 'status',
        header: translateData.STATUS,
      });

    this.conditionColumns = [
      { field: 'condition', header: translateData.CONDITION },
      { field: 'owners', header: translateData.OWNERS },
      { field: 'comment', header: translateData.COMMENT },
      { field: 'status', header: translateData.STATUS },
    ];
  }

  ngOnInit() {
    console.log(this.data);

    if (!isNil(this.data.followUp) && !isNil(this.data.followUp.committeeTopic.deal)) {
      this.editedDealId = this.data.followUp.committeeTopic.deal.id;
      console.log(this.editedDealId);
    }
    this.committeeService.getAllCommitteeTopics().subscribe((res) => {
      this.topics = res;
      this.topics.filter((topic) => !isNil(topic.topic));
    });
    this.getParameters();
    if (!isNil(this.data.followUp)) {
      this.setFollowUp();
      this.isEditMode = true;
    }
    this.dealService.getDeals().subscribe((res) => (this.deals = res));
  }

  addNewTopic() {
    let windowConf = { ...COMMITTEE_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeTopic;
    this.windowService
      .openWindowDeprecated(
        AddTopicComponent,
        this.data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_TOPIC),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.followUp.committeeTopic = res;
          console.log(this.followUp.committeeTopic);
        });
      });
  }

  setFollowUp() {
    this.followUp = { ...this.data.followUp };
    this.followUp.statusObj = {
      value: !isNil(this.followUp.status) ? this.generateStatus(this.followUp.status) : '',
    };
    this.topicLabel = this.followUp.committeeTopic.topic;
    this.selectedDeal = this.followUp.committeeTopic.deal?.dealName;
    if (!isNil(this.followUp.owners)) {
      this.followUp.owners.map((user) => {
        user.name = `${user.firstName} ${user.lastName}`;
      });
    }
    this.initRelatedTo(this.followUp.committeeTopic.deal);
  }

  selectDefaultCommitteeDesicion() {
    if (isNil(this.data.followUp)) {
      this.parameters.committeeDecisions.forEach((committeeDecisions: any) => {
        if (committeeDecisions.defaultValue) {
          this.followUp.committeeDecision = committeeDecisions;
        }
      });
    }
  }

  getParameters() {
    this.committeeService
      .getParameters()
      .pipe(switchMap((params) => this.transformParams(params)))
      .subscribe((res) => {
        this.parameters.locations = res['countries'];
        this.parameters.participants = res['users'];
        this.parameters.committeeDecisions = res['committeeDecisions'];
        this.parameters.mainReasons = res['mainReasons'];
        this.selectDefaultCommitteeDesicion();
      });
  }

  generateStatus(status: string) {
    var word: string = status.toLowerCase();
    return word.substr(0, 1).toUpperCase() + word.substring(1);
  }

  sendAlertToOwner(action: ActionFollowUp) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to send alert to owner ?').subscribe(() => {
      this.committeeService.sendAlertToOwner(action.id).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Alert sent successfully',
          'Success',
        );
      });
    });
  }
  removeAction(index) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this committee Recommendation ?')
      .subscribe(() => {
        this.followUp.committeeTopic.actionsFollowUp.splice(index, 1);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Recommendation   deleted',
          'Success',
        );
      });
  }

  removeCP(index) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this committee Condition ?')
      .subscribe(() => {
        this.followUp.committeeTopic.conditionsFollowUp.splice(index, 1);
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Condition deleted',
          'Success',
        );
      });
  }
  transformParams(params): Observable<any> {
    params.users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(params);
  }

  cancel() {
    this.closeEvent.emit();
  }

  addAction(data?, index?) {
    console.log(data, index);
    console.log(this.followUp.committeeTopic);
    let windowConfig = { ...COMMITTEE_ADD_CONFIG };
    windowConfig.tutoInfo = INTRO_CONFIG_COMMITEE.committeeFollowUp;
    this.windowService
      .openWindowDeprecated(
        AddActionFollowupComponent,
        data,
        this.windowConfigService.createConfig(
          windowConfig,
          isNil(data) ? this.componentName.ADD : `${this.componentName.EDIT} Action`,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          isNil(data)
            ? this.followUp.committeeTopic.actionsFollowUp.push(res)
            : (this.followUp.committeeTopic.actionsFollowUp[index] = res);
        });
      });
  }

  addCP(data?, index?) {
    console.log(data, index);
    let i = !isNil(index) ? index : 0;
    let windowConfig = { ...COMMITTEE_ADD_CONFIG };
    windowConfig.tutoInfo = INTRO_CONFIG_COMMITEE.committeeCondition;
    this.windowService
      .openWindowDeprecated(
        AddConditionFollowupComponent,
        data,
        this.windowConfigService.createConfig(
          windowConfig,
          isNil(data) ? this.componentName.ADD : `${this.componentName.EDIT} Condition`,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          isNil(data)
            ? this.followUp.committeeTopic.conditionsFollowUp.push(res)
            : (this.followUp.committeeTopic.conditionsFollowUp[i] = res);
        });
      });
  }
  changeDecision(event) {
    if (!event.rejected) {
      this.followUp.mainReasons = null;
      this.followUp.detailedReason = '';
    }
  }
  validSave(): boolean {
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      return (
        this.followUp.committeeTopic !== null &&
        this.followUp.committeeTopic.deal !== null &&
        !this.duplicateDeal &&
        !this.isDocumentsEmpty()
      );
    } else if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')) {
      return this.followUp.committeeTopic !== null && this.followUp.committeeTopic.topic !== null;
    }
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.committeeService.saveCommitteeFollowUp(this.data.committeeId, this.followUp).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  checkCommitteeTopicDealExistence(event) {
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS') && !isNil(event)) {
      if (
        (!isNil(this.data.followUp) && !isNil(this.editedDealId) && this.editedDealId != event.id) ||
        isNil(this.data.followUp)
      )
        this.committeeService.checkCommitteeTopicDealExistence(this.data.committeeId, event.id).subscribe((res) => {
          this.duplicateDeal = res;
        });
    }
    this.initRelatedTo(event);
  }
  initRelatedTo(event?) {
    let ids = [];
    if (event && event.companyName) ids.push(event.companyName.id);
    if (event && event.fundId) ids.push(event.fundId);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  viewHistory(decision) {
    const title = 'Revisions';
    const data = {
      entity: decision,
      entityName: EntityAuditEnum.FOLLOWUP_DECISION,
      committeeId: this.data.committeeId,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  isDocumentsEmpty() {
    return this.followUp.attachement === null || this.followUp.attachement.length === 0;
  }
  uploadFinishedEvent($event: any, docUpload: any) {
    const originalDocs = docUpload.uploadComponent.originalDocuments;

    this.followUp.attachement.forEach((file) => {
      const isNew = !originalDocs.some((orig: any) => orig.id === file.id);
      if (!isNew) return;

      if (!Array.isArray(file.relatedTo)) file.relatedTo = [];

      if (!isNil(this.relatedTo)) {
        const items = Array.isArray(this.relatedTo) ? this.relatedTo : [this.relatedTo];
        items.forEach((item) => {
          if (!file.relatedTo.some((r) => r.id === item.id)) {
            file.relatedTo.push(item);
          }
        });
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
