import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { UserProfile } from '../../models/user';
import { ProfilesService } from '../../services/profiles.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

import { SearchService } from 'src/app/utils/services/search.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-add-user-profile',
  templateUrl: './add-user-profile.component.html',
  styleUrls: ['./add-user-profile.component.css'],
})
export class AddUserProfileComponent extends AuditComponent implements OnInit {

  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  roles: any[] = [];
  workflowVersions: any[] = [];
  user: UserProfile = new UserProfile();
  submitted: Boolean = false;

  isWorkflowDialogVisible: boolean = false;
  selectedWorkflowVersion: { roleTitleList: { id: number; label: string; type: string }[]; workflowVersionDto: string };
  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private profileService: ProfilesService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    if (!isNil(this.data)) {
      console.log({ data: this.data });
      this.user = this.data.user;
    }
    this.getParameters();
  }

  handleRoleRefSelection() {
    const allRolesFromAllWorkflows = [];
    this.workflowVersions.map((workflow) => workflow.roleTitleList.map((role) => allRolesFromAllWorkflows.push(role)));
    const selectedRoles = [];
    console.log({ allRolesFromAllWorkflows });
    console.log({ loadRoles: this.user.roles });
    this.user.roles.map((loadedRole) => {
      selectedRoles.push(allRolesFromAllWorkflows.find((paramRole) => paramRole.id == loadedRole.id));
    });
    console.log({ selectedRoles });
  }
  // getRoleStringList(roles: { role: String }[]) {
  //   let rolesStringList = roles.map(roleObj => roleObj.role.replace(" ", "_").toUpperCase());
  //   return rolesStringList;
  // }

  getParameters() {
    let obj: any = {};
    this.profileService
      .getAllRoles()
      .subscribe(
        (result: { roleTitleList: { id: number; label: string; type: string }[]; workflowVersionDto: string }[]) => {
          if (result.length > 0) {
            this.selectedWorkflowVersion = result[0];
            this.roles = result[0].roleTitleList;
            this.workflowVersions = result;
            this.handleRoleRefSelection();
          }
        },
      );
  }

  save(invalidForm: Boolean) {
    // this.user.roles.length != 0 ? this.user.roles = [...this.getRoleStringList(this.user.roles)]:noop();
    this.submitted = true;
    if (invalidForm) {
      return;
    }

    if (!this.validUserSave()) {
      return;
    }

    this.profileService.addUserProfile(this.user).subscribe(
      (res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Problem occured during the save',
          'error',
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  validUserSave() {
    return !isNil(this.user.name);
  }

  updateRolesParameters() {
    // if(this.selectedWorkflowVersion != null){
    //   this.roles = this.selectedWorkflowVersion.roleTitleList;
    // }
    this.isWorkflowDialogVisible = false;
  }
}
