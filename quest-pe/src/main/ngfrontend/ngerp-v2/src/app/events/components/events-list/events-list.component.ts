import { Component, ComponentFactoryResolver, EventEmitter, OnInit } from '@angular/core';
import { ComponentIdentifierForVisibilityEnum, EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FundRaisingEvent } from 'src/app/events/models/fund-raising-event';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { EventsDialogComponent } from '../events-dialog/events-dialog.component';
import { isNil, isUndefined } from 'lodash';
import { EventsService } from 'src/app/events/services/events.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { EVENTS_DIALOG_CONFIG, TableConfig } from '../../events-config';
import { FilterService, TableDirective } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { AuditsService } from '../../../utils/services/audits.service';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Subject } from 'rxjs';
import { mergeMap, switchMap } from 'rxjs/operators';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';

@Component({
  selector: 'app-events-list',
  templateUrl: './events-list.component.html',
  styleUrls: ['./events-list.component.css'],
})
export class EventsListComponent extends Window implements OnInit {
  private exportSubject = new Subject<any>();
  private tableColumnEditorSubject = new Subject<any>();
  tableDirective: TableDirective;
  nbOfRows: number = 20;
  totalRecords: number;
  fundRaisingEvents: FundRaisingEvent[];
  displayEventParam = 'all';
  tableUtil = new TableUtil(
    this.eventsService.loadEventsPage,
    this.eventsService.getEventTableColumns,
    TableConfig.converter,
    TableConfig.getFieldMapping(),
  );
  details: any;
  componentName: any;
  translateData: any;
  fund: any;
  onEventAdd: EventEmitter<any> = new EventEmitter();
  items = [];
  bool = false;
  Operations = Operations;
  waitingForExport = false;
  export$ = this.exportSubject
    .asObservable()
    .pipe(
      mergeMap((_) =>
        this.exportBackendService.exportEntity(
          this.tableDirective.searchTerm,
          'events',
          {},
          this.tableDirective.tableColumns,
          'events.csv',
          this.eventsService.getParams(),
        ),
      ),
    );
  tableColumnEditorSubject$ = this.tableColumnEditorSubject
    .asObservable()
    .pipe(
      switchMap((_) =>
        this.tableColumnVisibiltyModifier.openTableColumnEditor(
          this.tableDirective,
          ComponentIdentifierForVisibilityEnum.EVENTS,
        ),
      ),
    );

  constructor(
    private eventsService: EventsService,
    private exportBackendService: ExportBackendService,
    private tableColumnVisibiltyModifier: TableColumnVisibilityModifier,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private auditService: AuditsService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
  ) {
    super();
    this.fundRaisingEvents = [];
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit() {
    this.fund ? this.eventsService.fundId.next(this.fund.id) : this.eventsService.fundId.next(null);
    this.initButtons();
    this.export$.subscribe((_) => (this.waitingForExport = false));
    this.tableColumnEditorSubject$.subscribe();
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportFundRaisingToExcel'),
        icon: 'fa fa-cloud-download',
        command: () => this.export(),
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () => this.openTableColumnEditor(),
      },
    ];
  }

  addFundRaisingEvent() {
    let windowConf = { ...EVENTS_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.editFundRaisingEvents;
    this.auditService.setReadonly(false);
    let data: any = {};
    data.isAddMode = true;
    data.fund = this.fund;
    data.isReadOnlyAccessRights = this.data?.isReadOnlyAccessRights;
    data.relatedToEntity = this.data?.relatedToEntity;
    data.documentSource = this.data?.documentSource;

    this.windowService
      .openWindowDeprecated(
        EventsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_FUNDRAISING_EVENT),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.onEventAdd.emit();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            this.details.FUNDRAISING_EVENT_SAVED,
          );
          this.tableDirective.reloadTable();
        });
      });
  }

  editFundRaisingEvent(event: FundRaisingEvent) {
    let windowConf = { ...EVENTS_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.editFundRaisingEvents;
    this.auditService.setReadonly(false);
    let data: any = {};
    data.isEditMode = true;
    data.fundRaisingEvent = {};
    data.fundRaisingEvent.id = event.id;
    data.fundRaisingEvent.eventType = event.eventType;
    data.fundRaisingEvent.eventName = event.eventName;
    data.fundRaisingEvent.startDate = event.startDate;
    data.fundRaisingEvent.endDate = event.endDate;
    data.fundRaisingEvent.funds = event.funds;
    data.fundRaisingEvent.targetInvestors = event.targetInvestors;
    data.fundRaisingEvent.users = event.users;
    data.fundRaisingEvent.eventLocations = event.eventLocations;
    data.fundRaisingEvent.users.map((user) => {
      user.name = `${user.firstName} ${user.lastName}`;
    });
    /*     data.fundRaisingEvent.targetInvestors.map(inv => {
              inv.name = inv.shortName;
            }); */
    data.fundRaisingEvent.documents = [];
    event.documents.map((doc) => {
      data.fundRaisingEvent.documents.push(doc);
    });
    data = { ...data, isReadOnlyAccessRights: !this.isEventEditable(event) };
    this.windowService
      .openWindowDeprecated(
        EventsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_FUNDRAISING_EVENT),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.refresh();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            this.details.FUNDRAISING_EVENT_SAVED,
          );
        });
      });
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  deleteFundRaisingEvent(frEvent: FundRaisingEvent) {
    this.hasPermission('removeEvent')
      ? this.confirmationDialogService
          .displayConfirmModal(this.translateData.DELETE_FUNDRAISING_EVENT)
          .subscribe(() => {
            this.eventsService.deleteFundRaisingEvent(frEvent.id).subscribe((res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                this.details.FUNDRAISING_EVENT_DELETED,
              );
              this.tableDirective.reloadTable();
            });
          })
      : this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_REMOVE_EVENT);
  }

  refresh() {
    if (!isUndefined(this.tableDirective.table)) {
      this.tableDirective.table.first = 0;
    }
    this.fundRaisingEvents = [];
    this.eventsService.loadEventsPage(this.tableDirective.currentPage).subscribe((res) => {
      this.totalRecords = res.count;
      this.tableDirective.table.totalRecords = res.count;
      res['results'].map((frEvent) => {
        let fundRaisingEvent: FundRaisingEvent = new FundRaisingEvent();
        fundRaisingEvent.convertToFREvent(frEvent);
        fundRaisingEvent.setFields();
        this.fundRaisingEvents.push(fundRaisingEvent);
      });
    });
  }

  getChronologicalActivities(param: string) {
    this.displayEventParam = param;
    this.eventsService.displayEventParam = param;
    let page: number;
    page = !isNil(this.tableDirective.table)
      ? this.tableDirective.table.first / this.tableDirective.currentPage.pageSize + 1
      : 1;
    if (!isUndefined(this.tableDirective.table)) {
      this.tableDirective.table.first = 0;
    }
    this.tableDirective.getPage(this.tableDirective.initialPage).subscribe();
  }

  viewHistory(event?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: event, entityName: EntityAuditEnum.EVENT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  export() {
    this.exportSubject.next(true);
    this.waitingForExport = true;
  }
  openTableColumnEditor() {
    this.tableColumnEditorSubject.next(true);
  }
  isEventViewable(event: FundRaisingEvent) {
    return event.permissionLevel > 1;
  }

  isEventEditable(event: FundRaisingEvent) {
    return event.permissionLevel > 2;
  }

  isEventDeletable(event: FundRaisingEvent): boolean {
    return event.permissionLevel === 4;
  }
}
