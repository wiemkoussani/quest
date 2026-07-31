import { Component, OnInit, ViewChild } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { TranslateService } from '@ngx-translate/core';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { ComponentIdentifierForVisibilityEnum, EntityAuditEnum, Office } from 'models-lib';
import { SelectItem } from 'primeng/api';
import { OverlayPanel } from 'primeng/overlaypanel';
import { Observable, Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { CompanySummaryFilter } from 'src/app/grant-management/models/CompanySummaryFilter';
import { COMPANY_DEAL_CONFIG, COMPANY_DEAL_CONFIG_WIDER } from 'src/app/pipeline/pipeline.config';
import { TeamService } from 'src/app/team/services/team.service';
import { TableUtil } from 'src/app/utils/models/table-util';
import { SavedSearchComponent } from 'src/app/utils/modules/saved-search/components/saved-search/saved-search.component';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ContentUtil, SearchableEntityEnum, SMALL, TableDirective } from 'utils-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { ContactTypeComponent } from '../../../utils/components/contact-type/contact-type.component';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { TableColumn } from '../../../utils/models/table-column';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { TableConfig } from '../../company.config';
import { CompanySummaryGrid } from '../../models/company-summary-grid';
import { CompanyService } from '../../services/company.service';
import { CompanyDetailsComponent } from '../company-details/company-details/company-details.component';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-new-companies-list',
  templateUrl: './new-companies-list.component.html',
  styleUrls: ['./new-companies-list.component.css'],
  providers: [CompanyService],
})
export class NewCompaniesListComponent extends Window implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('filterButton', { static: true }) filterButton;
  @ViewChild('countryTreeComponent') countryTreeComponent: CountryTreeComponent;
  @ViewChild('contactTypeTreeComponent') contactTypeTreeComponent: ContactTypeComponent;
  companiesTemplates: TableColumn[] = [];
  items = [];
  offices: Office[] = [];
  linkedToSuggestions: any[] = [];
  uploadOn: boolean;
  displaySearch: boolean = false;
  tableDirective: TableDirective;
  companiesList: CompanySummaryGrid[] = [];
  types: SelectItem[];
  filter: CompanySummaryFilter;
  filterForm = this.fb.group({ locations: [[]], offices: [[]], types: [[]], linkedTo: [[]] });
  destroyed$: Subject<{}> = new Subject();
  tableUtil = new TableUtil(
    this.companyService.getCompaniesSummary,
    this.companyService.getNewCompaniesTableColumns,
    null,
    TableConfig.getNewCompaniesFieldMapping(),
  );
  waitingForExport = false;
  Operations = Operations;

  searchEntitiesForLinkedTo: SearchableEntityEnum[] = [SearchableEntityEnum.FUND];
  currentSavedSearchName = '';
  formControlProperties: formControlProperty[] = [
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'name' },
    { name: 'offices', isPresent: false, value: 'Offices', content: [], field: 'officeName' },
    { name: 'types', isPresent: false, value: 'Types', content: [], field: 'value' },
    { name: 'linkedTo', isPresent: false, value: 'Linked To', content: [], field: 'value' },
  ];
  totalOfFilteredElements = 0;
  protected readonly ContentUtil = ContentUtil;
  linkedToModel = [];
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    public windowConfigService: WindowConfigService,
    private filterCalculatorService: FilterCalculatorService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    public windowService: WindowService,
    public moduleLoadService: ModuleLoadService,
    private companyService: CompanyService,
    public globalDeleteService: GlobalDeleteService,
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    public featureToggleService: FeatureToggleService,
    private fb: UntypedFormBuilder,
    protected parameterStorageService: ParameterStorageService,
    private teamService: TeamService,
    private permissionService: PermissionService,
    private accessRightService: AccessRightsService,
    private confirmationDialogService: ConfirmationDialogService,
    private scrollUpService: ScrollUpService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.initializeRuleFilter();
    this.companiesTemplates = TableConfig.getNewCompaniesTableColumns(this.featureToggleService);
    this.initButtons();
    this.cleanForm();
    this.companyService.companyCategory = this.data.companyCategory;
    this.companyService.companyType = this.data.companyType;
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
    this.types = this.parameterStorageService.contactFilterParameters['types'];
    this.teamService.getOffices().subscribe((res) => {
      this.offices = res;
    });
  }

  initializeRuleFilter() {
    if (this.data.ruleRelated) {
      this.companyService.ruleId.next(this.data.ruleId);
      this.companyService.applyAccessRights.next(this.data.applyAccessRights);
    } else {
      this.companyService.ruleId.next(null);
      this.companyService.applyAccessRights.next(null);
    }
  }

  onPageLoad() {
    this.tableDirective.onPage.subscribe((res) => {
      this.companyService.companyCategory = this.data.companyCategory;
      this.companyService.companyType = this.data.companyType;
    });
  }

  addCompany() {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.moduleLoadService.originModule = 'CompanyModule';
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        null,
        this.windowConfigService.createConfig(windowConf, 'Add New Company'),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.editCompany(res);
          this.tableDirective.reloadPage();
        });
      });
  }

  async editCompany(company) {
    await this.setCompanyAccessRightsPermissions(company);
    if (company.permissionLevel > 1) {
      this.openCompanyDetailsWindow(company);
    } else {
      this.confirmationDialogService.displayAlertModal(
        await this.translateService.get('DETAIL.NO_PERMISSION_VIEW_DETAILS').toPromise(),
      );
    }
  }

  async setCompanyAccessRightsPermissions(company) {
    if (!company.permissionLevel || company.permissionLevel == 0) {
      await this.getPrivilegeSets(company.id)
        .toPromise()
        .then((res) => {
          company.permissionLevel = res.level;
          company.viewSet = res.viewSet;
          company.editSet = res.editSet;
        });
    }
  }

  openCompanyDetailsWindow(company) {
    let windowConf = { ...COMPANY_DEAL_CONFIG_WIDER };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.editcompany;
    this.windowService
      .openWindowDeprecated(
        CompanyDetailsComponent,
        company,
        this.windowConfigService.createConfig(windowConf, company.shortName),
      )
      .then((w) => w.onDataChange.subscribe(() => this.tableDirective.reloadPage()));
  }

  openFileImportWindow() {
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    let data = new ImportFileData('COMPANY', true, 'companies');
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

  viewHistory(company) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: company, entityName: EntityAuditEnum.COMPANY };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('importCompanyToExcel'),
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openFileImportWindow();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.hasPermission('exportCompanyToExcel'),
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportCompanies();
        },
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.COMPANIES)
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  filterCompanies() {
    this.updateQTableFilter(new CompanySummaryFilter(this.filterForm.value));
    this.reloadTable();
    this.updateFilterCounter();
    this.closeSideBar();
  }

  resetFilter() {
    this.cleanForm();
    this.updateQTableFilter(new CompanySummaryFilter(null));
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  closeSideBar() {
    this.displaySearch = false;
  }

  searchOffices(event) {
    this.offices = [...this.offices];
  }

  async showPanel(event, overlaypanel: OverlayPanel, company) {
    await this.setCompanyAccessRightsPermissions(company);
    overlaypanel.toggle(event);
  }

  onUnselectLinkedTo(event?: any) {
    let linkedTo = this.filterForm.get('linkedTo')?.value || [];
    linkedTo = linkedTo.filter((item: any) => item.id !== event.id);
    this.filterForm.patchValue({ linkedTo });
  }

  onSelectLinktedTo(event?: any) {
    var linkedTo = this.filterForm.get('linkedTo')?.value || [];
    linkedTo = [...event];
    this.filterForm.patchValue({ linkedTo });
  }

  onCountryPatched(countries: any) {
    this.displaySearch = true;
    this.countryTreeComponent.setCountriesFromSavedSearch(countries);
    this.filterForm.patchValue({ locations: countries });
  }

  /**
   * todo: do not delete
   * @param $event
   */
  onTypePatched($event: any) {
    this.contactTypeTreeComponent.setCountriesFromSavedSearch({ types: [$event] });
  }

  isCompanyDeletable(company): boolean {
    return company.permissionLevel === 4;
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.setFormValueOnSavedSearchChange(savedForm);
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.locations);
    this.contactTypeTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  setFormValueOnSavedSearchChange(savedForm: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.filterForm.patchValue(savedForm.formPatcher);
    this.updateSavedSearchInfoName(savedForm.name);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('company', id);
  }

  private cleanForm() {
    this.filterForm.patchValue({ locations: [], offices: [], types: [] });
    this.linkedToModel = [];
    this.filterForm.get('linkedTo')?.setValue([]);
  }

  private exportCompanies() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'companies',
        this.companyService.companySummaryFilter.getValue(),
        this.tableDirective.tableColumns,
        'Companies.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private updateQTableFilter(portfolioFilter: CompanySummaryFilter) {
    this.companyService.companySummaryFilter.next(portfolioFilter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private reloadTable() {
    this.tableDirective.reloadPage();
  }
}
