import {
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Alert } from '../../models/alert';
import { SelectItem } from 'primeng/api';
import { isNil, isUndefined } from 'lodash';
import { AlertsService } from '../../services/alerts.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { SearchService } from '../../../utils/services/search.service';
import { ADD_ALERT_CONFIG, CHRONOLOGICAL_TYPES, TableConfig } from '../../alerts-config';
import { AddAlertComponent } from '../add-alert/add-alert.component';
import { AlertParameters } from '../../models/alert-parameters';
import { TableDirective, AuditComponent, X_SMALL, TableColumnEditorWindowComponent } from 'utils-lib';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { noop, Subject } from 'rxjs';
import { TableUtil } from '../../../utils/models/table-util';
import { tap } from 'rxjs/operators';
import { CalendarComponent } from 'src/app/calendar/components/calendar/calendar.component';
import { TranslateService } from '@ngx-translate/core';
import {
  EntityEnum,
  ComponentIdentifierForVisibilityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-alerts',
  templateUrl: './alerts.component.html',
  styleUrls: ['./alerts.component.css'],
})
export class AlertsComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('EventsCalendar', { read: ViewContainerRef })
  eventsCalendarContainer: ViewContainerRef;
  tableUtil: TableUtil = new TableUtil(
    this.alertsService.loadAlertPage,
    this.alertsService.getAlertTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  activeIndex = 0;

  alerts: Alert[] = [];
  chronologicalTypes: SelectItem[] = CHRONOLOGICAL_TYPES;
  alertParameters: AlertParameters = new AlertParameters();
  tableDirective: TableDirective;
  displayFilter: boolean = false;
  filter: Subject<any> = new Subject();
  filterForm: FormGroup = this.fb.group({
    endDate: null,
    startDate: null,
    types: [[]],
    relatedTo: [[]],
  });
  hasUpdateAccess: boolean = true;
  items: any[];
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'endDate', isPresent: false, value: 'End Date', content: [], field: null },
    { name: 'startDate', isPresent: false, value: 'Start Date', content: [], field: null },
    { name: 'types', isPresent: false, value: 'Types', content: [], field: 'value' },
  ];
  displayType = 'table';
  private tableColumnsAsInput: TableColumn[];
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private translateService: TranslateService,
    private filterCalculatorService: FilterCalculatorService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private fb: UntypedFormBuilder,
    private alertsService: AlertsService,
    private confirmationDialogService: ConfirmationDialogService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private permissionService: PermissionService,
    public featureToggleService: FeatureToggleService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
  }
  ngAfterViewInit() {
    super.ngAfterViewInit();
    this.tableColumnsAsInput = this.tableDirective.tableColumns;
    this.insertEventsCalendarComponent();
  }

  ngOnInit() {
    this.initButtons();
    console.log(this.data);
    this.alertsService.setFields(this.data);
    if (this.data.isGlobal) this.alertsService.getAlertParameters().subscribe((res) => (this.alertParameters = res));
    this.filter
      .pipe(
        tap((_) => {
          let filter = this.filterForm.value;
          this.alertsService.filter.next(filter);
        }),
      )
      .subscribe((_) => this.tableDirective.reloadTable());
  }

  addAlert() {
    this.editAlert();
  }

  async editAlert(alert?: Alert, index?: number) {
    let windowConf = { ...ADD_ALERT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addAlert;
    let title: string;
    let data = {
      ...this.data,
      deal: this.data.deal,
      isGlobal: this.data.isGlobal,
      alert,
      company: this.data.company,
    };
    if (alert) {
      const permissionLevel = await this.alertsService.getAlertPermissionLevel(alert.id).toPromise();
      alert.permissionLevel = permissionLevel;
      data.permissionLevel = permissionLevel;
      data = { ...data, isReadOnlyAccessRights: alert.permissionLevel < 3 };
    }
    this.translateService.get('ALERT.ALERTS').subscribe((translation) => {
      title = !isNil(index) ? translation.EDIT_REMINDER : translation.ADD_REMINDER;
    });
    this.windowService
      .openWindowDeprecated(AddAlertComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  deleteAlert(alert: Alert) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this Alert?').subscribe(() => {
      this.alertsService.deleteAlert(alert.id).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.ALERT,
        );
        this.tableDirective.reloadPage();
      });
    });
  }

  onResetClick() {
    this.cleanForm();
    this.closeFilterSideBar();
    this.reloadTable();
    this.updateFilterCounter();
    this.updateSavedSearchInfoName('');
  }

  onFilterCLick() {
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  getAlerts(alertType) {
    this.alertsService.alertType = alertType.value;
    this.tableDirective.reloadTable();
    this.setStyle(alertType);
  }

  setStyle(alertType) {
    console.log(alertType);
    this.chronologicalTypes.map((type) => {
      if (type.value == alertType.value) type.styleClass = 'clicked-active';
      else type.styleClass = '';
    });
    console.log(this.chronologicalTypes);
  }

  insertEventsCalendarComponent() {
    const factory = this.componentFactoryResolver.resolveComponentFactory(CalendarComponent);
    const component = factory.create(this.eventsCalendarContainer.parentInjector);
    component.instance.alertRelated = true;
    component.instance.data = { relatedTo: this.data.relatedTo };
    this.eventsCalendarContainer.insert(component.hostView);
  }

  editDblClickEventHandler(alert, index) {
    this.hasUpdateAccessOperation() ? this.editAlert(alert, index) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewHistory(alert?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: alert, entityName: EntityEnum.ALERT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  closeFilterSideBar() {
    this.displayFilter = false;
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
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.ALERT)
            .subscribe(),
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.CALENDAR').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-th-large',
        command: () => {
          this.showCalendar();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-table',
        command: () => {
          this.showTable();
        },
      },
    ];
  }

  showCalendar() {
    this.displayType = 'calendar';
  }

  showTable() {
    this.displayType = 'table';
  }

  isAlertDeletable(alert: Alert): boolean {
    return alert.permissionLevel === 4;
  }

  async showPanel(event, overlaypanel: OverlayPanel, alert) {
    const permissionLevel = await this.alertsService.getAlertPermissionLevel(alert.id).toPromise();
    alert.permissionLevel = permissionLevel;
    overlaypanel.toggle(event);
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.updateSavedSearchInfoName(savedForm.name);
    this.filterForm.patchValue({
      ...savedForm.formPatcher,
      startDate: savedForm.formPatcher.startDate != null ? new Date(savedForm.formPatcher.startDate) : null,
      endDate: savedForm.formPatcher.endDate != null ? new Date(savedForm.formPatcher.endDate) : null,
    });
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateQTableFilter(this.filterForm.value);
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  private cleanForm() {
    this.filterForm.patchValue({
      endDate: null,
      startDate: null,
      types: [],
      relatedTo: [],
    });
  }

  private updateQTableFilter(filter) {
    this.alertsService.filter.next(filter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateSavedSearchInfoName(s: string) {
    this.currentSavedSearchName = s;
  }
}
