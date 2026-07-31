import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { isNil } from 'lodash';
import { CommitteeDetail } from 'src/app/committee-meeting/models/committeeDetail';
import { CommitteeParameters } from 'src/app/committee-meeting/models/committee-parameters';
import { switchMap } from 'rxjs/operators';
import { saveAs } from 'file-saver';
import { noop, Observable, of } from 'rxjs';
import { SearchService } from 'src/app/utils/services/search.service';
import {
  COMMITTEE_ADD_CONFIG,
  COMMITTEE_TYPES,
  PRESENCE_FORM_CONFIG,
} from 'src/app/committee-meeting/committee-meeting.config';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_COMMITEE,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AuditComponent, SearchDirective, GLOBAL_DOCUMENTS_CONFIG } from 'utils-lib';
import { AddOtherOperationTypeComponent } from 'src/app/pipeline/components/deal-details/profile/add-other-operation-type/add-other-operation-type.component';
import { AddTopicComponent } from '../add-topic/add-topic.component';
import { AddSummarizedTopicComponent } from '../add-summarized-topic/add-summarized-topic.component';
import { UserManagement, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { FollowUp } from '../../../models/follow-up';
import { CommitteeMembership } from '../../../models/committee-membership';
import { CommitteeParticipant } from 'src/app/committee-meeting/models/committee-participant';
import { DocumentsListComponent } from '../../../../documents/components/documents-list/documents-list.component';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Signature } from 'src/app/committee-meeting/models/signature';
import { DealSignatureAndApproval } from 'src/app/committee-meeting/models/deal-signature-approval';
import * as _ from 'lodash';
import { AddCommitteeParticipantComponent } from '../add-committee-participant/add-committee-participant.component';
import { DealService } from 'src/app/deal/services/deal.service';
import { Table } from 'primeng/table';

@Component({
  selector: 'app-commitee-detail',
  templateUrl: './commitee-detail.component.html',
  styleUrls: ['./commitee-detail.component.css'],
})
export class CommiteeDetailComponent extends AuditComponent implements OnInit {
  @ViewChild('schDirective', { static: true }) schDirective: SearchDirective;
  @ViewChild('ct') table!: Table;
  submitted = false;
  display: boolean = false;
  committee: CommitteeDetail;
  participant: any;
  users: UserManagement[] = [];
  parameters: CommitteeParameters;
  totalRecords: number = 0;
  committeeTypes: any;
  nbOfRows: number = 20;
  topicColumns = [];
  columns = [];
  componentName: any;
  showTeamsLink: boolean = false;
  followUps: FollowUp[] = [];
  responseIconList = {
    null: 'fa fa-question response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  responseClassMap = {
    null: 'question',
    YES: 'check',
    NO: 'times',
    ONGOING: 'refresh',
    N_A: 'ban',
  };
  teamsLink: string;
  updateParticipantMode: boolean = false;
  participantToUpdate: any;
  relatedTo: any;
  deals: any[];
  constructor(
    private translateService: TranslateService,
    private committeeService: CommitteeService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private dealService: DealService,
  ) {
    super(sharedAuditService);
    this.committee = new CommitteeDetail();
    this.parameters = new CommitteeParameters();
    this.committeeTypes = COMMITTEE_TYPES;
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });

    let translateData;
    translateService.get('COMMITTEE').subscribe((res) => {
      translateData = res;
    });
    this.columns = [
      { field: 'participants.user.fullName', header: translateData.PARTICIPANT_NAME },
      { field: 'participants.user.position', header: 'Position' },
    ];
    this.topicColumns = [
      {
        field: 'topic',
        header: this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')
          ? translateData.TOPIC
          : this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')
          ? translateData.DEAL
          : null,
      },
      { field: 'description', header: translateData.DESCRIPTION },
    ];
  }

  ngOnInit() {
    if (!isNil(this.data.committeeId)) {
      this.initializeCommittee(this.data.committeeId);
      this.getCommitteeFollowUps();
    }
    this.dealService.getDeals().subscribe((res) => (this.deals = res));
  }
  initRelatedTo(committee) {
    let ids = [];
    if (committee && committee.company) ids.push(committee?.company?.id);
    if (committee && committee.fund) ids.push(committee?.fund?.id);
    this.searchService.getEntitiesByIds(ids).subscribe((res) => {
      this.relatedTo = res;
    });
  }
  initializeCommittee(committeeId) {
    this.getCommitteeDetail(committeeId, this.data.revisionId).subscribe((res) => {
      this.committee = res;
      this.getParameters();
      isNil(this.committee.documents) ? (this.committee.documents = []) : noop();
      !isNil(this.committee.participants) ? (this.totalRecords = this.committee.participants.length) : noop();
      isNil(this.committee.participants) ? (this.committee.participants = []) : noop();
      this.initRelatedTo(this.committee);
    });
  }

  getCommitteeDetail(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.committeeService.getCommitteeDetail(id);
    }
    return this.committeeService.getCommitteeDetailAtSpecificRevision(id, revisionId);
  }

  getCommitteeFollowUps() {
    this.followUps = [];
    this.committeeService
      .getCommitteeFollowUps(this.data.committeeId)
      .pipe(switchMap((follows) => this.transformEntries(follows)))
      .subscribe((res) => {
        this.followUps = res['results'];
      });
  }

  transformEntries(followUps): Observable<any> {
    followUps.results.map((followUp) => {
      !isNil(followUp.owner)
        ? (followUp.owner.username = `${followUp.owner.firstName} ${followUp.owner.lastName}`)
        : noop();
      followUp.attachementsDisplay = '';
      followUp.attachement.map((doc) => {
        if (followUp.attachement.indexOf(doc) == 0) {
          followUp.attachementsDisplay += doc.name;
        } else {
          followUp.attachementsDisplay += `,${doc.name}`;
        }
      });
    });
    return of(followUps);
  }
  downloadZipDocuments(followUp: FollowUp) {
    let ids: number[] = [];
    followUp.attachement.map((doc) => {
      ids.push(doc.id);
    });
    this.committeeService.downloadZipFile(ids).subscribe(
      (res) => {
        const data = new Blob([res], { type: 'text/zip' });
        saveAs(data, 'Attachements.zip');
      },
      (err) => {
        console.log(err);
      },
    );
  }

  getParameters() {
    this.committeeService
      .getParametersByMemebrTypeId(this.committee.committeeType.id)
      .pipe(switchMap((params) => this.transformParams(params)))
      .subscribe((res) => {
        this.parameters.locations = res['countries'];
        this.parameters.participants = res['users'];
        this.parameters.commiteeTypes = res['commiteeTypes'];
        this.parameters.committeeLocations = res['committeeLocations'];
        this.parameters.lastCommitteeMembershipConfigUsers = res['lastCommitteeMembershipConfigUsers'];
        this.parameters.lastCommitteeMembershipConfigUsers.map((member) => this.users.push(member.user));
      });
  }

  transformParams(params): Observable<any> {
    params.users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(params);
  }

  addParticipant() {
    this.updateParticipantMode = false;
    this.participant = null;
    let data = {
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      participants: this.parameters.participants,
      participant: this.participant,
      updateParticipantMode: this.updateParticipantMode,
      committeeParticipants: this.committee.committeeParticipants,
      committeeID: this.committee.id,
      lastCommitteeMembershipConfigUsers: this.parameters.lastCommitteeMembershipConfigUsers,
    };
    this.openAddParticipantDialog(data);
  }

  openAddParticipantDialog(data) {
    let windowConf = { ...COMMITTEE_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.manageParticipant;
    this.windowService
      .openWindowDeprecated(
        AddCommitteeParticipantComponent,
        data,
        this.windowConfigService.createConfig(
          windowConf,
          this.updateParticipantMode ? this.componentName.ADD : `${this.componentName.EDIT} Participant`,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.committee.committeeParticipants = res;
          addWindow.close(true);
        });
      });
  }

  addTopic(data?, index?) {
    console.log(data);
    let windowConf = { ...COMMITTEE_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeTopic;
    this.windowService
      .openWindowDeprecated(
        AddTopicComponent,
        {
          ...data,
          committeeId: this.committee.id,
          isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
          deals: this.deals,
        },
        this.windowConfigService.createConfig(
          windowConf,
          isNil(data) ? this.componentName.ADD : `${this.componentName.EDIT} Agenda`,
        ),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          let topics = this.committee.committeeTopics;
          this.committeeService.saveCommitteeTopic(this.committee.id, res).subscribe((topics) => {
            this.committee.committeeTopics = topics;
            this.ngOnInit();
          });
        });
      });
  }

  showDocumentsList(data?) {
    this.windowService
      .openWindowDeprecated(
        DocumentsListComponent,
        { viewMode: true, documents: data },
        this.windowConfigService.createConfig(GLOBAL_DOCUMENTS_CONFIG, ' Documents List'),
      )
      .then((documentsList) => {});
  }

  addTopic2() {
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS')) {
      let data = {
        isFollowUpTopic: false,
        committeeId: this.committee.id,
        isReadOnlyAccessRIghts: this.data?.isReadOnlyAccessRights,
      };
      this.windowService
        .openWindowDeprecated(
          AddSummarizedTopicComponent,
          data,
          this.windowConfigService.createConfig(COMMITTEE_ADD_CONFIG, this.componentName.ADD_TOPIC),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            console.log('result ==>', res);
            res.map((topic) => this.committee.committeeTopics.push(topic));
          });
        });
    } else if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      this.windowService
        .openWindowDeprecated(
          AddTopicComponent,
          { committeeId: this.committee.id },
          this.windowConfigService.createConfig(COMMITTEE_ADD_CONFIG, this.componentName.ADD_TOPIC),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            this.committee.committeeTopics.push(res);
            this.addDealToSignatureAndApprovalsList(res);
            let followUp = new FollowUp();
            followUp.committeeTopic = _.cloneDeep(res);
            this.followUps.push(followUp);
          });
        });
    }
  }

  updateParticipant(participantToUpdate: any) {
    this.participantToUpdate = participantToUpdate;
    this.updateParticipantMode = true;
    this.participant = participantToUpdate.user;
    let data = {
      isReadOnlyAccessRights: this.data?.isReadOnlyAccessRights,
      participants: this.parameters.participants,
      participant: this.participant,
      updateParticipantMode: this.updateParticipantMode,
      committeeParticipants: this.committee.committeeParticipants,
      committeeID: this.committee.id,
      lastCommitteeMembershipConfigUsers: this.parameters.lastCommitteeMembershipConfigUsers,
      participantToUpdate: this.participantToUpdate,
    };
    this.openAddParticipantDialog(data);
  }

  searchName(event) {
    this.schDirective.syncSearch(event, this.parameters.committeeLocations, 'value');
    this.schDirective.searchResults.push({ value: 'other', type: 'OTHER' });
  }

  onSelectLocation(event) {
    if (event.type == 'OTHER') {
      this.committee.committeeLocation = null;
      this.windowService
        .openWindowDeprecated(
          AddOtherOperationTypeComponent,
          { type: 'OTHER_COMMITTEE_LOCATION' },
          this.windowConfigService.createConfig(COMMITTEE_ADD_CONFIG, this.componentName.ADD_OTHER_LOCATION),
        )
        .then((addWindow) => {
          addWindow.onDataChange.subscribe((res) => {
            this.committee.committeeLocation = res;
          });
        });
    }
  }

  removeParticipant(participant) {
    let index = this.committee.committeeParticipants.indexOf(participant);
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this participant ?')
      .subscribe(() => {
        this.committeeService.removeParticipant(this.committee.id, participant.id).subscribe(() => {
          this.committee.committeeParticipants.splice(index, 1);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Participant had been deleted successfully',
          );
        });
      });
  }

  removeFollowUp(index: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this agenda ?').subscribe(() => {
      if (!isNil(this.followUps[index].id)) {
        this.committeeService.deleteFollowUp(this.followUps[index].id).subscribe(
          () => {
            this.getCommitteeFollowUps();
            this.committee.committeeTopics.splice(index, 1);
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Delete,
              EntityEnum.AGENDA,
            );
          },
          (error) => {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Error,
              NotificationTypeEnum.Delete,
              EntityEnum.AGENDA,
            );
          },
        );
      } else {
        this.followUps.splice(index, 1);
        this.committee.committeeTopics.splice(index, 1);
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.AGENDA,
        );
      }
    });
  }

  cancel() {}
  showTeamsLinkSection() {
    this.showTeamsLink = true;
    this.teamsLink = this.committee.teamsLink != null ? this.committee.teamsLink : '';
  }

  saveTeamsLink() {
    this.committee.teamsLink =
      this.teamsLink.length != 0
        ? this.teamsLink.startsWith('http://') || this.teamsLink.startsWith('https://')
          ? this.teamsLink
          : `http://${this.teamsLink}`
        : null;
    this.showTeamsLink = false;
  }
  validSave(): boolean {
    return (
      this.committee.committeeType !== null &&
      this.committee.date !== null &&
      (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')
        ? !this.isDocumentsEmpty() && this.committee.fund != null
        : true)
    );
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.committeeService.saveCommitteeDetail(this.committee).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Edit,
          EntityEnum.COMMITTEE_OVERVIEW,
        );
        this.committee.committeeTopics = [...res['committeeTopics']];
        if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
          this.getCommitteeFollowUps();
        }
        this.dataChangeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Edit,
          EntityEnum.COMMITTEE_OVERVIEW,
        );
      },
    );
  }

  isDocumentsEmpty() {
    return this.committee.documents === null || this.committee.documents.length === 0;
  }

  addDealToSignatureAndApprovalsList(topic: any) {
    this.committeeService.getSignature(this.committee.id).subscribe((res) => {
      let signatures: Signature[] = [...res];
      let dealSignatureAndAproval: DealSignatureAndApproval = new DealSignatureAndApproval();
      dealSignatureAndAproval.approval = false;
      dealSignatureAndAproval.signature = false;
      dealSignatureAndAproval.deal = topic.deal;
      for (let signature of signatures) {
        signature.dealSignatureAndApprovals.push(dealSignatureAndAproval);
        this.committeeService.updateCommitteeSignature(signature).subscribe();
      }
    });
  }

  uploadFinishedEvent($event) {
    this.committee.documents.forEach((file) => {
      if (!Array.isArray(file.relatedTo)) {
        file.relatedTo = [];
      }

      if (!isNil(this.relatedTo)) {
        if (Array.isArray(this.relatedTo)) {
          this.relatedTo.forEach((item) => {
            if (!file.relatedTo.some((r) => r.id === item.id)) {
              file.relatedTo.push(item);
            }
          });
        } else {
          if (!file.relatedTo.some((r) => r.id === this.relatedTo.id)) {
            file.relatedTo.push(this.relatedTo);
          }
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }

  onDealSelected(selectedDeal: any): void {
    const matchedDeal = this.deals.find((d) => d.id === selectedDeal.id);

    if (!matchedDeal) {
      return;
    }
    this.followUps = this.followUps.map((fu) => ({
      ...fu,
      committeeTopic: {
        ...fu.committeeTopic,
        deal: matchedDeal,
      },
    }));
    this.committee.committeeTopics = this.committee.committeeTopics.map((topic) => ({
      ...topic,
      deal: matchedDeal,
    }));
  }
}
