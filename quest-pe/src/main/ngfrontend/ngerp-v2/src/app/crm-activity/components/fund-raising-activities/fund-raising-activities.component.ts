import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { FundRaisingActivity } from 'src/app/crm-activity/models/fund-raising-activity';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ActivityFilter } from 'src/app/crm-activity/models/activity-filter';
import { ActivityService } from '../../services/activity.service';
import { SearchService } from '../../../utils/services/search.service';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import {
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  FundName,
  PageQuery,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { isNil } from 'lodash';
import { ConfirmationDialogService, INTRO_CONFIG_CONTACT, WindowConfigService, WindowService } from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ADD_ACTIVITY_CONFIG, TableConfig } from '../../crm-activity.config';
import { TableOperationsConfig } from '../../../utils/models/table-operation-config';
import { classModeEnum, TableDirective, AuditComponent, FilterService } from 'utils-lib';
import { TableUtil } from 'src/app/utils/models/table-util';
import { fromEvent, Subscription } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { UntypedFormBuilder } from '@angular/forms';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { EntityComponentBuilderService } from '../../../utils/services/entity-component-builder.service';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';
import { Sidebar } from 'primeng/sidebar';

@Component({
  selector: 'app-fund-raising-activities',
  templateUrl: './fund-raising-activities.component.html',
  styleUrls: ['./fund-raising-activities.component.css'],
  providers: [ConfirmationService],
})
export class FundRaisingActivitiesComponent extends AuditComponent implements OnInit {
  tableDirective: TableDirective;
  @ViewChild('filterButton', { static: true }) filterButton;
  filterForm = this.fb.group({
    date: [],
    funds: [[]],
    investors: [[]],
  });

  nbOfRows: number = 20;
  totalRecords: number;

  fundRaisingActivities: FundRaisingActivity[];
  filter: ActivityFilter = new ActivityFilter();
  filterFunds: any[];
  filterInvestors: any[];

  filterOn: boolean = false;
  filteredDataMode: boolean = false;

  activityComponent: AddActivityComponent;
  fundName: FundName;
  isByFund: boolean;
  tableUtil = new TableUtil(
    this.activityService.loadFundRaisingActivitiesPage,
    this.activityService.getFundRaisingActivityTableColumns,
    TableConfig.converter,
    TableConfig.getfundRaisingFieldMapping(),
  );
  filterClicks: Subscription;
  data: any;
  details: any;
  translateData: any;
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'date', isPresent: false, value: 'Date', content: [], field: null },
    { name: 'funds', isPresent: false, value: 'Funds', content: [], field: 'name' },
    { name: 'investors', isPresent: false, value: 'Investors', content: [], field: 'name' },
  ];
  items: any[];
  currentSavedSearchName = '';
  protected readonly classModeEnum = classModeEnum;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private translateService: TranslateService,
    private filterCalculatorService: FilterCalculatorService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private fb: UntypedFormBuilder,
    private activityService: ActivityService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private permissionService: PermissionService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private filterService: FilterService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedAuditService);
    this.fundRaisingActivities = [];
    this.filterFunds = [];
    this.filterInvestors = [];
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit() {
    this.initButtons().then();
    if (this.data.isByFund) {
      this.filterForm.patchValue({ funds: [this.data.fundName] });
      let inv = {
        id: this.data.investor.id,
        shortName: this.data.investor.shortName,
        name: this.data.investor.shortName,
      };
      this.filterForm.patchValue({ investors: [inv] });
    }

    let filter = this.filterForm.value;
    let activityFilter = new ActivityFilter(filter.date, filter.funds, filter.investors);
    this.activityService.filter.next(activityFilter);
    this.activityService.readOnly = this.data.readOnly;
    this.activityService.revisionId = this.data.revisionId;
    this.activityService.entityId = this.data.fundName?.id;
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  addFundRaisingActivity() {
    this.editFundRaisingActivity();
  }

  async editFundRaisingActivity(activity?) {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editActivity;
    let title: string;
    let data: any;
    data = {
      activity,
      fundName: this.data.fundName,
      isFundRaisingActivity: true,
      investor: this.data.investor,
      documentSource: this.data?.documentSource,
      relatedToEntity: this.data?.relatedToEntity,
    };
    if (activity) {
      const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = { ...data, isReadOnlyAccessRights: !this.isActivityEditable(activity) };
    }
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      title = activity != null ? res.EDIT_FUNDRAISING_ACTIVITY : res.ADD_FUNDRAISING_ACTIVITY;
    });
    this.windowService
      .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.refreshFundRaisingActivities();
        });
      });
  }

  viewActivityHistory(activity?) {
    let title = 'Revisions';
    var data = { entity: activity, entityName: EntityAuditEnum.ACTIVITY };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  showFilterSection() {
    this.filterOn = !this.filterOn;
  }

  onResetFilter() {
    this.cleanForm();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  deleteFundRaisingActivity(frActivity: FundRaisingActivity) {
    if (this.hasPermission('removeActivity')) {
      this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_ACTIVITY).subscribe(() => {
        this.activityService.removeActivity(frActivity.id).subscribe(() => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Delete,
            EntityEnum.ACTIVITY,
          );
          this.refreshFundRaisingActivities();
        });
      });
    } else {
      this.confirmationDialogService.displayAlertModal(this.details.NO_PERMISSION_REMOVE_ACTIVITY);
    }
  }

  filterWord(filterWord: any) {
    throw new Error('Method not implemented.');
  }

  setPage(data, page) {
    let index: number = (page - 1) * this.nbOfRows;
    if (this.fundRaisingActivities[index] == undefined) {
      data.map((frActivity) => {
        /* let fundRaisingActivity: FundRaisingActivity = new FundRaisingActivity();
                fundRaisingActivity.convertToFRActivity(frActivity);
                fundRaisingActivity.setFields(); */
        this.fundRaisingActivities[index] = frActivity;
        index++;
      });
    }
  }

  refreshFundRaisingActivities() {
    this.tableDirective.totalRecords = 0;
    this.tableDirective.currentPage.pageNumber = this.tableDirective.table.first / 20 + 1;
    this.tableDirective.getPage(this.tableDirective.currentPage).subscribe((res) => {
      this.tableDirective.totalRecords = res['count'];
    });
  }

  getInvestors(activity) {
    console.log(activity.investors.map((inv) => inv?.investorEntity));
    return activity.investors.map((inv) => inv?.investorEntity);
  }

  closeFilterSideBar() {
    this.filterOn = false;
  }

  async showPanel(event, overlaypanel: OverlayPanel, activity) {
    const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
    activity.permissionLevel = permissionLevel;
    overlaypanel.toggle(event);
  }

  isActivityViewable(activity: FundRaisingActivity) {
    return activity.permissionLevel > 1;
  }

  isActivityEditable(activity: FundRaisingActivity) {
    return activity.permissionLevel > 2;
  }

  isActivityDeletable(activity: FundRaisingActivity): boolean {
    return activity.permissionLevel === 4;
  }

  onFundClick(fund: any) {
    this.entityComponentBuilderService.openFundWindowDetails(fund.id).then();
  }

  onInvestorClick(investor: any) {
    this.entityComponentBuilderService.openInvestorWindowDetails(investor.id).then();
  }

  onExternalParticipantClick(contact: any) {
    this.entityComponentBuilderService.openContactWindowDetails(contact.id).then();
  }

  onDateClick(introducedDate: string) {
    this.filterOn = true;
    this.filterForm.patchValue({ date: new Date(introducedDate) });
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.FUNDRAISING_ACTIVITIES)
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  onFilterClick() {
    let filter = this.filterForm.value;
    let activityFilter = new ActivityFilter(filter.date, filter.funds, filter.investors);
    this.updateQTableFilter(activityFilter);
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.filterForm.patchValue({
      ...savedForm.formPatcher,
      date: savedForm.formPatcher.date != null ? new Date(savedForm.formPatcher.date) : null,
    });
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
  }

  private updateQTableFilter(activityFilter: ActivityFilter) {
    this.activityService.filter.next(activityFilter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }

  private cleanForm() {
    this.filterForm.patchValue({
      date: '',
      funds: [],
      investors: [],
    });
    if (this.data.isByFund) this.filterForm.patchValue({ funds: [this.data.fundName] });
  }

  private updateSavedSearchInfoName(s: string) {
    this.currentSavedSearchName = s;
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }
}
