import { TranslateService } from '@ngx-translate/core';
import { Component, ComponentFactoryResolver, OnInit, ViewChild } from '@angular/core';
import { InvestorsService } from '../../services/investors.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { InvestorDTO } from '../../models/InvestorDTO';
import { InvestorDetailsComponent } from '../investor-details/investor-details.component';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ADD_INVESTOR_CONFIG, INVESTOR_STATUS_PARAMS, TableConfig } from '../../investors.config';
import { AddInvestorComponent } from '../add-investor/add-investor.component';
import { ContentUtil, FilterService, LARGE, TableDirective } from 'utils-lib';
import { UntypedFormBuilder } from '@angular/forms';
import { InvestorFilter } from '../../models/InvestorFilter';
import { TableUtil } from '../../../utils/models/table-util';
import { InvestorTypes } from '../../models/InvestorEnum';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { isNil } from 'lodash';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { ParameterStorageService } from '../../../utils/services/parameter-storage.service';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { PermissionService } from '../../../utils/services/permission.service';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'investors-component',
  templateUrl: './investors.component.html',
  styleUrls: ['./investors.component.css'],
})
export class InvestorsComponent extends Window implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('countryTreeComponent') countryTreeComponent: CountryTreeComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;

  tableDirective: TableDirective;
  investorList: InvestorDTO[] = [];
  addDisabled: boolean = false;
  investorCategories: any[] = [];
  displaySearch: boolean = false;
  investorStatus: any[] = INVESTOR_STATUS_PARAMS;
  filterForm = this.fb.group({
    categories: [[]],
    locations: [[]],
    status: [[]],
    ruleId: -1,
    applyAccessRights: true,
  });
  investorFilter: InvestorFilter;
  tableUtil = new TableUtil(
    this.investorsService.loadInvestors,
    this.investorsService.getInvestorsTableColumns,
    TableConfig.investorConverter,
    TableConfig.getInvestorFieldMapping(),
  );
  uploadOn: boolean = false;
  ID: string;
  destroyed$: Subject<{}> = new Subject();
  items: any;
  investorTemplates: TableColumn[] = [];
  waitingForExport = false;
  Operations = Operations;
  totalOfFilteredElements = 0;
  currentSavedSearchName = '';
  translateData;
  formControlProperties: formControlProperty[] = [
    { name: 'categories', isPresent: false, value: 'Categories', content: [], field: 'value' },
    { name: 'status', isPresent: false, value: 'Status', content: [], field: 'displayName' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'name' },
  ];
  protected readonly ContentUtil = ContentUtil;

  constructor(
    private filterCalculatorService: FilterCalculatorService,
    private exportBackendService: ExportBackendService,
    protected parameterStorageService: ParameterStorageService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private translateService: TranslateService,
    private fb: UntypedFormBuilder,
    public investorsService: InvestorsService,
    private windowService: WindowService,
    private resolver: ComponentFactoryResolver,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    private globalMessageService: GlobalMessageService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public globalDeleteService: GlobalDeleteService,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    public featureToggleService: FeatureToggleService,
    private permissionService: PermissionService,
    private accessRightService: AccessRightsService,
    private scrollUpService: ScrollUpService,
  ) {
    super();
    this.ID = this.generateID();
    this.getTranslation();
  }

  ngOnInit(): void {
    this.investorTemplates = TableConfig.getInvestorsTableColumns(this.featureToggleService);
    this.initButtons();
    this.initializeFilter();
    this.investorsService.getInvestorsSearchParams().subscribe((res) => (this.investorCategories = res.categories));
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
  }

  getTranslation() {
    this.translateService.get('DETAIL').subscribe((res) => {
      this.translateData = res;
    });
  }

  onFilterClick() {
    this.updateQTableFilter(new InvestorFilter(this.filterForm.value));
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  initializeFilter() {
    if (!isNil(this.data.ruleId)) {
      this.filterForm.patchValue({ ruleId: this.data.ruleId });
    }

    if (!isNil(this.data.applyAccessRights)) {
      this.filterForm.patchValue({ applyAccessRights: this.data.applyAccessRights });
    }

    if (this.data.investorType == InvestorTypes.CURRENT_INVESTORS)
      this.filterForm.patchValue({ status: [INVESTOR_STATUS_PARAMS[0]] });
    else if (this.data.investorType == InvestorTypes.PROSPECTIVE_INVESTORS)
      this.filterForm.patchValue({ status: [INVESTOR_STATUS_PARAMS[1]] });
    this.investorFilter = new InvestorFilter(this.filterForm.value);
    this.investorsService.investorsFilter.next(new InvestorFilter(this.filterForm.value));
  }

  onResetFilter() {
    this.cleanForm();
    this.updateQTableFilter(this.investorFilter);
    this.reloadTable();
    this.closeSideBar();
    this.updateFilterCounter();
    this.countryTreeComponent.resetTree();
  }

  addInvestor() {
    let windowConf = { ...ADD_INVESTOR_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addInvestor;
    this.windowService.openWindowDeprecated(AddInvestorComponent, null, windowConf).then((window) => {
      window.onDataChange.subscribe((investor) => {
        this.editInvestor(investor);
        this.tableDirective.reloadPage();
      });
    });
  }

  async editInvestor(investor) {
    if (!this.hasPermission('editInvestor')) {
      return this.confirmationDialogService.displayAlertModal(this.translateData.NO_PERMISSION_VIEW_DETAILS);
    }
    await this.setInvestorAccessRightsPermissions(investor);
    if (investor.permissionLevel > 1) {
      this.openInvestorDetailsWindow(investor);
    } else {
      return this.confirmationDialogService.displayAlertModal(this.translateData.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  async setInvestorAccessRightsPermissions(investor) {
    if (!investor.permissionLevel || investor.permissionLevel == 0) {
      await this.getPrivilegeSets(investor.id)
        .toPromise()
        .then((res) => {
          investor.permissionLevel = res.level;
          investor.viewSet = res.viewSet;
          investor.editSet = res.editSet;
        });
    }
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('investor', id);
  }

  openInvestorDetailsWindow(investor: InvestorDTO) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.editInvestor;
    this.windowService
      .openWindowDeprecated(
        InvestorDetailsComponent,
        {
          ...investor,
          isInvestorRelated: true,
        },
        this.windowConfigService.createConfig(windowConf, investor.shortName),
      )
      .then((window) => {
        window.onDataChange.subscribe(() => {
          this.tableDirective.reloadPage();
        });
        window.onClose.subscribe(() => {});
      });
  }

  deleteInvestor(investorId) {
    this.investorsService.verifyInvestorExistence(investorId).subscribe((res) => {
      if (res.exist) {
        this.confirmationDialogService.displayAlertModal('Investor cannot be deleted');
      } else {
        this.confirmationDialogService
          .displayConfirmModal('Are you sure you want to delete this investor ?')
          .subscribe(() =>
            this.investorsService.removeInvestor(investorId).subscribe((res) => {
              this.globalMessageService.NotificationPopupGenerator(
                NotificationStatusEnum.Success,
                NotificationTypeEnum.Delete,
                EntityEnum.INVESTOR,
              );
              this.tableDirective.reloadPage();
            }),
          );
      }
    });
  }

  export() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'investors',
        this.investorsService.investorsFilter.getValue(),
        this.tableDirective.tableColumns.filter((col) => col.header != ''),
        'Investors.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  generateID() {
    return `_${Math.random().toString(36).substr(2, 9)}`;
  }

  viewHistory(investor: InvestorDTO) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: investor, entityName: EntityAuditEnum.INVESTOR };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  openFileImportWindow() {
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    let data = new ImportFileData('INVESTOR', true, 'investor');
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          setTimeout(() => {
            this.tableDirective.reloadPage();
          }, 500);
        });
      });
  }

  setFormValue(formValue: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.countryTreeComponent.setCountriesFromSavedSearch(formValue.formPatcher.locations);
    this.filterForm.patchValue(formValue.formPatcher);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  async initButtons() {
    this.items = [];
    if (this.hasPermission('importInvestorsFromExcel'))
      this.items.push({
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openFileImportWindow();
        },
      });
    if (this.hasPermission('exportInvestorsToExcel'))
      this.items.push({
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.export();
        },
      });
    this.items.push({
      visible: true,
      icon: 'fas fa-glasses',
      command: () =>
        this.tableColumnVisibilityModifier
          .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.INVESTOR)
          .subscribe(),
    });
  }

  closeSideBar() {
    this.displaySearch = false;
  }

  async showPanel(event, overlaypanel: OverlayPanel, investor) {
    await this.setInvestorAccessRightsPermissions(investor);
    overlaypanel.toggle(event);
  }

  onCountryPatched(countries: any) {
    this.displaySearch = true;
    this.countryTreeComponent.setCountriesFromSavedSearch(countries);
    this.filterForm.patchValue({ locations: countries });
  }

  isInvestorDeletable(investor: InvestorDTO): boolean {
    return investor.permissionLevel === 4;
  }

  onCategoryClick(value: string) {
    this.displaySearch = true;
    this.clickableColumnsFormPickerService.patchFormList(
      this.investorCategories,
      value,
      'categories',
      'value',
      this.filterForm,
    );
  }

  onInvestorStatusClick(investorStatus: string) {
    this.displaySearch = true;
    this.clickableColumnsFormPickerService.patchFormList(
      this.investorStatus,
      investorStatus,
      'status',
      'displayName',
      this.filterForm,
    );
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter(new InvestorFilter(null));
    this.reloadTable();
  }

  reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateQTableFilter(filterValue: any) {
    this.investorsService.investorsFilter.next(filterValue);
  }

  private cleanForm() {
    this.filterForm.patchValue({ categories: [], locations: [] });
    if (this.data.investorType == InvestorTypes.ALL_INVESTORS) {
      this.filterForm.patchValue({ status: [] });
    }
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }
}
