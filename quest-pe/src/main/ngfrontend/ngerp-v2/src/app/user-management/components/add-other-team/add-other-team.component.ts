import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { TeamManagement, NotificationStatusEnum } from 'models-lib';
import { FormGroup } from '@angular/forms';
import { OtherTeamService } from '../../services/other-team.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-add-other-team',
  templateUrl: './add-other-team.component.html',
  styleUrls: ['./add-other-team.component.css'],
})
export class AddOtherTeamComponent extends AuditComponent implements OnInit {
    @Output() dataChangeEvent = new EventEmitter();
    @Output() closeEvent = new EventEmitter();
    @Input() data;
  @ViewChild('TeamForm', { static: true }) teamForm: FormGroup;
  submitted: boolean = false;
  team: TeamManagement = new TeamManagement();
  alreadyExists: boolean;
  originalEmail: string = '';

  constructor(
    private otherTeamService: OtherTeamService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.alreadyExists = false;
    if (this.data != null) {
      this.team = this.data.team;
      this.originalEmail = this.team.email;
    }
  }

  validateEmail() {
    if (this.team.email != null) {
      if (this.team.email.length > 0) {
        this.otherTeamService.emailValidation(this.team.email).subscribe((res) => {
          this.alreadyExists = res && this.originalEmail != this.team.email;
          console.log(res);
        });
      }
    }
  }

  save(inValid: boolean) {
    this.submitted = true;
    console.log(this.team);
    if (inValid) {
      console.log('inValid');
      console.log(inValid);
      return;
    }
    if (this.teamForm.invalid || this.alreadyExists) {
      console.log('this.teamForm.valid');
      console.log(!this.teamForm.valid);
      return;
    }
    this.otherTeamService.saveTeams(this.team).subscribe(
      (res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'The Team Has Been Added succefully',
          'Success',
        );
        this.dataChangeEvent.emit(this.team);
        this.closeEvent.emit();
      },
      (error) =>
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Some fields may contain code injection',
          'Code Injection',
        ),
    );
  }
  cancel() {
    this.closeEvent.emit();
  }
}
