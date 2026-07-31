import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import {
  ComponentIdentifierForVisibilityEnum,
  STableConfig,
  TableColumn,
  TeamManagement,
  EntityAuditEnum,
  NotificationStatusEnum,
} from 'models-lib';
import { OtherTeamService } from '../../services/other-team.service';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
} from 'window-lib';
import { AddOtherTeamComponent } from '../add-other-team/add-other-team.component';
import { ADD_OTHER_TEAM, OTHER_TEAM } from '../../user-management.config';
import { tap } from 'rxjs/operators';
import { isUndefined } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TableColumnsTeamsMailsService } from '../../services/table-columns-teams-mail';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-other-team',
  templateUrl: './other-team.component.html',
  styleUrls: ['./other-team.component.css'],
})
export class OtherTeamComponent implements OnInit {
  @ViewChild('table', { static: true }) table: Table;
  teamList: TeamManagement[] = [];
  totalRecords: number;
  itemsPerPage: number = 10;
  componentName: any;
  deleteThis: string = '';
  teamsEmail: string = '';
  deleted: string = '';
  constructor(
    private otherTeamService: OtherTeamService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });

    this.translateService.get('DELETION').subscribe((translation) => {
      this.deleteThis = translation.DELETE_THIS;
    });
    this.translateService.get('FUND').subscribe((translation) => {
      this.teamsEmail = translation.TEAMS_EMAIL;
    });
    this.translateService.get('DETAIL').subscribe((translation) => {
      this.deleted = translation.DELETED;
    });
  }
  tableColumns = TableColumnsTeamsMailsService.getTableColumnsTeamsMails();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: true,
    includeSort: true,
    isSearchEnabled: false,
  };

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.TEAMS_MAILING_STABLE,
      this.tableColumns,
    );
    this.getTeams();
  }

  add() {
    let windowConf = { ...ADD_OTHER_TEAM };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addotherTeame;
    this.windowService
      .openWindowDeprecated(
        AddOtherTeamComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_TEAM),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.refreshPage();
        });
      });
  }
  edit(team: TeamManagement) {
    let windowConf = { ...ADD_OTHER_TEAM };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addotherTeame;
    let data = { team };
    this.windowService
      .openWindowDeprecated(
        AddOtherTeamComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_TEAM),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.refreshPage();
        });
      });
  }
  delete(team: TeamManagement) {
    this.confirmationDialogService.displayConfirmModal(`${this.deleteThis} ${this.teamsEmail}`).subscribe(() => {
      this.otherTeamService.deleteTeam(team.id).subscribe(
        () => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `${this.teamsEmail} ${this.deleted}`,
          );
          this.refreshPage();
        },
        (error) => console.log(error),
      );
    });
  }

  viewHistory(team: TeamManagement) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: team, entityName: EntityAuditEnum.OTHER_TEAM };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  refreshPage() {
    this.getTeams();
    this.totalRecords = this.teamList.length;
    if (!isUndefined(this.table)) {
      this.table.first = 0;
    }
  }

  getTeams() {
    this.otherTeamService
      .getTeamList()
      .pipe(
        tap(() => {
          this.teamList = [];
        }),
      )
      .subscribe((res) => {
        this.teamList = [...res];
        this.totalRecords = this.teamList.length;
      });
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
  updateVisibility(tableColumn: TableColumn) {
    return this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.TEAMS_MAILING_STABLE)
      .subscribe();
  }
}
