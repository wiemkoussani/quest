import { Component, ComponentFactoryResolver, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { AddActionPlanComponent } from '../add-action-plan/add-action-plan.component';
import { EsgActionPlan } from 'src/app/esg/models/esg-action-plan';
import { SearchService } from '../../../../utils/services/search.service';
import { EsgService } from 'src/app/esg/services/esg.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PORTFOLIO,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { AuditComponent, FilterService, TableDirective } from 'utils-lib';
import { ADD_ACTION_PLAN_DIALOG_CONFIG, TableConfig } from '../esg-config';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { ActionPlanFilter } from '../../../models/actionplan-filter';
import { TableUtil } from '../../../../utils/models/table-util';
import { isNil, isUndefined } from 'lodash';
import { noop } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { SavedSearchComponent } from '../../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumnEditorBackendService } from '../../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../../utils/services/export/export.backend.service';
import { Operations } from '../../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../../utils/services/table/table-column-visibility-modifier.service';
import { PermissionService } from '../../../../utils/services/permission.service';
import { formControlProperty } from '../../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../../utils/services/table/filterCalculator';
import { CountryTreeComponent } from '../../../../utils/components/country-tree/country-tree.component';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-action-plan',
  templateUrl: './action-plan.component.html',
  styleUrls: ['./action-plan.component.css'],
  providers: [],
})
export class ActionPlanComponent extends AuditComponent implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('countryTreeComponent') countryTreeComponent!: CountryTreeComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  actionPlanList: EsgActionPlan[] = [];
  displayFilter: boolean = false;
  filterForm: FormGroup;
  filterParams: any;
  tableDirective: TableDirective;
  tableUtil: TableUtil;
  hasUpdateAccess: boolean = true;
  items: any[];
  waitingForExport = false;
  Operations = Operations;
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'companies', isPresent: false, value: 'Companies', content: [], field: 'name' },
    { name: 'completionIndicator', isPresent: false, value: 'Completion Indicator', content: [], field: 'value' },
    { name: 'countries', isPresent: false, value: 'Countries', content: [], field: 'name' },
    { name: 'actionPlanCategories', isPresent: false, value: 'Categories', content: [], field: 'value' },
    { name: 'dealId', isPresent: false, value: 'Deals', content: [], field: null },
    { name: 'severity', isPresent: false, value: 'Severity', content: [], field: 'value' },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'name' },
  ];

  constructor(
    private filterCalculatorService: FilterCalculatorService,
    sharedService: SharedAuditService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private scrollUpService: ScrollUpService,
    private permissionService: PermissionService,
    private translateService?: TranslateService,
    private windowConfigService?: WindowConfigService,
    private fb?: UntypedFormBuilder,
    public searchService?: SearchService,
    private esgService?: EsgService,
    private filterService?: FilterService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    private windowService?: WindowService,
    private confirmationDialogService?: ConfirmationDialogService,
    private globalMessageService?: GlobalMessageService,
    public featureToggleService?: FeatureToggleService,
  ) {
    super(sharedService);
  }
  ngOnInit() {
    this.initButtons();
    this.esgService.setFields(this.data);
    if (!isUndefined(this.esgService) && !isUndefined(this.fb)) {
      this.tableUtil = new TableUtil(
        this.esgService.loadActionPlanPage,
        this.esgService.getActionPlanTableColumns,
        null,
        TableConfig.getFieldMapping(),
      );
      this.filterForm = this.fb.group({
        companies: [],
        completionIndicator: [],
        countries: [],
        funds: [],
        severity: [],
        dealId: [],
        actionPlanCategories: [],
      });
    }

    if (this.data.companyRelated || this.data.dealRelated)
      this.filterForm.patchValue({ companies: [this.data.company] });
    if (this.data.dealRelated) this.filterForm.patchValue({ dealId: this.data.dealId });
    this.esgService.getActionPlanParameters().subscribe((res) => (this.filterParams = res));
  }

  onFilterClick() {
    this.updateQTableFilter();
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  private updateQTableFilter() {
    this.esgService.filter.next(this.createQTableFilter());
  }

  private createQTableFilter() {
    let actionPlanFilter: ActionPlanFilter = new ActionPlanFilter();
    actionPlanFilter.convertFormToFilter(this.filterForm.value);
    return actionPlanFilter;
  }

  resetFilter() {
    this.cleanForm();
    if (!this.data.isGlobal) {
      if (this.data.companyRelated || this.data.dealRelated)
        this.filterForm.patchValue({ companies: [this.data.company] });
      if (this.data.dealRelated) this.filterForm.patchValue({ dealId: this.data.dealId });
    }
    this.onFilterClick();
  }

  customExport() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'portfolios/action-plans',
        this.esgService.filter.getValue(),
        this.tableDirective.tableColumns,
        'ESG-action-plans.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  showDialog(actionPlan: EsgActionPlan) {
    let windowConf = { ...ADD_ACTION_PLAN_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.EditActionPlan;
    let data: any = { ...this.data, data: actionPlan };
    let title: string;
    let message: string;
    if (actionPlan) {
      data = { ...data, isReadOnlyAccessRights: !this.isActionPlanEditable(actionPlan) };
    }
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = actionPlan != null ? translation.EDIT_ACTION_PLAN : translation.ADD_ACTION_PLAN;
    });
    this.translateService.get('ESG').subscribe((translation) => {
      message = this.data.isEsgActionPlan
        ? actionPlan != null
          ? translation.UPDATE_ESG_ACTION_PLAN_SUCCESS
          : translation.ADD_ESG_ACTION_PLAN_SUCCESS
        : actionPlan != null
        ? translation.UPDATE_ACTION_PLAN_SUCCESS
        : translation.ADD_ACTION_PLAN_SUCCESS;
    });
    this.windowService
      .openWindowDeprecated(AddActionPlanComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((actionPlanHistoryWindow) => {
        actionPlanHistoryWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Success, message);
          this.tableDirective.reloadPage();
        });
      });
  }

  deleteActionPlan(actionPlan: EsgActionPlan) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Action Plan ?')
      .subscribe(() => {
        this.esgService.removeActionPlan(actionPlan.id).subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Action Plan Deleted',
          );
          this.tableDirective.reloadTable();
        });
      });
  }

  editDblClickEventHandler(action) {
    this.hasUpdateAccessOperation() ? this.showDialog(action) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewHistory(actionPlan?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: actionPlan, entityName: EntityAuditEnum.ACTIONPLAN };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.filterForm.patchValue(savedForm.formPatcher);
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.countries);
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  closeFilterSideBar() {
    this.displayFilter = false;
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportActionPlansToExcel'),
        icon: 'fa fa-cloud-download',
        command: () => this.customExport(),
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, this.esgService.getCurrentDynamicTable())
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }
  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isActionPlanViewable(actionPlan) {
    return actionPlan.permissionLevel > 1;
  }

  isActionPlanEditable(actionPlan) {
    return actionPlan.permissionLevel > 2;
  }

  isActionPlanDeletable(actionPlan): boolean {
    return actionPlan.permissionLevel === 4;
  }
  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter();
    this.reloadTable();
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }
  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }
  private cleanForm() {
    this.filterForm = this.fb.group({
      companies: [[]],
      completionIndicator: [],
      countries: [[]],
      funds: [[]],
      severity: [],
      dealId: [],
      actionPlanCategories: [],
    });
    this.countryTreeComponent.resetTree();
  }
}
