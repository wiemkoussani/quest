import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { FundRaising } from 'src/app/fund-raising-opportunity/models/fund-raising';
import { ConfirmationDialogService, INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { FundRaisingOpportunityService } from 'src/app/fund-raising-opportunity/services/fund-raising-opportunity.service';
import { FundRaisingDialogComponent } from '../fund-raising-dialog/fund-raising-dialog.component';
import { FundRaisingOverviewComponent } from '../fund-raising-overview/fund-raising-overview.component';
import { SearchService } from '../../../utils/services/search.service';
import {
  FUND_RAISING_OPPORTUNITY_CONFIG,
  FUND_RAISING_OPPORTUNITY_DIALOG_CONFIG,
  TableConfig,
} from '../../fund-raising-opportunity.config';
import { AuditComponent, FilterService, TableDirective } from 'utils-lib';
import { FundRaisingParameters } from '../../models/fund-raising-parameters';
import { noop } from 'rxjs';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { TableUtil } from '../../../utils/models/table-util';
import { RELATEDTO } from '../../models/fund-raising-enum';
import { EntityAuditEnum, EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { AuditsService } from '../../../utils/services/audits.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { CurrentSubscriptionServiceDestroyer } from '../../../utils/services/rxjs-subscription-cleaner/current-subscription-service-destroyer.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { MessageService } from 'primeng/api';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { EntityComponentBuilderService } from '../../../utils/services/entity-component-builder.service';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-fund-raising-list',
  templateUrl: './fund-raising-list.component.html',
  styleUrls: ['./fund-raising-list.component.css'],
  providers: [MessageService, CurrentSubscriptionServiceDestroyer],
})
export class FundRaisingListComponent extends AuditComponent implements OnInit {
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  @Output() onFundRelatedOperation = new EventEmitter<any>();
  items = [];
  parameters: FundRaisingParameters = new FundRaisingParameters();
  fundRaisingList: FundRaising[] = [];
  filterForm: FormGroup = this.fb.group({
    fund: [[]],
    fundRaisingStatus: [[]],
    investor: [[]],
    investorVehicle: [[]],
    temperature: [[]],
  });
  displayFilter: boolean;
  tableDirective: TableDirective;
  componentName: any;
  tableUtil: TableUtil = new TableUtil(
    this.frService.loadFundRaisingPage,
    this.frService.getFrTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  waitingForExport: boolean;
  Operations = Operations;
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'fund', isPresent: false, value: 'Fund', content: [], field: 'name' },
    { name: 'fundRaisingStatus', isPresent: false, value: 'Fund Raising Status', content: [], field: 'value' },
    { name: 'investor', isPresent: false, value: 'Investor', content: [], field: 'name' },
    { name: 'investorVehicle', isPresent: false, value: 'Investor Vehicle', content: [], field: 'value' },
    { name: 'temperature', isPresent: false, value: 'Temperature', content: [], field: 'value' },
  ];
  currentSavedSearchName = '';
  isInvestorRelated: boolean = false;
  isFundRelated: boolean = false;
  constructor(
    private translateService: TranslateService,
    private filterCalculatorService: FilterCalculatorService,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private exportBackendService: ExportBackendService,
    private fb: UntypedFormBuilder,
    private frService: FundRaisingOpportunityService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private permissionService: PermissionService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private filterService: FilterService,
    private windowConfigService: WindowConfigService,
    private auditService: AuditsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private parameterStorageService: ParameterStorageService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private destroyer: CurrentSubscriptionServiceDestroyer,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedAuditService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    this.initButtons();
    this.frService.setFields(this.data);
    this.parameterStorageService.getFundRaisingsParameters().subscribe((res) => {
      this.parameters = res;
      this.initFilterFields();
    });
    // this.initFilterFields();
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
        command: () => {
          this.export();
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
            .openTableColumnEditor(this.tableDirective, this.frService.getDynamicTableColumnEnum())
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  onFilterClick() {
    this.updateQTableFilter();
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  private updateQTableFilter() {
    this.frService.filter.next(this.filterForm.value);
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  onResetFilter() {
    this.cleanForm();
    this.updateQTableFilter();
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
    this.updateSavedSearchInfoName('');
  }

  private cleanForm() {
    this.filterForm.patchValue({
      fund: [],
      fundRaisingStatus: [],
      investor: [],
      investorVehicle: [],
      temperature: [],
    });
    this.initFilterFields();
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  addFundRaising() {
    let windowConf = { ...FUND_RAISING_OPPORTUNITY_DIALOG_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.addFROpportunity;
    // (this.data.fundRelated) ? this.onFundRelatedOperation.emit() : noop();
    let data: any = { ...this.data };
    this.windowService
      .openWindowDeprecated(
        FundRaisingDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_FUNDRAISING),
      )
      .then((addFRWindow) => {
        addFRWindow.onDataChange.subscribe((fundRaising) => {
          this.editFundRaising(fundRaising);
          this.tableDirective.reloadPage();
        });
      });
  }

  deleteFundRaising(fundRaising: FundRaising) {
    if (this.hasPermission('removeFundRaising')) {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to delete this FundRaising?')
        .subscribe(() => {
          this.frService.deleteFundRaising(fundRaising.id).subscribe((res) => {
            this.globalMessageService.NotificationPopupGenerator(
              NotificationStatusEnum.Success,
              NotificationTypeEnum.Delete,
              EntityEnum.FUNDRAISING,
            );
            this.tableDirective.reloadPage();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to remove fundRaising');
    }
  }

  editFundRaising(fundRaising) {
    if (!this.hasPermission('editFundRaising')) {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to edit fundRaising');
    } else {
      this.data.fundRaisingRelated ? this.editFundRaisingByDependency(fundRaising, RELATEDTO.FUNDRAISING) : noop();
      this.data.fundRelated ? this.editFundRaisingByDependency(fundRaising, RELATEDTO.FUND) : noop();
      this.data.investorRelated ? this.editFundRaisingByDependency(fundRaising, RELATEDTO.INVESTOR) : noop();
      this.data.investorVehicleRelated
        ? this.editFundRaisingByDependency(fundRaising, RELATEDTO.INVESTOR_VEHICLE)
        : noop();
    }
  }

  async editFundRaisingByDependency(fundRaising, relatedTo: RELATEDTO) {
    let windowConf = { ...FUND_RAISING_OPPORTUNITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.EditFundRaising;
    await this.frService
      .getFundRaisingDetails(fundRaising.id)
      .toPromise()
      .then((res) => {
        this.getAdditionalDetails(fundRaising, res);
      });
    fundRaising.fundRaisingRelated = true;
    fundRaising.editMode = true;

    relatedTo == RELATEDTO.FUNDRAISING
      ? (fundRaising.fundRaisingRelated = true)
      : relatedTo == RELATEDTO.INVESTOR
      ? (fundRaising.investorRelated = true)
      : relatedTo == RELATEDTO.FUND
      ? (fundRaising.fundRelated = true)
      : (fundRaising.investorVehicleRelated = true);
    let data = {
      ...fundRaising,
      isReadOnlyAccessRights: !this.isFundRaisingEditable(fundRaising),
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    this.windowService
      .openWindow(
        FundRaisingOverviewComponent,
        data,
        this.windowConfigService.createConfig(windowConf, fundRaising.fundRaisingName),
      )
      .then((editFRWindow) => {
        editFRWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  getAdditionalDetails(fundRaising, data) {
    fundRaising.actions = data.actions;
    fundRaising.approach = data.approach;
    fundRaising.leadContacts = data.leadContacts;
    fundRaising.placementAgent = data.placementAgent;
    fundRaising.high = data.high;
    fundRaising.low = data.low;
  }

  export() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'fund-raisings',
        this.frService.filter.getValue(),
        this.tableDirective.tableColumns,
        'FundRaising.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  editDblClickEventHandler(fundRaising) {
    (this.data.fundRelated ? this.hasUpdateOperationAccess() : true) ? this.editFundRaising(fundRaising) : noop();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess;
  }

  viewHistory(fr?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: fr, entityName: EntityAuditEnum.FUNDRAISING };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  setFormValue(savedForm: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.filterForm.patchValue(savedForm.formPatcher);
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  closeFilterSideBar() {
    this.displayFilter = false;
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }

  isFundRaisingViewable(fundRaising: FundRaising) {
    return fundRaising.permissionLevel > 1;
  }

  isFundRaisingEditable(fundRaising: FundRaising) {
    return fundRaising.permissionLevel > 2;
  }

  isFundRaisingDeletable(fundRaising: FundRaising): boolean {
    return fundRaising.permissionLevel === 4;
  }

  onFundClick(fundId: number) {
    this.entityComponentBuilderService.openFundWindowDetails(fundId).then();
  }

  onInvestorClick(investorId: any) {
    this.entityComponentBuilderService.openInvestorWindowDetails(investorId).then();
  }

  onVehicleClick(vehicle: any) {
    this.entityComponentBuilderService.openVehicleWindowDetails(vehicle.id).then();
  }

  onTemperatureClick(value: string) {
    this.displayFilter = true;
    this.clickableColumnsFormPickerService.patchFormList(
      this.parameters.temperature,
      value,
      'temperature',
      'value',
      this.filterForm,
    );
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  initFilterFields() {
    if (!isNil(this.data) && !isNil(this.data.type) && this.data.type.type == 'VEHICLE_TYPE') {
      this.isInvestorRelated = true;
      let element = this.parameters.investors.find((investor) => investor?.id === this.data.parentInvestor.id);

      let selectedInvestors = [];
      selectedInvestors.push(element);
      this.patchFilterInvestors(selectedInvestors);
    } else if (!isNil(this.data) && !isNil(this.data.investor)) {
      this.isInvestorRelated = true;
      let element = this.parameters.investors.find((investor) => investor?.id === this.data.investor.id);

      let selectedInvestors = [];
      selectedInvestors.push(element);
      this.patchFilterInvestors(selectedInvestors);
    }
    if (!isNil(this.data) && !isNil(this.data.fund)) {
      this.isFundRelated = true;
      let element = this.parameters.funds.find((fund) => fund?.id === this.data.fund.id);

      let selectedFunds = [];
      selectedFunds.push(element);
      this.patchFilterFunds(selectedFunds);
    }
  }

  patchFilterInvestors(selectedInvestors: any[]) {
    this.filterForm.patchValue({
      investor: selectedInvestors,
    });
  }
  patchFilterFunds(selectedFunds: any[]) {
    this.filterForm.patchValue({
      fund: selectedFunds,
    });
  }
}
