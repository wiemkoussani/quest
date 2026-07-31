import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { Signature } from 'src/app/committee-meeting/models/signature';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { switchMap } from 'rxjs/operators';
import { CommitteeParameters } from 'src/app/committee-meeting/models/committee-parameters';
import { Observable, of, noop } from 'rxjs';
import { isNil } from 'lodash';
import { CommitteeMembership } from 'src/app/committee-meeting/models/committee-membership';
import { Parameter } from 'models-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { DealSignatureAndApproval } from 'src/app/committee-meeting/models/deal-signature-approval';

@Component({
  selector: 'app-signature-add',
  templateUrl: './signature-add.component.html',
  styleUrls: ['./signature-add.component.css'],
})
export class SignatureAddComponent extends AuditComponent implements OnInit {
  signature: Signature;
  parameters: CommitteeParameters;
  submitted: boolean;
  permanentMembers: any[] = [];
  executiveCommittees: any[] = [];
  meetingType: string;
  committeeMeetingType: Parameter;
  committeeMemberships: CommitteeMembership[] = [];

  constructor(
    private committeeService: CommitteeService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.signature = new Signature();
    this.parameters = new CommitteeParameters();
  }

  async ngOnInit() {
    console.log(this.data);
    !isNil(this.data.signature) ? Object.assign(this.signature, this.data.signature) : noop();
    await this.getExecutiveCommitteeTitles();
    await this.setCommitteeMeetingType();
    if (this.data.signature == undefined || this.data.signature == null) {
      this.setSignatureDeals();
    }
  }

  setAttributs() {
    this.signature = this.data.signature;
  }

  getCommitteeMembershipByType() {
    this.committeeService.getMembershipByType(this.meetingType).subscribe((res) => {
      res.map((member) => {
        let user: CommitteeMembership = Object.assign(new CommitteeMembership(), member);
        user.votingDisabled = !member.permanent;
        this.committeeMemberships.push(user);
      });
    });
  }

  setCommitteeMeetingType() {
    this.committeeService
      .getCommitteeSummary(this.data.committeeId)
      .toPromise()
      .then((res) => {
        this.meetingType = res.committeeType.value;
        this.committeeMeetingType = res.committeeType;
        this.getPermanentMember(true);
        this.getCommitteeMembershipByType();
      });
  }

  transformParams(users): Observable<any> {
    users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(users);
  }

  validSave(): boolean {
    return !isNil(this.signature.permanentMember);
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (this.data.mode == 'add') {
      this.committeeService.saveCommitteeSignature(this.data.committeeId, this.signature).subscribe(
        () => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        },
        (err) => {
          if (err.status == 400) {
            this.dataChangeEvent.emit('error');
            this.closeEvent.emit('error');
          }
        },
      );
    } else {
      this.committeeService.updateCommitteeSignature(this.signature).subscribe(
        () => {
          this.dataChangeEvent.emit();
          this.closeEvent.emit();
        },
        (err) => {
          if (err.status == 400) {
            this.dataChangeEvent.emit('error');
            this.closeEvent.emit('error');
          }
        },
      );
    }
  }

  getPermanentMember(permanent: boolean) {
    this.committeeService
      .getCommiteeUserMembership(this.committeeMeetingType.id, permanent)
      .pipe(switchMap((users) => this.transformParams(users)))
      .subscribe((res) => {
        this.permanentMembers = [...res];
        console.log('permanent users', this.permanentMembers);
      });
  }

  getExecutiveCommitteeTitles() {
    this.committeeService
      .getExecutiveCommitteeParams()
      .toPromise()
      .then((res) => {
        this.executiveCommittees = [...res];
      });
  }
  cancel() {
    this.closeEvent.emit();
  }

  onPermanentMemberSelect(event) {
    console.log('permanet selected==>', event);
    isNil(event.position) ? noop : (this.signature.privateEquityTitle = event.position.value);
    console.log(this.committeeMemberships);
    this.committeeMemberships
      .filter((elt) => elt.user.id == event.id)
      .map((res) => {
        console.log('result ', res);
        this.signature.exCommiteeTitle = res.exCommitteeTitle;
      });
  }

  setSignatureDeals() {
    this.committeeService.getTopicsByCommitteeId(this.data.committeeId).subscribe((res) => {
      res.map((topic) => {
        let dealSignatureAndAproval: DealSignatureAndApproval = new DealSignatureAndApproval();
        dealSignatureAndAproval.approval = false;
        dealSignatureAndAproval.signature = false;
        dealSignatureAndAproval.deal = topic.deal;
        this.signature.dealSignatureAndApprovals.push(dealSignatureAndAproval);
      });
    });
  }
}
