import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import {
  ConfirmationDialogService,
  WindowService,
  WindowConfigService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
} from 'window-lib';
import {
  ComponentIdentifierForVisibilityEnum,
  STableConfig,
  TableColumn,
  TeamMember,
  TeamGroup,
  EntityAuditEnum,
} from 'models-lib';
import { AddTeamGroupComponent } from '../add-team-group/add-team-group.component';
import { SMALL, LARGE } from 'utils-lib';
import { AlterTeamMemberComponent } from './alter-team-member/alter-team-member.component';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { UserProfile } from '../../../../profile/models/user';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { TableColumnTeamStructureService } from '../../../services/table-column-team-structure.service';
import { TableColumnEditorBackendService } from '../../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-team-member-accordion',
  templateUrl: './team-member-accordion.component.html',
  styleUrls: ['./team-member-accordion.component.css'],
})
export class TeamMemberAccordionComponent implements OnInit {
  @Input() team = new TeamGroup();
  @Input() readonly;
  @Output() close = new EventEmitter();
  @ViewChild('addMemberForm', { static: true }) addMemberForm: any;
  cols = [
    { field: 'Member', header: 'Role', width: '35%' },
    { field: 'type', header: 'Simple/Multiple', width: '60%' },
  ];
  tableColumns = TableColumnTeamStructureService.getTableColumnTeamStructure();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  formMemberDialogTitle: string = '';
  isAddMemberClicked = false;
  isSaveMemberClicked = false;
  memberForm: TeamMember = new TeamMember();
  member: TeamMember;
  oldMember: TeamMember = new TeamMember();
  componentName: any;
  isGlobalFundConfiguration: boolean = false;
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.TEAM_STRUCTURE_STABLE,
      this.tableColumns,
    );
  }
  editTeamGroupLabel() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addotherTeame;
    this.windowService
      .openWindowDeprecated(
        AddTeamGroupComponent,
        this.team,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_TEAM_LABEL),
      )
      .then((window) =>
        window.onDataChange.subscribe((newLabel) => {
          this.team.label = newLabel;
        }),
      );
  }

  viewHistory() {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: this.team, entityName: EntityAuditEnum.TEAM_GROUP, label: this.team.label };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }
  deleteTeamGroup() {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete this team group:  ${this.team.label} ?`)
      .subscribe(() => {
        this.close.emit();
      });
  }
  addMember() {
    this.windowService
      .openWindowDeprecated(
        AlterTeamMemberComponent,
        { isGlobalFundConfiguration: this.isGlobalFundConfiguration },
        this.windowConfigService.createConfig(SMALL, this.componentName.ADD_ROLE),
      )
      .then((window) =>
        window.onDataChange.subscribe((newMember) => {
          this.team.teamMemberList.push(newMember);
        }),
      );
  }
  editMember(member: TeamMember) {
    let data: any = {};
    data.member = member;
    data.isGlobalFundConfiguration = this.isGlobalFundConfiguration;
    this.windowService
      .openWindowDeprecated(
        AlterTeamMemberComponent,
        data,
        this.windowConfigService.createConfig(SMALL, this.componentName.EDIT_ROLE),
      )
      .then((window) =>
        window.onDataChange.subscribe((editedMember) => {
          member.id = editedMember.id;
          member.label = editedMember.label;
          member.type = editedMember.type;
          member.boardMember = editedMember.boardMember;
          member.investmentTeamMember = editedMember.investmentTeamMember;
          member.positions = [...editedMember.positions];
        }),
      );
  }

  removeMember(member) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete this team member:  ${member.label} ?`)
      .subscribe(() => {
        const index = this.team.teamMemberList.indexOf(member);
        this.team.teamMemberList.splice(index, 1);
      });
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.TEAM_STRUCTURE_STABLE)
      .subscribe();
  }
}
