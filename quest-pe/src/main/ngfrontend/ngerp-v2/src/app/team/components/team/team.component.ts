import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Team, User, NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TeamService } from '../../services/team.service';
import { isNil, isUndefined } from 'lodash';
import { SearchDirective, ImgUtilsService, AuditComponent } from 'utils-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { Observable, of } from 'rxjs';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_PIPELINE,
  INTRO_CONFIG_PORTFOLIO,
} from 'window-lib';
import { AddTeamMemberComponent } from '../add-team-member/add-team-member.component';
import { TEAM_MEMBER_CONFIG } from '../../team.config';
import { UploadService } from '../../../utils/services/upload.service';
import { catchError, map } from 'rxjs/operators';
import { DomSanitizer } from '@angular/platform-browser';

@Component({
  selector: 'app-team',
  templateUrl: './team.component.html',
  styleUrls: ['./team.component.css'],
  providers: [],
})
export class TeamComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;
  @ViewChild('revision', {
    read: ViewContainerRef,
    static: false,
  })
  revisionModuleContainerRef: ViewContainerRef;

  @Input() deal: any;
  @Input() data: any = { isDefaultTeamMode: false };
  @Input() teamDefinition: any;
  team: Team = new Team();
  usersList: any[];
  dynamicDealTeamId: number;
  teamMemberToAiUser: Map<any, any> = new Map<any, any>();
  loadedTeamMemberInstance: any[];
  filtredUsers: any[] = [];
  isVisible: boolean = true;
  isLoading: boolean = true;
  revisionId: number;
  protected readonly Array = Array;

  constructor(
    sharedService: SharedAuditService,
    private teamService: TeamService,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService: ModuleLoadService,
    protected renderer: Renderer2,
    protected elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private imgUtilsService: ImgUtilsService,
  ) {
    super(sharedService);
    this.usersList = [];
  }

  async ngOnInit() {
    if (!this.data.readOnly) {
      this.revisionId = 0;
    } else {
      this.revisionId = this.data.revisionId;
    }
    await this.getTeamParametersAndLoadTeamMembers();
    this.isLoading = false;
  }

  async getTeamParametersAndLoadTeamMembers() {
    if (this.isFundRelated()) {
      this.teamService.getFundTeamParameters(this.data.fund.id).subscribe(async (res) => {
        this.convertUsers(res);
        this.teamDefinition = res.teamGroupList.length == 0 ? null : { teamGroupList: res.teamGroupList };
        await this.getDynamicFundTeamById(this.data.fund.id, this.data.revisionId)
          .toPromise()
          .then((res) => this.initTeamMemberToAiUser(res));
      });
    } else {
      await this.teamService
        .getDealParameters()
        .toPromise()
        .then(async (res) => {
          this.convertUsers(res);
          if (this.teamDefinition != null && !this.data.isDefaultTeamMode) {
            await this.getDynamicDealTeamByDeal(this.data.deal.id, this.data.revisionId)
              .toPromise()
              .then((res) => this.initTeamMemberToAiUser(res));
          } else if (this.data.isDefaultTeamMode) {
            this.teamDefinition = this.data.teamDefinition;
            this.initTeamMemberToAiUser({ teamMemberInstanceList: this.data.office.defaultTeamMembers });
          }
        });
    }
  }

  convertUsers(data: any) {
    for (let list of data.aiUsers) {
      let converted: User = new User();
      converted = converted.convertUserWithImageListDTO(list);
      this.usersList.push(converted);
    }
  }

  getDynamicDealTeamByDeal(dealId, revisionId): Observable<any> {
    if (revisionId == null) {
      return this.teamService.getDynamicDealTeamByDeal(dealId);
    }
    return this.teamService.getDynamicDealTeamByDealAtSpecificRevision(dealId, revisionId);
  }

  getDynamicFundTeamById(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.teamService.getDynamicFundTeamById(id);
    }
    return this.teamService.getDynamicFundTeamByIdAtSpecificRevision(id, revisionId);
  }

  initTeamMemberToAiUser(fetchResult: {
    teamMemberInstanceList: any[];
    id?: number;
    dealId?: number;
    teamDefinitionId?: number;
  }) {
    if (this.data.entityName == 'DynamicDealTeam' || this.data.entityName == 'DynamicFundTeam') {
      this.isVisible = false;
    }
    if (this.isVisible) this.insertRevisionModule(fetchResult);
    this.dynamicDealTeamId = isUndefined(fetchResult.id) ? null : fetchResult.id;
    this.loadedTeamMemberInstance = fetchResult.teamMemberInstanceList;
    if (this.data.entityName == 'DynamicDealTeam' || this.data.entityName == 'DynamicFundTeam') {
      if (this.isFundRelated()) {
        this.loadedTeamMemberInstance = this.data.teamDefinition.teamMemberInstanceList;
        this.setTeamMemberToAiUserFromTeamGroupList(this.teamDefinition.teamGroupList);
      } else {
        this.teamDefinition = this.data.teamDefinition;
        this.loadedTeamMemberInstance = this.teamDefinition.teamMemberInstanceList;
        this.setTeamMemberToAiUserFromTeamGroupList(this.data.teamGroupList);
      }
    } else {
      this.setTeamMemberToAiUserFromTeamGroupList(this.teamDefinition.teamGroupList);
    }
  }

  setTeamMemberToAiUserFromTeamGroupList(teamGroupList: any[]) {
    teamGroupList.map((teamGroup) =>
      teamGroup.teamMemberList.map((teamMember: { id: any; type: string }) => {
        const matchedInstanceList = this.loadedTeamMemberInstance.filter(
          (instance) => instance.teamMember.id == teamMember.id,
        );
        if (matchedInstanceList.length > 0) {
          this.teamMemberToAiUser.set(
            teamMember,
            teamMember.type != 'Multiple'
              ? [this.fetchFromSuggestions(matchedInstanceList[0].concreteUser)]
              : this.fetchFromSuggestions(matchedInstanceList.map((instance) => instance.concreteUser)),
          );
        } else {
          this.teamMemberToAiUser.set(teamMember, []);
        }
      }),
    );
  }

  fetchFromSuggestions(aiUser: any) {
    if (Array.isArray(aiUser) && aiUser.length > 0) {
      const users: any[] = [];
      aiUser.map((aiUser) => {
        let foundUser: User = this.usersList.find((user) => user.id == aiUser.id);
        this.setUserImage(foundUser);
        users.push(foundUser);
      });
      return users;
    }
    let foundUser: User = this.usersList.find((user) => user.id == aiUser.id);
    this.setUserImage(foundUser);
    return foundUser;
  }

  setUserImage(user: User) {
    if (user?.image?.id != null) {
      user.image = this.imgUtilsService.getSideImageFromService(user?.image?.id);
    }
  }

  saveDynamicDealTeam() {
    const teamMemberInstanceList = this.toTeamMemberInstanceList();
    const dynamicDealTeam = this.isFundRelated()
      ? {
          id: this.dynamicDealTeamId,
          fundId: this.data.fund.id,
          teamMemberInstanceList,
        }
      : {
          id: this.dynamicDealTeamId,
          dealId: this.deal.id,
          teamMemberInstanceList,
        };
    console.log(dynamicDealTeam);
    if (this.isFundRelated()) {
      this.teamService.saveDynamicFundTeam(dynamicDealTeam).subscribe((res) => {
        this.dynamicDealTeamId = res.id;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Info,
          'The team was successfully saved',
          'Confirmed',
        );
      });
    } else {
      this.teamService.saveDynamicDealTeam(dynamicDealTeam).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Info,
          'The team was successfully saved',
          'Confirmed',
        );
      });
    }
  }

  saveOfficeDefaultTeam() {
    this.data.office.defaultTeamMembers = this.toTeamMemberInstanceList();
    this.teamService.saveDealTeamParameters(this.data.office).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Info,
        'The team was successfully saved',
        'Confirmed',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  toTeamMemberInstanceList() {
    const teamMemberInstanceList = [];
    this.teamMemberToAiUser.forEach((AIUser, teamMember) => {
      if (Array.isArray(AIUser)) {
        AIUser.map((user) =>
          teamMemberInstanceList.push({
            teamMember,
            concreteUser: this.removeImagesFromUserToSave(user),
          }),
        );
      } else {
        teamMemberInstanceList.push({ teamMember, concreteUser: this.removeImagesFromUserToSave(AIUser) });
      }
    });
    return teamMemberInstanceList;
  }

  removeImagesFromUserToSave(user: User) {
    if (user != null) {
      const modifiedUser = { ...user };
      delete modifiedUser.image;
      return modifiedUser;
    }
    return user;
  }

  cancel() {}

  isFundRelated(): boolean {
    return !isNil(this.data) && !isNil(this.data.fund);
  }

  isDealRelated(): boolean {
    return !isNil(this.deal);
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  addEditTeamMember(teamMember: any) {
    let windowConf = { ...TEAM_MEMBER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.teamMemberAssignment;
    let data: any = {};
    data.usersList = this.usersList;
    data.teamMember = teamMember;
    data.teamMemberUsers = this.getTeamMemberAssignedUsers(teamMember);
    this.windowService
      .openWindow(AddTeamMemberComponent, data, this.windowConfigService.createConfig(windowConf, 'Add Member'))
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((user: any) => {
          let users: any[] = [];
          this.setUserImage(user);
          if (teamMember.type === 'Simple') {
            users.push(user);
          } else if (teamMember.type === 'Multiple') {
            users = this.getTeamMemberAssignedUsers(teamMember);
            if (!users.find((u) => u.id === user.id)) {
              users.push(user);
            } else {
              this.confirmationDialogService.displayAlertModal('Already Existing Member.');
            }
          }
          this.teamMemberToAiUser.set(teamMember, users);
        });
      });
  }

  removeUserFromTemMembers(teamMember: any, teamMemberUser: any) {
    let users: any[] = this.getTeamMemberAssignedUsers(teamMember);
    users.splice(users.indexOf(teamMemberUser), 1);
    this.teamMemberToAiUser.set(teamMember, users);
  }

  getTeamMemberAssignedUsers(teamMember: any) {
    return Array.isArray(this.teamMemberToAiUser.get(teamMember))
      ? this.teamMemberToAiUser.get(teamMember)
      : [this.teamMemberToAiUser.get(teamMember)];
  }

  getTeamMemberSorM(teamMember: any): string {
    return teamMember.type === 'Simple' ? 'Single' : teamMember.type;
  }

  getTeamMemberIcon(teamMember: any): string {
    let isEditable: boolean = teamMember.type === 'Simple' && this.getTeamMemberAssignedUsers(teamMember).length !== 0;
    return isEditable ? 'fas fa-edit' : 'fas fa-plus';
  }

  getTeamMemberIconLabel(teamMember: any): string {
    let isEditable: boolean = teamMember.type === 'Simple' && this.getTeamMemberAssignedUsers(teamMember).length !== 0;
    return isEditable ? 'Edit Team Member' : 'Add Team Member';
  }

  private insertRevisionModule(teamDefinition) {
    var data = { entity: teamDefinition };
    if (this.isFundRelated()) {
      data['entityName'] = EntityAuditEnum.DYNAMIC_FUND_TEAM;
      data['fund'] = this.data.fund;
    } else {
      data['entityName'] = EntityAuditEnum.DYNAMICDEALTEAM;
      data['deal'] = this.deal;
      data['teamGroupList'] = this.teamDefinition.teamGroupList;
    }
    if (this.revisionModuleContainerRef != null) {
      this.moduleLoadService.loadModule(RevisionsListComponent).then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(RevisionsListComponent);
        const component = factory.create(this.revisionModuleContainerRef.parentInjector);
        component.instance.data = data;
        this.revisionModuleContainerRef.insert(component.hostView);
      });
    }
  }
}
