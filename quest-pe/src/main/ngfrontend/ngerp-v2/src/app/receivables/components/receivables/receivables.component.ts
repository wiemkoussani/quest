import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  Input,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Receivable } from '../../models/receivable';
import { SelectItem } from 'primeng/api';
import { isNil, isUndefined } from 'lodash';
import { ReceivablesService } from '../../services/receivables.service';
import { ConfirmationDialogService, INTRO_CONFIG_PORTFOLIO, WindowConfigService, WindowService } from 'window-lib';
import { SearchService } from '../../../utils/services/search.service';
import { AddReceivableComponent } from '../add-receivable/add-receivable.component';
import { ADD_RECEIVABLE_CONFIG, ReceivableConfig, TableConfig } from '../../receivable-config';
import { AuditComponent, ContentUtil, FilterService, TableDirective } from 'utils-lib';
import { ReceivableParameters } from '../../models/receivable-parameters';
import { noop, Subject } from 'rxjs';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { takeUntil } from 'rxjs/operators';
import { TableUtil } from '../../../utils/models/table-util';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { CalendarComponent } from 'src/app/calendar/components/calendar/calendar.component';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { ComponentIdentifierForVisibilityEnum, EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumn } from '../../../utils/models/table-column';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-receivables',
  templateUrl: './receivables.component.html',
  styleUrls: ['./receivables.component.css'],
})
export class ReceivablesComponent extends AuditComponent implements OnInit {
  @Input() data;
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('EventsCalendar', { read: ViewContainerRef, static: false }) eventsCalendarContainer: ViewContainerRef;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  activeIndex = 0;

  onTabChange(event: any) {
    this.activeIndex = event.index;

    if (event.index === 1) {
      setTimeout(() => {
        this.insertEventsCalendarComponent();
      });
    }
  }
  receivableParameters: ReceivableParameters = new ReceivableParameters();
  chronologicalTypes: SelectItem[] = ReceivableConfig.getChronologicalTypes(this.translateService);
  receivables: Receivable[] = [];
  tableDirective: TableDirective;
  displayFilter: boolean = false;
  filter: Subject<any> = new Subject();
  filterForm: FormGroup = this.fb.group({
    companies: [[]],
    beneficiaries: [[]],
    invoiceDate: [],
    funds: [[]],
    lenders: [[]],
    locations: [[]],
    paymentDate: [],
    types: [[]],
  });
  items = [];
  tableUtil: TableUtil = new TableUtil(
    this.receivablesService.loadReceivablePage,
    this.receivablesService.getReceivableTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  destroyed$: Subject<{}> = new Subject();
  hasUpdateAccess: boolean = true;

  tableColumnsAsInput: TableColumn[] = [];
  waitingForExport = false;
  Operations = Operations;
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'beneficiaries', isPresent: false, value: 'Receivers', content: [], field: 'name' },
    { name: 'lenders', isPresent: false, value: 'Payers', content: [], field: 'name' },
    { name: 'companies', isPresent: false, value: 'Companies', content: [], field: null },
    { name: 'invoiceDate', isPresent: false, value: 'Invoice Date', content: [], field: 'name' },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'value' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'value' },
    { name: 'paymentDate', isPresent: false, value: 'Payment Date', content: [], field: 'value' },
    { name: 'types', isPresent: false, value: 'Types', content: [], field: 'value' },
  ];
  receivableTemplates: TableColumn[] = [];
  currentSavedSearchName = '';
  protected readonly ContentUtil = ContentUtil;

  constructor(
    private filterCalculatorService: FilterCalculatorService,
    sharedService: SharedAuditService,
    private permissionService: PermissionService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private fb: UntypedFormBuilder,
    private receivablesService: ReceivablesService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private translateService: TranslateService,
    public globalDeleteService: GlobalDeleteService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.receivableParameters = new ReceivableParameters();
  }

  ngOnInit() {
    this.receivableTemplates = TableConfig.getReceivableTableColumns(this.featureToggleService);
    this.initButtons();
    this.receivablesService.setFields(this.data);
    if (this.data.isGlobal)
      this.receivablesService.getReceivableParameters().subscribe((res) => {
        this.receivableParameters = res;
        this.receivableParameters.payableTypesObj = res.payableTypes;
        this.receivableParameters.receivableTypesObj = res.receivableTypes;
        this.receivableParameters.payableTypes = this.receivableParameters.payableTypesObj.map((value) => value.type);
        this.receivableParameters.receivableTypes = this.receivableParameters.receivableTypesObj.map(
          (value) => value.type,
        );
        this.receivableParameters.payablesAndReceivablesTypes = [
          ...this.receivableParameters.receivableTypes,
          ...this.receivableParameters.payableTypes,
        ];
      });
    this.insertEventsCalendarComponent();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });
  }

  resetFilter() {
    this.cleanForm();
    this.updateFilterCounter();
    this.updateQTableFilter(this.constructQTableFilterFromCurrentForm());
    this.updateSavedSearchInfoName('');
    this.closeFilterSideBar();
    this.reloadTable();
  }

  getReceivables(receivableType) {
    this.receivablesService.receivableType = receivableType.value;
    this.tableDirective.reloadTable();
  }

  addReceivable() {
    this.editReceivable();
  }

  editReceivable(receivable?: any, index?: number) {
    this.data.receivable = receivable;
    let title: string;
    this.translateService.get('RECEIVABLE').subscribe((translation) => {
      title = !isNil(index) ? translation.ENTITY_EDIT_LABEL : translation.ENTITY_ADD_LABEL;
    });
    var loanRelated: boolean = !isNil(receivable) && receivable['type'].value == 'Loan Repayment';
    let data = { ...this.data, loanRelated };
    if (receivable != null) {
      data = { ...this.data, isReadOnlyAccessRights: !this.isReceivableEditable(receivable) };
    }
    let windowConf = { ...ADD_RECEIVABLE_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.receivableForm;
    this.windowService
      .openWindowDeprecated(AddReceivableComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          if (isUndefined(index)) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Receivable had been saved successfully',
              'Success',
            );
            this.tableDirective.reloadPage();
          } else {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Receivable had been updated successfully',
              'Success',
            );
            this.tableDirective.reloadPage();
          }
        });
      });
  }

  deleteReceivable(receivable: Receivable) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Receivable ?')
      .subscribe(() => {
        this.receivablesService.deleteReceivable(receivable.id).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'receivable deleted',
            'Confirmed',
          );
          this.tableDirective.reloadPage();
        });
      });
  }

  insertEventsCalendarComponent() {
    if (!this.eventsCalendarContainer) return;
    this.eventsCalendarContainer.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(CalendarComponent);
    const component = factory.create(this.eventsCalendarContainer.parentInjector);
    component.instance.receivableRelated = true;
    this.eventsCalendarContainer.insert(component.hostView);
  }

  editDblClickEventHandler(receivable, index) {
    this.hasUpdateAccessOperation() ? this.editReceivable(receivable, index) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewHistory(receivable?) {
    let title = 'Revisions';
    var data = { entity: receivable, entityName: EntityAuditEnum.RECEIVABLE };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  setFormValueOnSavedSearchChange(savedForm: { formPatcher: any; name: string }) {
    this.filterForm.patchValue({
      ...savedForm.formPatcher,
      invoiceDate: savedForm.formPatcher.invoiceDate != null ? new Date(savedForm.formPatcher.invoiceDate) : null,
      paymentDate: savedForm.formPatcher.paymentDate != null ? new Date(savedForm.formPatcher.paymentDate) : null,
    });
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.RECEIVABLE)
            .subscribe(),
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportReceivable();
        },
      },
    ];
  }

  closeFilterSideBar() {
    this.displayFilter = false;
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  getReceivableDeleteEntityName(receivable): string {
    if (this.isPayerInvestorOrCompany(receivable))
      return `${receivable.beneficiary?.name}_${receivable.payer.name}_${receivable.type?.value}`;
    else if (this.isBeneficiaryInvestorOrCompany(receivable))
      return `${receivable.payer?.name}_${receivable.beneficiary.name}_${receivable.type?.value}`;
  }

  isPayerInvestorOrCompany(receivable) {
    return this.isInvestor(receivable.payer) || this.isCompany(receivable.payer);
  }

  isBeneficiaryInvestorOrCompany(receivable) {
    return this.isInvestor(receivable.beneficiary) || this.isCompany(receivable.beneficiary);
  }

  isInvestor(entity) {
    return entity && entity.type === 'INVESTOR';
  }
  isCompany(entity) {
    return entity && entity.type === 'COMPANY';
  }

  exportReceivable() {
    let otherParams = this.receivablesService.getOtherParams();
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'receivables',
        this.receivablesService.filter.getValue(),
        this.tableDirective.tableColumns,
        'Receivable.csv',
        otherParams,
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  isReceivableViewable(receivable) {
    return receivable.permissionLevel > 1;
  }

  isReceivableEditable(receivable) {
    return receivable.permissionLevel > 2;
  }

  isReceivableDeletable(receivable): boolean {
    return receivable.permissionLevel === 4;
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  onFilterClick() {
    this.updateQTableFilter(this.constructQTableFilterFromCurrentForm());
    this.updateFilterCounter();
    this.reloadTable();
    this.closeFilterSideBar();
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateQTableFilter(this.constructQTableFilterFromCurrentForm());
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  private cleanForm() {
    this.filterForm.patchValue({
      companies: [],
      beneficiaries: [],
      invoiceDate: null,
      funds: [],
      lenders: [],
      locations: [],
      paymentDate: null,
      types: [],
    });
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateQTableFilter(receivableFilter: any) {
    this.receivablesService.filter.next(receivableFilter);
  }

  private constructQTableFilterFromCurrentForm() {
    let lendersIds = this.filterForm.get('lenders').value?.map((lender) => {
      const { id } = lender;
      return id;
    });
    let beneficiariesIds = this.filterForm.get('beneficiaries').value?.map((beneficiary) => {
      const { id } = beneficiary;
      return id;
    });
    let valueWithOnlyIds = { ...this.filterForm.value, lenders: lendersIds, beneficiaries: beneficiariesIds };
    return valueWithOnlyIds;
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }
}
