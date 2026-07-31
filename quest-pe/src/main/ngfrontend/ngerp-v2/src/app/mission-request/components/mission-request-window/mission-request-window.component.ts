import { AfterViewInit, Component, OnInit } from '@angular/core';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../../missionRequest.config';
import { MissionRequest } from '../../models/MissionRequest';
import { MissionRequestService } from '../../services/mission-request.service';
import { TranslateService } from '@ngx-translate/core';
import {
  TableDirective,
  LARGE,
  SMALL,
  X_SMALL,
  TableColumnEditorWindowComponent,
  GeneralConfigUtils,
  ContentUtil,
} from 'utils-lib';
import { NotificationStatusEnum, ComponentIdentifierForVisibilityEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { MissionRequestDetailsComponent } from '../mission-request-details/mission-request-details.component';
import { UntypedFormBuilder } from '@angular/forms';
import { SearchService } from 'src/app/utils/services/search.service';
import { ValidatorComponent } from '../validator/validator.component';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-mission-request-window',
  templateUrl: './mission-request-window.component.html',
  styleUrls: ['./mission-request-window.component.css'],
})
export class MissionRequestWindowComponent implements OnInit, AfterViewInit {
  tableUtil = new TableUtil(
    this.missionRequestService.loadMissions,
    this.missionRequestService.getMissionRequestTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  items: any;

  tableColumnsAsInput: TableColumn[] = [];
  tableDirective: TableDirective;
  idCurrentUser: number;
  missions: MissionRequest[] = [];
  missionRequestForm = this.fb.group({
    startDate: '',
    endDate: '',
    departure: '',
    destination: '',
    placesToVisit: '',
    label: '',
    description: '',
    readOnly: false,
  });
  componentName: any;
  data: any;
  event: any;
  missionRequestTemplates: TableColumn[] = [];
  protected readonly ContentUtil = ContentUtil;

  constructor(
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private featureToggleService: FeatureToggleService,
    private missionRequestService: MissionRequestService,
    private translateService: TranslateService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private sanitizer: DomSanitizer,
    private notificationService: NotificationService,
  ) {}

  ngAfterViewInit() {
    this.tableColumnsAsInput = this.tableDirective.tableColumns;
  }

  ngOnInit(): void {
    this.missionRequestTemplates = TableConfig.getMissionRequestTableColumns(this.featureToggleService);
    this.initButtons();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
  }

  remove(id: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this Request ?').subscribe(() => {
      this.missionRequestService.removeRequest(id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Mission Request deleted",',
          'Success',
        );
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

  addRequest() {
    let data: any;
    data = {};
    this.windowService
      .openWindowDeprecated(
        MissionRequestDetailsComponent,
        null,
        this.windowConfigService.createConfig(LARGE, this.componentName.NEW_REQUEST),
      )
      .then((addMissionRequestWindow) => {
        addMissionRequestWindow.onDataChange.subscribe((res) => {
          if (res.displayValidator == true) {
            let dataValidation = { request: res };
            this.windowService
              .openWindowDeprecated(
                ValidatorComponent,
                dataValidation,
                this.windowConfigService.createConfig(SMALL, 'Validator'),
              )
              .then((validator) => {
                validator.onDataChange.subscribe((res) => {
                  this.refresh();
                });
              });
          }
          this.refresh();
        });
      });
  }

  editMissionRequest(elt) {
    let data;
    data = { mission: elt };
    this.windowService
      .openWindowDeprecated(
        MissionRequestDetailsComponent,
        elt,
        this.windowConfigService.createConfig(LARGE, ` ${elt.label}`),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          if (res.displayValidator == true) {
            let dataValidation = { request: elt };
            this.windowService
              .openWindowDeprecated(
                ValidatorComponent,
                dataValidation,
                this.windowConfigService.createConfig(SMALL, 'Validator'),
              )
              .then((validator) => {
                validator.onDataChange.subscribe((res) => {
                  this.refresh();
                });
              });
          }
          this.refresh();
        });
        window.onClose.subscribe((res) => {
          this.refresh();
        });
      });
  }

  windowParameters(): any {
    let options: any = {};
    (options.width = 300), (options.height = 700);
    return options;
  }

  sanitizeHtml(html: string): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(html);
  }

  getClassBasedOnValue(value): string {
    if (value == 'DRAFT') {
      return 'submitted';
    }
    if (value == 'SUBMITTED') {
      return 'accepted';
    }
    if (value == 'REJECTED') {
      return 'rejected';
    }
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
        { tableColumns: this.tableColumnsAsInput, tableType: ComponentIdentifierForVisibilityEnum.MISSIONREQUEST },
        this.windowConfigService.createConfig({ ...X_SMALL }, 'Column Editor'),
      )
      .then((addContactWindow) => {
        addContactWindow.onDataChange.subscribe((tableColumn) => {
          this.tableColumnEditorBackendService
            .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.MISSIONREQUEST)
            .subscribe();
          this.tableDirective.tableColumns.find(
            (tableColum) => tableColum.template === tableColumn.template,
          ).invisible = tableColumn.invisible;
        });
      });
  }
}
