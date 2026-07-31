import { AfterViewInit, Component, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { NotificationStatusEnum, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { LARGE, X_SMALL, TableDirective, TableColumnEditorWindowComponent } from 'utils-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { TableConfig } from '../../missionRequest.config';
import { Mission } from '../../models/Mission';
import { MissionRequestService } from '../../services/mission-request.service';
import { MissionService } from '../../services/mission.service';
import { MissionDetailsComponent } from '../mission-details/mission-details.component';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-missions',
  templateUrl: './missions.component.html',
  styleUrls: ['./missions.component.css'],
})
export class MissionsComponent implements OnInit, AfterViewInit {
  tableUtil = new TableUtil(
    this.missionService.loadMission,
    this.missionService.getMissionTableColumns,
    null,
    TableConfig.getMissionFieldMapping(),
  );
  tableColumnsAsInput: TableColumn[] = [];

  tableDirective: TableDirective;
  missions: Mission[] = [];
  event: any;
  componentName: any;
  data: any;
  items: any;
  constructor(
    private missionService: MissionService,
    private translateService: TranslateService,
    private featureToggleService: FeatureToggleService,
    private missionRequestService: MissionRequestService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    public searchService: SearchService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {}

  ngAfterViewInit() {
    this.tableColumnsAsInput = this.tableDirective.tableColumns;
  }
  ngOnInit(): void {
    this.initButtons();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  editMission(mission) {
    let data;
    data = { mission };
    this.windowService
      .openWindowDeprecated(
        MissionDetailsComponent,
        mission,
        this.windowConfigService.createConfig(LARGE, ` ${mission.label}`),
      )
      .then((window) => {
        window.onDataChange.subscribe(() => {
          this.refresh();
        });
        window.onClose.subscribe((res) => {
          this.refresh();
        });
      });
  }
  refresh() {
    this.tableDirective.totalRecords = 0;
    this.tableDirective.currentPage.pageNumber = this.tableDirective.table.first / 20 + 1;
    this.tableDirective.getPage(this.tableDirective.currentPage).subscribe((res) => {
      this.tableDirective.totalRecords = res['count'];
    });
  }
  remove(id) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this Mission ?').subscribe(() => {
      this.missionService.removeMission(id).subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Mission Request deleted",',
          'Success',
        );
        this.refresh();
      });
    });
  }
  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () => {
          this.openTableColumnEditor();
        },
      },
    ];
  }
  openTableColumnEditor() {
    this.windowService
      .openWindow(
        TableColumnEditorWindowComponent,
        { tableColumns: this.tableColumnsAsInput, tableType: ComponentIdentifierForVisibilityEnum.MISSION },
        this.windowConfigService.createConfig({ ...X_SMALL }, 'Column Editor'),
      )
      .then((addContactWindow) => {
        addContactWindow.onDataChange.subscribe((tableColumn) => {
          this.tableColumnEditorBackendService
            .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.MISSION)
            .subscribe();
          this.tableDirective.tableColumns.find(
            (tableColum) => tableColum.template === tableColumn.template,
          ).invisible = tableColumn.invisible;
        });
      });
  }
}
