import { AfterViewChecked, Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { isNil } from 'lodash';
import { FeesService } from '../../services/fees.service';
import { ConfirmationDialogService, INTRO_CONFIG_PORTFOLIO, WindowConfigService, WindowService } from 'window-lib';
import { AddFeesComponent } from '../add-fees/add-fees.component';
import { AuditComponent, FilterService, FooterUtils, GeneralConfigUtils, TableDirective } from 'utils-lib';
import { FooterFieldConfig, NotificationStatusEnum, TableColumn } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FeesDto } from '../../models/fees-dto';
import { SearchService } from '../../../utils/services/search.service';
import { FeesParameter } from '../../models/feesParamter';
import { ADD_FEES_CONFIG, TableConfig } from '../../fees-config';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { noop } from 'rxjs';
import { TableUtil } from '../../../utils/models/table-util';
import { FeesFilter } from '../../models/fees-filter';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { FeesTotalIndicators } from '../../models/FeesTotalIndicators';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { saveAs } from 'file-saver';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-fees',
  templateUrl: './fees.component.html',
  styleUrls: ['./fees.component.css'],
})
export class FeesComponent extends AuditComponent implements OnInit, AfterViewChecked {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;

  feesList: FeesDto[] = [];
  feesTotalIndicators: FeesTotalIndicators;
  feesParameter: FeesParameter = new FeesParameter();
  filterForm: FormGroup = this.fb.group({
    funds: [[]],
    companies: [[]],
    advisors: [[]],
    classifications: [[]],
  });
  displayFilter: boolean;
  tableDirective: TableDirective;
  tableUtil: TableUtil = new TableUtil(
    this.feesService.loadFeesPage,
    this.feesService.getFeesTableColumns,
    null,
    TableConfig.getFieldMapping(),
    this.feesService.getFeesTotalSummary,
  );
  items: any;
  componentName: any;
  waitingForExport = false;
  isFundFromDealSideFilter = false;

  isCompanyFromDealSideFilter = false;
  Operations = Operations;
  totalOfFilteredElements = 0;
  tableColumnsAsInput: TableColumn[] = [];
  formControlProperties: formControlProperty[] = [
    { name: 'funds', isPresent: false, value: 'Fund', content: [], field: 'name' },
    { name: 'companies', isPresent: false, value: 'Companies', content: [], field: 'name' },
    { name: 'advisors', isPresent: false, value: 'Advisors', content: [], field: 'name' },
    { name: 'classifications', isPresent: false, value: 'Classifications', content: [], field: 'value' },
  ];
  protected readonly ConfigUtil = GeneralConfigUtils;
  protected readonly TableConfig = TableConfig;
  private fieldConfigs = TableConfig.getFieldConfigs(this.featureToggleService);
  constructor(
    private filterCalculatorService: FilterCalculatorService,
    private translateService: TranslateService,
    private exportBackendService: ExportBackendService,
    private fb: UntypedFormBuilder,
    private feesService: FeesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private confirmationDialogService: ConfirmationDialogService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    public featureToggleService: FeatureToggleService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }
  ngOnInit() {
    this.initButtons();
    isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
    this.feesService.setFields(this.data);
    this.feesService.getFeesParameters().subscribe((res) => (this.feesParameter = res));
    this.initFilterFields();
  }
  AfterFirstViewChecked = 0;
  ngAfterViewChecked() {
    if (this.tableDirective && this.AfterFirstViewChecked === 0) {
      this.tableColumnsAsInput = this.tableDirective.tableColumns;
      this.AfterFirstViewChecked++;
    }
  }
  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateQTableFilter() {
    let filter: FeesFilter = this.filterForm.value;
    this.feesService.filter.next(filter);
  }

  initFilterFields() {
    this.isCompanyFromDealSideFilter = false;
    this.isFundFromDealSideFilter = false;
    if (!isNil(this.data.deal)) {
      if (!isNil(this.data.deal.company)) {
        let selectedCompany = [];
        selectedCompany.push(this.resetCompanyTypeBeforeFilter(this.data.deal.company));
        this.patchFilterCompanies(selectedCompany);
      }
      if (!isNil(this.data.deal.fund)) {
        let selectedFund = [];
        selectedFund.push(this.data.deal.fund);
        this.patchFilterFunds(selectedFund);
      }
    }
  }
  resetCompanyTypeBeforeFilter(companyToConvert) {
    let company = { ...companyToConvert };
    company.type = null;
    return company;
  }
  patchFilterCompanies(selectedCompany: any[]) {
    this.filterForm.patchValue({
      companies: selectedCompany,
    });
    this.isCompanyFromDealSideFilter = true;
  }
  patchFilterFunds(selectedFund: any[]) {
    this.filterForm.patchValue({
      funds: selectedFund,
    });
    this.isFundFromDealSideFilter = true;
  }
  onFilterClick() {
    this.updateQTableFilter();
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  addFees() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.addFees;
    let data: any;
    data = {
      feesId: null,
      deal: this.data.deal,
      isGlobal: this.data.isGlobal,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.windowService
      .openWindowDeprecated(
        AddFeesComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_FEES),
      )
      .then((addFeesWindow) => {
        addFeesWindow.onDataChange.subscribe((res) => {
          this.reloadTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Fees saved',
            'Success',
          );
        });
      });
  }
  editFees(fees?: FeesDto) {
    let windowConf = { ...ADD_FEES_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.editFees;
    let data: any;
    data = { fees, deal: this.data.deal, isGlobal: this.data.isGlobal };
    if (fees != null) {
      data = {
        ...data,
        isReadOnlyAccessRights: !this.isFeesEditable(fees),
        documentSource: this.data?.documentSource,
        relatedToEntity: this.data?.relatedToEntity,
      };
    }
    this.windowService
      .openWindowDeprecated(
        AddFeesComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_FEES),
      )
      .then((addFeesWindow) => {
        addFeesWindow.onDataChange.subscribe((res) => {
          this.reloadTable();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Fees saved',
            'Success',
          );
        });
      });
  }

  viewHistory(fees?: FeesDto) {
    const title = 'Revisions';
    const data = { entity: fees, entityName: 'Fees' };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }
  currentSavedSearchName = '';

  resetFilter() {
    this.cleanForm();
    this.updateQTableFilter();
    this.updateFilterCounter();
    this.reloadTable();
    this.closeSideBar();
  }

  removeFees(feesId) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to delete this fee ?').subscribe(() => {
      this.feesService.deleteFees(feesId).subscribe((res) => {
        this.reloadTable();
      });
    });
  }

  exportFees() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'portfolios/fees',
        this.feesService.filter.getValue(),

        this.tableDirective.tableColumns,
        'fees.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  editDblClickEventHandler(fee) {
    this.hasUpdateAccessOperation() ? this.editFees(fee) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }
  setFormValueOnSavedSearchChange(savedForm: { formPatcher: any; name: string }) {
    this.filterForm.patchValue(savedForm.formPatcher);
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  exportRegisterFees() {
    this.feesService.exportAllRegisterFees().subscribe((res) => {
      this.downloadFile(res);
    });
  }

  downloadFile(res) {
    this.feesService.downloadFile(res['id']).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, 'RegisterFees.csv');
    });
  }
  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('FEES.EXPORT_FEES').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportFees();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('FEES.EXPORT_REGISTER_FEES').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportRegisterFees();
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
            .openTableColumnEditor(this.tableDirective, this.feesService.getTableType())
            .subscribe(),
      },
    ];
  }

  closeSideBar() {
    this.displayFilter = false;
  }
  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isFeesViewable(fees) {
    return fees.permissionLevel > 1;
  }

  isFeesEditable(fees) {
    return fees.permissionLevel > 2;
  }

  isFeesDeletable(fees): boolean {
    return fees.permissionLevel === 4;
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  private cleanForm() {
    this.filterForm.patchValue({
      funds: [],
      companies: [],
      advisors: [],
      classifications: [],
    });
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

  isFooterSpecialVisible(tableColumn: TableColumn) {
    return FooterUtils.isFooterSpecialVisible(tableColumn, this.fieldConfigs);
  }

  isEmptyFooterVisible(tableColumn: TableColumn) {
    return FooterUtils.isEmptyFooterVisible(tableColumn, this.fieldConfigs);
  }

  getFieldTransformedValue(tableColumn: TableColumn, entity: unknown) {
    return GeneralConfigUtils.getFieldTransformedValue(this.fieldConfigs, tableColumn, entity);
  }
}
