import { TranslateService } from '@ngx-translate/core';
import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TeamMemberAccordionComponent } from './team-member-accordion/team-member-accordion.component';
import { WorkflowService } from '../../services/workflow.service';
import { TeamGroup, EntityAuditEnum, EntityEnum, NotificationTypeEnum, NotificationStatusEnum } from 'models-lib';
import {
  WindowService,
  WindowConfigService,
  Window,
  INTRO_CONFIG_ADMINISTRATION,
  ConfirmationDialogService,
} from 'window-lib';
import { AddTeamGroupComponent } from './add-team-group/add-team-group.component';
import { LARGE, SMALL } from 'utils-lib';
import { DefaultDealTeamComponent } from '../../../team/components/default-deal-team/default-deal-team.component';
import { isNil } from 'lodash';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
@Component({
  selector: 'app-teams',
  templateUrl: './teams.component.html',
  styleUrls: ['./teams.component.css'],
})
export class TeamsComponent extends Window implements OnInit {
  teams: TeamGroup[] = [];
  customWorkflowId: number;
  componentName: any;
  @Output() closeEvent = new EventEmitter();
  @ViewChild('teamsViewContainerRef', { read: ViewContainerRef, static: true }) teamsViewContainerRef;
  @ViewChild('addTeamForm', { static: true }) addTeamForm: any;
  constructor(
    private cfr: ComponentFactoryResolver,
    private workflowService: WorkflowService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private paramService: ParametersService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  ngOnInit() {
    if (this.data && this.data.readOnly) {
      this.customWorkflowId = 0;
    }
    if (!this.isGlobalFundConfigurationComponent()) {
      this.workflowService.getTeamDefinitionByCustomWorkflowId(this.customWorkflowId).subscribe((res) => {
        if (!isNil(this.data) && this.data.readOnly) {
          res = this.data.entity;
        }
        this.teams = res.teamGroupList;
        this.teams.forEach((team) => this.attachAccordionComponent(team));
      });
    } else {
      this.paramService.getFundLastTeamDefinition().subscribe((res) => {
        if (!isNil(this.data) && this.data.readOnly) {
          res = this.data.entity;
        }
        this.teams = res.teamGroupList;
        this.teams.forEach((team) => this.attachAccordionComponent(team));
      });
    }
  }
  addTeamGroup() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addotherTeame;
    this.windowService
      .openWindowDeprecated(
        AddTeamGroupComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_TEAM_GROUP),
      )
      .then((window) =>
        window.onDataChange.subscribe((newTeam) => {
          this.teams.push(newTeam);
          this.attachAccordionComponent(newTeam);
        }),
      );
  }
  attachAccordionComponent(teamGroup) {
    const teamMemberAccordionFactory = this.cfr.resolveComponentFactory(TeamMemberAccordionComponent);
    const teamMemberAccordionComponent = this.teamsViewContainerRef.createComponent(teamMemberAccordionFactory);
    teamMemberAccordionComponent.instance.team = teamGroup;
    teamMemberAccordionComponent.instance.readonly =
      !isNil(this.data) && this.data.readOnly ? this.data.readOnly : null;
    teamMemberAccordionComponent.instance.isGlobalFundConfiguration = this.isGlobalFundConfigurationComponent();
    teamMemberAccordionComponent.instance.close.subscribe(() => {
      teamMemberAccordionComponent.destroy();
      this.teams.splice(this.teams.indexOf(teamGroup), 1);
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    if (this.isGlobalFundConfigurationComponent()) {
      this.paramService.saveFundTeamDefinition(this.teams).subscribe(() => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Edit,
          EntityEnum.TEAM_DEFINITION,
        );
        this.closeEvent.emit();
      });
    } else {
      this.workflowService.saveTeamDefinition(this.customWorkflowId, this.teams).subscribe(
        () => {
          this.workflowService.emitWorkflowVersionChange();
          this.workflowService.refreshNewSnapshot();
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Edit,
            EntityEnum.TEAM_DEFINITION,
          );
        },
        (err) => {
          if (err.status == 400) {
            this.confirmationDialogService.displayAlertModal(err.error.message);
          } else {
            this.confirmationDialogService.displayAlertModal('An error occurred! Try again');
          }
        },
      );
    }
  }

  openDefaultDealTeamWindow() {
    this.windowService.openWindowDeprecated(
      DefaultDealTeamComponent,
      { customWorkflowId: this.customWorkflowId },
      SMALL,
    );
  }

  isGlobalFundConfigurationComponent(): boolean {
    return (
      !isNil(this.data) &&
      !isNil(this.data.isGlobalFundConfiguration) &&
      this.data.isGlobalFundConfiguration
    );
  }

  viewHistory() {
    let title = 'Revisions';
    var data = { entityName: EntityAuditEnum.TEAM_DEFINITION, relatedTo: this.isGlobalFundConfigurationComponent() };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }
}
