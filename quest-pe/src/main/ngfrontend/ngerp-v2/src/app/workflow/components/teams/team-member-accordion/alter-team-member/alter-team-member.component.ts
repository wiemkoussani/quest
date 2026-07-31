import { Component, EventEmitter, OnInit, Output, ViewChild, Input, Renderer2, ElementRef } from '@angular/core';
import { TeamMember } from 'models-lib';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { UsersService } from 'src/app/user-management/services/users.services';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-alter-team-member',
  templateUrl: './alter-team-member.component.html',
  styleUrls: ['./alter-team-member.component.css'],
})
export class AlterTeamMemberComponent extends AuditComponent implements OnInit {
  @Input() data;
  @ViewChild('addMemberForm', { static: true }) addMemberForm: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() daelTeam = false;
  teamMember: TeamMember = null;
  memberForm: TeamMember = new TeamMember();
  isSaveClicked: boolean = false;
  userPositions: any[] = [];
  constructor(
    private usersService: UsersService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }
  ngOnInit() {
    if (this.data != null && !isNil(this.data.member)) {
      this.teamMember = this.data.member;
      this.memberForm = JSON.parse(JSON.stringify(this.teamMember));
      console.log(this.memberForm);
      isNil(this.memberForm.boardMember) ? (this.memberForm.boardMember = false) : noop();
      isNil(this.memberForm.investmentTeamMember) ? (this.memberForm.investmentTeamMember = false) : noop();
    }
    this.addMemberForm.control.markAsUntouched();
    this.addMemberForm.control.markAsPristine();
    this.getUserPositions();
  }

  cancel() {
    this.closeEvent.emit();
  }
  alterTeamMember() {
    this.isSaveClicked = true;
    if (this.addMemberForm.form.valid) {
      if (
        this.teamMember != null &&
        this.memberForm.label != this.teamMember.label &&
        this.memberForm.type != this.teamMember.type
      ) {
        this.memberForm.id = null;
      }
      this.dataChangeEvent.emit(this.memberForm);
      this.closeEvent.emit();
    }
  }

  isGlobalFundConfigurationComponent(): boolean {
    return (
      !isNil(this.data) &&
      !isNil(this.data.isGlobalFundConfiguration) &&
      this.data.isGlobalFundConfiguration
    );
  }
  getUserPositions() {
    this.usersService.getUserPosition().subscribe((res) => {
      this.userPositions = [...res];
    });
  }
}
