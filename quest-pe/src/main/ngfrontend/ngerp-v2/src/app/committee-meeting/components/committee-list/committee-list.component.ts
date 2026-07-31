import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { Committee } from 'src/app/committee-meeting/models/committee';
import { ConfirmationDialogService, INTRO_CONFIG_COMMITEE, WindowConfigService, WindowService } from 'window-lib';
import { CommitteeAddComponent } from '../committee-add/committee-add.component';
import { COMMITTEE_ADD_CONFIG, COMMITTEE_TYPES } from '../../committee-meeting.config';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  PageQuery,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { CommitteeService } from '../../services/committee.service';
import { OverviewComponent } from '../profile/overview/overview.component';
import { AuditComponent, ContentUtil, FilterService, GeneralConfigUtils, LARGE, TableDirective } from 'utils-lib';
import { CommitteeParameters } from '../../models/committee-parameters';
import { CommitteeFilter } from '../../models/committee-filter';
import { switchMap } from 'rxjs/operators';
import { noop, Observable, of } from 'rxjs';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { TranslateService } from '@ngx-translate/core';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableUtil } from '../../../utils/models/table-util';
import { TableConfig } from '../../committee-config';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumn } from '../../../utils/models/table-column';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { DealService } from 'src/app/deal/services/deal.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { EntityComponentBuilderService } from '../../../utils/services/entity-component-builder.service';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-committee-list',
  templateUrl: './committee-list.component.html',
  styleUrls: ['./committee-list.component.css'],
})
export class CommitteeListComponent extends AuditComponent implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  @ViewChild('CommitteeTable', { static: true }) table: Table;
  @ViewChild('filterButton', { static: true }) filterButton;

  tableDirective: TableDirective;
  nbOfRows: number = 20;
  totalRecords: number;
  committees: Committee[] = [];
  filterWord: string;
  filterFields: any[] = ['committeeType', 'date', 'location.name'];
  displaySearch: boolean = false;
  committeeTypes: any[];
  parameters: CommitteeParameters;
  filter: CommitteeFilter;
  dataFilteredMode: boolean = false;
  componentName: any;
  translateData: any;
  details: any;
  revisionId: number;
  tableUtil = new TableUtil(
    this.committeeService.getCommitteesPage,
    this.committeeService.getCommitteesTableColumns,
    TableConfig.commiteeConverter,
    TableConfig.getCommitteeFieldMapping(),
  );
  tableMode: boolean = true;
  currentPage: number = 1;
  formToSave: any;
  items: any;
  deals: any[];
  funds: any[];
  selectedFilterDeals: any[] = [];
  selectedFilterFunds: any[] = [];
  waitingForExport = false;
  totalOfFilteredElements = 0;

  filterForm: FormGroup = this.fb.group({
    type: [],
    deals: [],
    funds: [],
    startDate: Date,
    locations: [],
    participants: [],
  });

  formControlProperties: formControlProperty[] = [
    { name: 'type', isPresent: false, value: 'Type', content: [], field: 'value' },
    { name: 'deals', isPresent: false, value: 'Deals', content: [], field: 'dealName' },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'name' },
    { name: 'startDate', isPresent: false, value: 'Start Date', content: [], field: 'name' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'value' },
    { name: 'participants', isPresent: false, value: 'Participants', content: [], field: 'fullName' },
  ];
  committeeTemplates: TableColumn[] = [];
  Operations = Operations;
  currentSavedSearchName = '';
  protected readonly ConfigUtil = GeneralConfigUtils;
  protected readonly ContentUtil = ContentUtil;
  @Input() companyMode: boolean = false;
  @Input() dealMode: boolean = false;
  @Input() fundMode: boolean = false;
  constructor(
    sharedService: SharedAuditService,
    private fb: UntypedFormBuilder,
    private filterCalculatorService: FilterCalculatorService,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private exportBackendService: ExportBackendService,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private committeeService: CommitteeService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private filterService: FilterService,
    private permissionService: PermissionService,
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private dealService: DealService,
    public featureToggleService: FeatureToggleService,
    public searchService: SearchService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.committeeTypes = COMMITTEE_TYPES;
    this.parameters = new CommitteeParameters();
    this.filter = new CommitteeFilter();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
  }

  ngOnInit() {
    this.initiliazeCommitteeFilter();

    this.committeeTemplates = TableConfig.getCommitteeTableColumns(this.featureToggleService);
    this.initButtons();
    this.revisionId = isNil(this.data) ? 0 : isNil(this.data.revisionId) ? 0 : this.data.revisionId;
    if (!isNil(this.data) && !isNil(this.data.deal)) {
      this.filter.dealId = this.data.deal.id;
      isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
      this.initiliazeCommitteeFilter();
    }
    if (this.isCompanyMode()) {
      this.filter.companyId = this.data.company.id;
      isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
      this.initiliazeCommitteeFilter();
    }

    if (this.isFundMode()) {
      this.filter.fundId = this.data.fund.id;
      isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
      this.initiliazeCommitteeFilter();
      this.initFundFilterSelectFields();
    }

    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      if (this.isDealMode()) {
        this.filter.dealId = this.data.deal.id;
        isNil(this.data.hasUpdateAccess) ? (this.data.hasUpdateAccess = true) : noop();
        this.initiliazeCommitteeFilter();
        this.initDealFilterSelectFields();
      }
    } else {
      this.getCommittees();
    }
    this.getParameters();
    this.getDeals();
  }

  isCompanyMode() {
    return !isNil(this.data) && !isNil(this.data.company) && this.companyMode;
  }

  isDealMode() {
    return !isNil(this.data) && !isNil(this.data.deal) && this.dealMode;
  }

  isFundMode() {
    return !isNil(this.data) && !isNil(this.data.fund) && this.fundMode;
  }

  initFundFilterSelectFields() {
    this.selectedFilterFunds = [];
    this.selectedFilterFunds.push(this.data?.fund);
  }

  initDealFilterSelectFields() {
    this.selectedFilterDeals = [];
    this.selectedFilterDeals.push(this.data?.deal);
  }

  initiliazeCommitteeFilter() {
    this.committeeService.committeeFilter.next(this.filter);
    this.initiliazeCommitteeRuleFilter();
  }

  initiliazeCommitteeRuleFilter() {
    if (this.data?.ruleRelated) {
      this.committeeService.ruleId.next(this.data.ruleId);
      this.committeeService.applyAccessRights.next(this.data.applyAccessRights);
    } else {
      this.committeeService.ruleId.next(null);
      this.committeeService.applyAccessRights.next(null);
    }
  }

  getParameters() {
    this.committeeService
      .getParameters()
      .pipe(switchMap((params) => this.transformParams(params)))
      .subscribe((res) => {
        this.parameters.locations = res['countries'];
        this.parameters.participants = res['users'];
        this.parameters.committeeLocations = res['committeeLocations'];
        this.parameters.commiteeTypes = res['commiteeTypes'];
      });
  }

  transformParams(params): Observable<any> {
    params.users.map((user) => {
      user.username = `${user.firstName} ${user.lastName}`;
    });
    return of(params);
  }

  getCommitteesByCompanyId(id, revisionId, page, itemperpage): Observable<any> {
    if (isNil(this.data.revisionId)) {
      return this.committeeService.getCommitteesByCompany(id, page, itemperpage);
    }
    return this.committeeService.getCommitteesByCompanyAtSpecificRevision(id, revisionId, page, itemperpage);
  }

  getCommitteesByDealId() {
    this.committeeService.getCommitteesFollowupsByDealId(this.data.deal.id).subscribe((res) => {
      this.totalRecords = res.count;
      this.committees = res['results'];
    });
  }

  getCommittees() {
    if (this.data != null) {
      if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.TOPICS'))
        this.getCommitteesByCompanyId(this.data.companyId, this.data.revisionId, 1, this.nbOfRows).subscribe((res) => {
          this.totalRecords = res.count;
          this.committees = res['results'];
        });
      else if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
        this.getCommitteesByDealId();
      }
    }
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    data.map((committee) => {
      this.committees[index] = committee;
      index++;
    });
  }

  displayAlertPopUp(message: string) {
    this.confirmationDialogService.displayAlertModal(message);
  }

  isRelatedToFund(): boolean {
    return !isNil(this.data) && !isNil(this.data.fund);
  }

  addCommittee() {
    if (this.isDealMode() && !this.isRelatedToFund()) {
      this.displayAlertPopUp(this.details.FUND_NOT_SPECIFIED_ADD);
    } else {
      this.openAddCommittee();
    }
  }

  openAddCommittee() {
    let data: any;
    data = isNil(this.data)
      ? null
      : {
          deal: this.data?.deal,
          company: this.data?.company,
          fund: this.data?.fund,
          isCompanyMode: this.isCompanyMode(),
          isFundMode: this.isFundMode(),
          isDealMode: this.isDealMode(),
        };
    let windowConf = { ...COMMITTEE_ADD_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.committeeCreation;
    this.windowService
      .openWindowDeprecated(
        CommitteeAddComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_COMMITTEE_MEETING),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((committee) => {
          this.editCommittee(committee);
          this.reloadTable();
        });
      });
  }

  editCommittee(committee: Committee) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_COMMITEE.editCommittee;
    let data: any;
    data = isNil(this.data)
      ? { committeeId: committee.id }
      : {
          committeeId: committee.id,
          deal: this.data.deal,
          company: this.data?.company,
          fund: this.data?.fund,
          isCompanyMode: this.isCompanyMode(),
          isFundMode: this.isFundMode(),
          isDealMode: this.isDealMode(),
        };
    this.windowService
      .openWindowDeprecated(
        OverviewComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.PROFILE),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            this.details.COMMITTEE_SAVED,
            'Success',
          );
          this.tableDirective.reloadPage();
        });
      });
  }

  deleteCommittee(committee: Committee) {
    if (!this.isCommitteeDeletable(committee)) {
      return;
    }
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_COMMITTEE).subscribe(() => {
      this.committeeService.deleteCommittee(committee.id).subscribe(() => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.COMMITTEE_OVERVIEW,
        );
        this.tableDirective.reloadPage();
      });
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateCommittees: Committee[] = this.table.first != 0 ? this.committees.slice(0, this.table.first) : [];
      let page: Committee[] = this.committees.slice(this.table.first, this.table.first + this.nbOfRows);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateCommittees.push(entry);
      });
      this.table.value = duplicateCommittees;
      this.table.totalRecords = duplicateCommittees.length;
    } else {
      this.table.value = this.committees;
      this.table.totalRecords = this.committees.length;
    }
  }

  paginate(event) {
    this.currentPage = event.page + 1;
    this.committeeService.getCommitteesPage(new PageQuery(event.page + 1, 20, this.currentPage)).subscribe((res) => {
      this.committees = res['results'];
    });
  }

  filterCommittees() {
    this.updateFilterCounter();
    this.updateQTableFilter();
    this.reloadTable();
    this.closeFilterSideBar();
  }

  syncroniseFormWithNgModel() {
    this.filterForm.patchValue({
      type: this.filter.type,
      deals: this.selectedFilterDeals,
      funds: this.selectedFilterFunds,
      startDate: this.filter.startDate,
      locations: this.filter.locations,
      participants: this.filter.participants,
    });
  }

  resetFilter() {
    this.cleanForm();
    this.reinitialiseFilterIfNotGlobalList();
    this.closeFilterSideBar();
    this.updateFilterCounter();
    this.updateQTableFilter();
    this.reloadTable();
  }
  reinitialiseFilterIfNotGlobalList() {
    if (this.featureToggleService.isApplicable('COMMITEE_AGENDA_MODE.DEAL_FOLLOWUPS')) {
      if (this.isDealMode()) {
        this.initDealFilterSelectFields();
      }
      if (this.isFundMode()) {
        this.initFundFilterSelectFields();
      }
    }
  }

  editDblClickEventHandler(committee) {
    this.hasUpdateAccessOperation() && this.isCommitteeViewable(committee) ? this.editCommittee(committee) : noop();
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  hasUpdateAccessOperation(): boolean {
    if (isNil(this.data)) return true;
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  viewHistory(committee) {
    const title = 'Revisions';
    const data = { entity: committee, entityName: EntityAuditEnum.COMMITTEE_OVERVIEW, committeeId: committee.id };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    let formPatcher = savedForm.formPatcher;
    this.updateSavedSearchInfoName(savedForm.name);
    this.selectedFilterDeals = formPatcher.deals;
    this.selectedFilterFunds = formPatcher.funds;
    this.filter = { ...formPatcher, startDate: formPatcher.startDate != null ? new Date(formPatcher.startDate) : null };
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  closeFilterSideBar() {
    this.displaySearch = false;
  }

  getDeals() {
    this.dealService.getDeals().subscribe((res) => (this.deals = res));
  }

  setDealAndFundIds() {
    this.filter.deals = this.selectedFilterDeals.map((deal) => deal.id);
    this.filter.funds = this.selectedFilterFunds.map((fund) => fund.id);
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  async initButtons() {
    return (this.items = [
      {
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.COMMITTEE)
            .subscribe(),
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-cloud-download',
        command: () => this.exportCommittee(),
      },
    ]);
  }

  exportCommittee() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'committee',
        this.committeeService.committeeFilter.getValue(),
        this.tableDirective.tableColumns,
        'Committee.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  isCommitteeViewable(committee: Committee) {
    return committee.permissionLevel > 1;
  }

  isCommitteeDeletable(committee: Committee): boolean {
    return committee.permissionLevel === 4;
  }

  onFundClick(id: number) {
    this.entityComponentBuilderService.openFundWindowDetails(id).then();
  }

  patchFiler(value: string) {
    this.displaySearch = true;
    this.filter.type = this.parameters.commiteeTypes.filter((elem) => elem.value === value);
  }

  patchDate(date: Date) {
    this.displaySearch = true;
    this.filter.startDate = date;
  }

  patchLocation(value: string) {
    this.displaySearch = true;
    this.filter.locations = this.parameters.committeeLocations.filter((elem) => elem.value === value);
  }

  isCommitteeLocation(type: string) {
    return type === 'COMMITTEE_LOCATION';
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateQTableFilter() {
    this.setDealAndFundIds();
    this.committeeService.committeeFilter.next(this.filter);
  }

  private updateFilterCounter() {
    this.syncroniseFormWithNgModel();
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private cleanForm() {
    this.selectedFilterDeals = [];
    this.selectedFilterFunds = [];
    this.filter = new CommitteeFilter();
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }
}
