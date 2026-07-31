import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { PresenceForm } from 'src/app/committee-meeting/models/presence-form';
import { switchMap } from 'rxjs/operators';
import { Observable, of, noop } from 'rxjs';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { CommitteeParameters } from 'src/app/committee-meeting/models/committee-parameters';
import { isNil } from 'lodash';
import { CommitteeMembership } from 'src/app/shareholders-and-governance/models/committee-membership';
import { PresenceFormTopic } from 'src/app/committee-meeting/models/presence-form-topic';
import { Parameter } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-presence-form-add',
  templateUrl: './presence-form-add.component.html',
  styleUrls: ['./presence-form-add.component.css'],
})
export class PresenceFormAddComponent extends AuditComponent implements OnInit {
  presForm: PresenceForm;
  parameters: CommitteeParameters;
  submitted: boolean;
  nonPermanentMembers: any[] = [];
  meetingType: string;
  committeeMemberships: any[] = [];
  executiveCommittees: any[] = [];
  committeeMeetingType: Parameter;

  constructor(
    private committeeService: CommitteeService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
    this.presForm = new PresenceForm();
    this.parameters = new CommitteeParameters();
  }

  ngOnInit() {
    console.log('data=>', this.data);
    !isNil(this.data.presenceForm) ? Object.assign(this.presForm, this.data.presenceForm) : noop();
    this.setCommitteeMeetingType();
    this.setPresenceFormTopics();
  }

  setPresenceFormTopics() {
    this.committeeService.getTopicsByCommitteeId(this.data.committeeId).subscribe((res) => {
      res.map((topic) => {
        if (this.presForm.topics.filter((elt) => elt.committeeTopic.id == topic.id).length == 0) {
          let presenceFormTopic = new PresenceFormTopic();
          presenceFormTopic.committeeTopic = topic;
          this.presForm.topics.push(presenceFormTopic);
        }
      });
      console.log('presenceform topics==>', this.presForm.topics);
    });
  }

  getNonPermanentMember(permanent: boolean) {
    this.committeeService
      .getCommiteeUserMembership(this.committeeMeetingType.id, permanent)
      .pipe(switchMap((users) => this.transformParams(users)))
      .subscribe((res) => {
        this.nonPermanentMembers = [...res];
        console.log('permanent users', this.nonPermanentMembers);
      });
  }

  handleChange(presenceFormTopic: PresenceFormTopic, index: number, isSignature: boolean) {
    console.log('switch button ', presenceFormTopic);
    console.log(this.presForm.topics[index]);
    isSignature
      ? (this.presForm.topics[index].signature = !this.presForm.topics[index].signature)
      : (this.presForm.topics[index].approved = !this.presForm.topics[index].approved);
  }

  setCommitteeMeetingType() {
    this.committeeService.getCommitteeSummary(this.data.committeeId).subscribe((res) => {
      this.meetingType = res.committeeType.value;
      this.committeeMeetingType = res.committeeType;
      this.getNonPermanentMember(false);
      this.getCommitteeMembershipByType();
    });
  }

  getCommitteeMembershipByType() {
    this.committeeService.getMembershipByType(this.meetingType).subscribe((res) => {
      res.map((member) => {
        let user: CommitteeMembership = Object.assign(new CommitteeMembership(), member);
        this.committeeMemberships.push(user);
      });
    });
  }

  onNonPermanentMemberSelect(event) {
    console.log('non permanet selected==>', event);
    isNil(event.position) ? noop : (this.presForm.privateEquityTitle = event.position.value);
    console.log(this.committeeMemberships);
    this.committeeMemberships
      .filter((elt) => elt.user.id == event.id)
      .map((res) => {
        console.log('result ', res);
        this.presForm.exCommiteeTitle = res.exCommitteeTitle;
      });
  }

  transformParams(users): Observable<any> {
    users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(users);
  }

  validSave(): boolean {
    return !isNil(this.presForm.nonPermanentMember);
  }

  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    console.log('this.presForm to be saved ==>', this.presForm);
    if (this.data.mode == 'add') {
      this.committeeService.saveCommitteePresenceForm(this.data.committeeId, this.presForm).subscribe(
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
      this.committeeService.updateCommitteePresenceForm(this.presForm).subscribe(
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

  cancel() {
    this.closeEvent.emit();
  }
}
