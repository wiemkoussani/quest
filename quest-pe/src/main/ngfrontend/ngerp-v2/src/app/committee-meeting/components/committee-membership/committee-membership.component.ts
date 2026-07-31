import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { CommitteeService } from '../../services/committee.service';
import { CommitteeMembership } from '../../models/committee-membership';
import { AIUserDto, NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { INTRO_CONFIG_COMMITEE, WindowConfigService, WindowService } from 'window-lib';
import { AuditsService } from 'src/app/utils/services/audits.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-committee-membership',
  templateUrl: './committee-membership.component.html',
  styleUrls: ['./committee-membership.component.css'],
})
export class CommitteeMembershipComponent extends AuditComponent implements OnInit {
  committeeMemberships: CommitteeMembership[];
  executiveCommittees: any[] = [];

  constructor(
    private committeeService: CommitteeService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private auditService: AuditsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedAuditService);
    this.committeeMemberships = [];
  }

  ngOnInit() {
    console.log('aaaaaaaaaaa', this.data);
    if (!this.data.readOnly) this.getCommitteeMembership();
    this.getExecutiveCommitteeTitles();
  }

  setEntityRevision() {
    this.loadRevision();
  }
  getExecutiveCommitteeTitles() {
    this.committeeService.getExecutiveCommitteeParams().subscribe((res) => {
      this.executiveCommittees = [...res];
    });
  }

  getCommitteeMembership() {
    this.committeeService.getMembership(this.data.committeeType).subscribe((res) => {
      res['results'].map((member) => {
        let user: CommitteeMembership = Object.assign(new CommitteeMembership(), member);
        user.id = user.membershipId;
        user.votingDisabled = !member.permanent;
        this.committeeMemberships.push(user);
      });
    });
  }

  getCompleteUsername(user: AIUserDto) {
    return `${user.firstName} ${user.lastName}`;
  }

  onPermanentCheck(member: CommitteeMembership) {
    member.votingDisabled = !member.permanent;
    if (member.permanent == false) {
      member.voting = false;
    }
  }

  save() {
    this.committeeService.saveCommitteeMembership(this.data.committeeType, this.committeeMemberships).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Committee membership saved',
        'Success',
      );
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  viewHistory() {
    const title = 'Revisions';
    const data = {
      entity: this.committeeMemberships[0],
      entityName: EntityAuditEnum.COMMITTEE_MEMBERSHIP,
      committeeId: this.data.committeeId,
      committeeType: this.data.committeeType,
    };
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.auditHistory;
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  loadRevision() {
    this.committeeService.getMembershipById(this.data.id, this.data.committeeType).subscribe((res) => {
      res.map((member) => {
        let user: CommitteeMembership = Object.assign(new CommitteeMembership(), member);
        user.id = user.membershipId;
        user.votingDisabled = !member.permanent;
        this.committeeMemberships.push(user);
      });
    });
  }
}
