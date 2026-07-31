import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TEAM_MEMBER_CONFIG } from '../../../team/team.config';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_CONTACT } from 'window-lib';
import { AddContactTeamsGroupMembersComponent } from '../add-contact-teams-group-members/add-contact-teams-group-members.component';

@Component({
  selector: 'app-contact-teams-groups',
  templateUrl: './contact-teams-groups.component.html',
  styleUrls: ['./contact-teams-groups.component.css'],
})
export class ContactTeamsGroupsComponent implements OnInit {
  @Input() teamMembersGroups: any[] = [];
  @Output() teamMembersGroupsChanged = new EventEmitter();
  teamMembersGroupMembers: any[] = [];
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {}
  getTeamMemberGroupIcon(teamMembersGroup: any) {
    let isEditable: boolean = teamMembersGroup.type === 'Simple' && teamMembersGroup.teamMembers.length !== 0;
    return isEditable ? 'fas fa-edit' : 'fas fa-plus';
  }

  getTeamMemberIconLabel(teamMembersGroup: any): string {
    let isEditable: boolean = teamMembersGroup.type === 'Simple' && teamMembersGroup.teamMembers.length !== 0;
    return isEditable ? 'Edit Team Member' : 'Add Team Member';
  }
  removeFromTemMembers(teamMembersGroup, teamMember: any) {
    this.teamMembersGroups
      .find((teamGroup) => teamGroup.fieldName == teamMembersGroup.fieldName)
      .teamMembers.splice(
        this.teamMembersGroups
          .find((teamGroup) => teamGroup.fieldName == teamMembersGroup.fieldName)
          .teamMembers.indexOf(teamMember),
        1,
      );
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    console.log(event);
    overlaypanel.toggle(event);
  }
  addEditTeamMemberGroup(teamMemberGroup: any) {
    let data: any = {};
    let windowConf = { ...TEAM_MEMBER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addMemberContact;
    data.teamMembersGroupMembers = this.teamMembersGroupMembers;
    data.teamMemberGroup = teamMemberGroup;
    console.log(teamMemberGroup);
    this.windowService
      .openWindow(
        AddContactTeamsGroupMembersComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Add Member'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res: any) => {
          let members: any[] = teamMemberGroup.teamMembers;
          if (teamMemberGroup.type === 'Simple') {
            members.push(res[0]);
          } else if (teamMemberGroup.type === 'Multiple') {
            res.forEach((member) => {
              if (!teamMemberGroup.teamMembers.find((m) => m.id === member.id)) {
                members.push(member);
              } else {
                this.confirmationDialogService.displayAlertModal('Already Existing Member.');
              }
            });
          }

          this.teamMembersGroups.find((teamGroup) => teamGroup.fieldName == teamMemberGroup.fieldName).teamMembers =
            members;
          this.teamMembersGroupsChanged.emit(this.teamMembersGroups);
        });
      });
  }

  protected readonly event = event;
  protected readonly Array = Array;
}
