import { Component, Input, OnInit } from '@angular/core';
import { GrantTeam } from '../../models/GrantTeam';
import { GrantTeamService } from '../../services/grant-team.service';
import { UsersService } from '../../../user-management/services/users.services';
import { AIUser, Document, NotificationStatusEnum } from 'models-lib';
import { FtiGrant } from '../../models/FtiGrant';
import { UploadService } from '../../../utils/services/upload.service';
import { AddTeamMemberComponent } from '../../../team/components/add-team-member/add-team-member.component';
import { TEAM_MEMBER_CONFIG } from '../../../team/team.config';
import { WindowService, WindowConfigService } from 'window-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-grant-team',
  templateUrl: './grant-team.component.html',
  styleUrls: ['./grant-team.component.css'],
})
export class GrantTeamComponent implements OnInit {
  @Input() grant: FtiGrant;
  team: GrantTeam = new GrantTeam();
  usersList: AIUser[] = [];
  translateData: any;

  constructor(
    private grantTeamService: GrantTeamService,
    private userService: UsersService,
    private uploadService: UploadService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('GRANT').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit(): void {
    this.getGrantTeamByGrantId();
    this.getUsersList();
  }

  getUsersList() {
    this.userService.getActiveUsers().subscribe((users: AIUser[]) => {
      this.usersList = users;
    });
  }

  getGrantTeamByGrantId() {
    this.grantTeamService.getTeamByGrant(this.grant.id).subscribe((team: GrantTeam) => {
      if (team) {
        this.team = team;
        this.loadTeamMembersImages();
      }
    });
  }

  saveTeam() {
    this.team.grantId = this.grant.id;
    this.grantTeamService.saveTeam(this.team).subscribe((res: GrantTeam) => {
      this.team = res;
    });
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      this.translateData.MEMBERS_SAVED,
    );
  }

  async loadTeamMembersImages() {
    if (!this.team) {
      return;
    }

    for (let manager of this.team.investmentSupportManager) {
      if (manager.image) {
        manager.image.blobPath = await this.downloadAndSetBlobPath(manager.image);
      }
    }

    for (let manager of this.team.financialDirector) {
      if (manager.image) {
        manager.image.blobPath = await this.downloadAndSetBlobPath(manager.image);
      }
    }

    if (this.team.generalDirector && this.team.generalDirector.image) {
      this.team.generalDirector.image.blobPath = await this.downloadAndSetBlobPath(this.team.generalDirector.image);
    }
  }

  async downloadAndSetBlobPath(document: Document): Promise<string> {
    const img = await this.uploadService.downloadFile(document.id).toPromise();
    return new Promise<string>((resolve) => {
      const reader = new FileReader();
      reader.addEventListener('load', () => {
        resolve(reader.result as string);
      });
      reader.readAsDataURL(img);
    });
  }

  cancel() {}

  addTeamMember(teamMember: string) {
    let data: any = {
      teamMember: this.getTeamMemberArray(teamMember),
      usersList: this.usersList,
    };

    this.windowService
      .openWindow(AddTeamMemberComponent, data, this.windowConfigService.createConfig(TEAM_MEMBER_CONFIG, 'Add Member'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((user: AIUser) => {
          this.updateTeamMemberArray(teamMember, user);
        });
      });
  }

  removeUserFromTeamMembers(user: AIUser, type: string) {
    const teamMemberArray = this.getTeamMemberArray(type);
    const index = teamMemberArray.indexOf(user);
    if (index !== -1) {
      teamMemberArray.splice(index, 1);
    }
    this.updateTeamMemberArray(type, null);
  }

  private getTeamMemberArray(teamMember: string): AIUser[] {
    switch (teamMember) {
      case 'investmentSupportManager':
        return this.team.investmentSupportManager;
      case 'financialManager':
        return this.team.financialDirector;
      case 'generalManager':
        return this.team.generalDirector ? [this.team.generalDirector] : [];
      default:
        return [];
    }
  }

  private updateTeamMemberArray(teamMember: string, user: AIUser) {
    const teamMemberArray = this.getTeamMemberArray(teamMember);
    if (teamMember === 'generalManager') {
      this.team.generalDirector = user;
    } else if (user != null) {
      teamMemberArray.push(user);
    }
  }
}
