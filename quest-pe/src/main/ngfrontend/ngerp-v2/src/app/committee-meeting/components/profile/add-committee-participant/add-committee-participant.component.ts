import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { CommitteeParticipant } from '../../../models/committee-participant';
import { GlobalMessageService } from '../../../../utils/services/global-message.service';
import { CommitteeService } from '../../../services/committee.service';
import { ConfirmationDialogService } from 'window-lib';

@Component({
  selector: 'app-add-committee-participant',
  templateUrl: './add-committee-participant.component.html',
  styleUrls: ['./add-committee-participant.component.css'],
})
export class AddCommitteeParticipantComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  participant: any;
  participants: any[] = [];
  committeeParticipants: any[] = [];
  participantToUpdate: any;

  constructor(
    private globalMessageService: GlobalMessageService,
    private committeeService: CommitteeService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.initData();
  }

  initData() {
    this.participant = this.data.participant;
    this.participants = this.data.participants;
    this.committeeParticipants = this.data.committeeParticipants;
    if (this.data.updateParticipantMode) this.participantToUpdate = this.data.participantToUpdate;
  }

  submitParticipant() {
    if (this.data.updateParticipantMode) {
      this.replaceParticipant();
    } else {
      this.addParticipant();
    }
  }

  addParticipant() {
    if (!isNil(this.participant)) {
      if (this.committeeParticipants.some((participant) => participant.user.id == this.participant.id)) {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Info,
          'Participant is already existing!',
        );
      } else {
        let newParticipant = this.data.lastCommitteeMembershipConfigUsers.filter(
          (member) => member.user.id == this.participant.id,
        )[0];
        if (isNil(newParticipant)) {
          newParticipant = new CommitteeParticipant();
          newParticipant.user = this.participant;
          newParticipant.newUser = true;
        }
        this.committeeParticipants.push(newParticipant);
        this.dataChangeEvent.emit(this.committeeParticipants);
        this.close();
      }
    }
  }

  replaceParticipant() {
    if (this.committeeParticipants.some((participant) => participant.user.id == this.participant.id)) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Info,
        'Participant is already existing!',
      );
    } else {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to update this participant ?')
        .subscribe(() => {
          this.committeeService.removeParticipant(this.data.committeeID, this.participantToUpdate.id).subscribe(() => {
            let newParticipant = new CommitteeParticipant();
            newParticipant.user = this.participant;
            newParticipant.newUser = true;
            this.committeeService.saveCommitteeParticipant(this.data.committeeID, newParticipant).subscribe((res) => {
              let index = this.committeeParticipants.indexOf(this.participantToUpdate);
              if (index !== -1) {
                this.committeeParticipants[index] = res;
              }
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Participant had been updated successfully',
              );
              this.dataChangeEvent.emit(this.committeeParticipants);
              this.participant = null;
              this.participantToUpdate = null;
              this.close();
            });
          });
        });
    }
  }
  close() {
    this.closeEvent.emit();
  }
}
