import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import {
  Activity,
  AfricinvestEntity,
  ComponentIdentifierForVisibilityEnum,
  EntityAuditEnum,
  NotificationStatusEnum,
  PageQuery,
} from 'models-lib';
import { ActivityService } from '../../services/activity.service';
import { AddActivityComponent } from '../add-activity/add-activity.component';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { isNil, isUndefined } from 'lodash';
import { ADD_ACTIVITY_CONFIG, TableConfig } from '../../crm-activity.config';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { AuditComponent, classModeEnum, FilterService, LARGE, TableDirective } from 'utils-lib';
import { TableOperationsConfig } from 'src/app/utils/models/table-operation-config';
import { TableUtil } from 'src/app/utils/models/table-util';
import { fromEvent, noop, Subject, Subscription } from 'rxjs';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { switchMap, takeUntil, tap } from 'rxjs/operators';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { UntypedFormBuilder, FormGroup } from '@angular/forms';
import { ActivityFilterDto } from '../../models/activity-filter-dto';
import { SearchService } from 'src/app/utils/services/search.service';
import { TranslateService } from '@ngx-translate/core';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ContactDetailsComponent } from 'src/app/crm-contact/components/contact-details/contact-details.component';
import {
  entityBuilderTypeEnum,
  EntityComponentBuilderService,
  getValueWithKeyEqual,
} from '../../../utils/services/entity-component-builder.service';
import { EntityRelatedDto } from '../../../bidirectional-relations/models/EntityRelatedDto';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-activities-window',
  templateUrl: './activities-window.component.html',
  styleUrls: ['./activities-window.component.css'],
})
export class ActivitiesWindowComponent extends AuditComponent implements OnInit {
  @Input() company: any;
  @Input() isByDeal: boolean = false;

  activityTypes: any[] = [];

  tableDirective: TableDirective;
  activities: Activity[] = [];
  displayActivitiesParam: string = 'all';
  isGlobal: boolean = true;
  totalRecords: number = 0;
  destroyed$: Subject<{}> = new Subject();
  tableUtil = new TableUtil(
    this.activityService.loadActivities,
    this.activityService.getActivityTableColumns,
    TableConfig.contactActivityConverter,
    TableConfig.getFieldMapping(),
  );
  hasUpdateAccess: boolean = true;
  activitiesTranslation: any;
  componentName: any;
  displayFilter: boolean;
  filterClicks: Subscription;
  filterForm: FormGroup = this.fb.group({
    type: [[]],
    startDate: [],
    endDate: [],
    relatedTo: [[]],
  });
  displaySearch: boolean;
  isFundRelated: boolean = false;
  items: any[];
  currentSavedSearchName = '';
  totalOfFilteredElements = 0;
  formControlProperties: formControlProperty[] = [
    { name: 'type', isPresent: false, value: 'First Date', content: [], field: 'value' },
    { name: 'relatedTo', isPresent: false, value: 'Linked To', content: [], field: 'name' },
    { name: 'startDate', isPresent: false, value: 'Start Date', content: [], field: null },
    { name: 'endDate', isPresent: false, value: 'End Date', content: [], field: null },
  ];
  protected readonly classModeEnum = classModeEnum;
  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  constructor(
    private filterCalculatorService: FilterCalculatorService,
    private translateService: TranslateService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private activityService: ActivityService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    public globalDeleteService: GlobalDeleteService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private featureToggleService: FeatureToggleService,
    private fb: UntypedFormBuilder,
    public searchService: SearchService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('ACTIVITIES').subscribe((res) => {
      this.activitiesTranslation = res;
    });
  }

  ngOnInit() {
    this.initButtons().then();
    this.initializeRuleFilter();
    //audit related
    this.activityService.readOnly = this.data.readOnly;
    this.activityService.entityId = this.data.company
      ? this.data.company.id
      : this.data.readOnly
      ? this.data.entity.companyProfile.company.id
      : this.data.id;
    this.activityService.revisionId = this.data.revisionId;
    //**
    if (this.data.fundName) {
      this.activityService.fundId.next(this.data.fundName.id);
    }
    if (this.isGlobal) {
      this.isGlobal = !this.data.isByDeal;
    }
    if (this.data.isByDeal) {
      this.filterForm.patchValue({ relatedTo: [this.convertDataToAE(this.data.company, 'COMPANY')] });
      this.activityService.activityFilter.next(this.filterForm.value);
    }

    this.getParameters();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe((entityId) => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });
  }

  initializeRuleFilter() {
    if (this.data.ruleRelated) {
      this.activityService.ruleId.next(this.data.ruleId);
      this.activityService.applyAccessRights.next(this.data.applyAccessRights);
    } else {
      this.activityService.ruleId.next(null);
      this.activityService.applyAccessRights.next(null);
    }
  }

  getParameters() {
    this.activityService.getActivityType().subscribe((res) => {
      this.activityTypes = res;
    });
  }

  resetFilter() {
    this.cleanForm();
    this.closeFilterSideBar();
    this.updateQTableFilter(this.filterForm.value);
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.reloadTable();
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
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.CONTACT_ACTIVITY)
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  getChronologicalActivities(param: string) {
    this.activityService.displayActivitiesParam = param;
    let page: number;
    page = !isNil(this.tableDirective.table)
      ? this.tableDirective.table.first / this.tableDirective.currentPage.pageSize + 1
      : 1;
    if (!isUndefined(this.tableDirective.table)) {
      this.tableDirective.table.first = 0;
    }
    this.tableDirective.getPage(this.tableDirective.initialPage).subscribe();
  }

  showChronologicalActivitiesButtons() {
    return this.displayActivitiesParam === 'all';
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  updateRow(activity: Activity) {
    let index = this.activities.findIndex((a) => {
      if (!isUndefined(a)) return a.id == activity.id;
    });
    this.activities[index] = activity;
  }

  addActivity() {
    this.edit();
  }

  edit(activity?) {
    if (this.data.isByDeal) {
      this.editDealActivity(activity);
    } else if (this.isFundRelated) {
      this.editFundActivity(activity);
    } else {
      this.editActivity(activity);
    }
  }

  async editActivity(activity?) {
    console.log('add/edit activity', activity);
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editActivity;
    let title: string;
    let data: any;
    data = { activity };
    if (activity != null) {
      const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = {
        ...data,
        isReadOnlyAccessRights: !this.isActivityEditable(activity),
        isEdit: true,
      };
    }
    if (!activity || activity?.permissionLevel > 1) {
      title = activity != null ? this.componentName.EDIT_ACTIVITY : this.componentName.ADD_ACTIVITY;
      this.windowService
        .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            // if (activity != null) {
            //   this.updateRow(res);
            // } else {
            //   this.activities.push(res);
            //   this.totalRecords++;
            // }
            this.reloadTable();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal(this.activitiesTranslation.WARNING_LIST);
    }
  }

  async editFundActivity(activity?) {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editActivity;
    let data = { ...this.data, activity, company: this.data.company, isDealActivity: false };
    if (activity != null) {
      const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = { ...data, isReadOnlyAccessRights: !this.isActivityEditable(activity) };
    }
    let title = activity != null ? this.componentName.EDIT_ACTIVITY : this.componentName.ADD_ACTIVITY;
    this.windowService
      .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe(async (res) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  async editDealActivity(activity?) {
    let title: string;
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editActivity;
    let data: any;
    data = {
      activity,
      company: this.data.company,
      isDealActivity: true,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };
    if (activity != null) {
      const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = { ...data, isReadOnlyAccessRights: !this.isActivityEditable(activity) };
    }
    if (!activity || activity?.permissionLevel > 1) {
      title = activity != null ? this.componentName.EDIT_ACTIVITY : this.componentName.ADD_ACTIVITY;
      this.windowService
        .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((dealActivityWindow) => {
          dealActivityWindow.onDataChange.subscribe((res) => {
            this.tableDirective.reloadTable();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal(this.activitiesTranslation.WARNING_LIST);
    }
  }

  removeActivity(activity: Activity) {
    if (this.hasPermission('removeActivity')) {
      this.confirmationDialogService
        .displayConfirmModal('Do you really want to delete this activity?')
        .subscribe(() => {
          this.activityService.removeActivity(activity.id).subscribe(() => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Activity had been removed successfully',
              'Success',
            );
            this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to remove activity');
    }
  }

  addCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        {
          category: {
            category: 'OTHER',
            value: 'Other',
          },
          isQuickAddOtherCompany: true,
        },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((companyWindow) => {
        companyWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
        });
      });
  }

  addContact() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addContact;
    this.windowService.openWindowDeprecated(
      ContactDetailsComponent,
      null,
      this.windowConfigService.createConfig(windowConf, this.componentName.NEW_CONTACT),
    );
  }

  editDblClickEventHandler(activity) {
    this.hasUpdateAccessOperation() ? this.edit(activity.entity) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  viewActivityHistory(activity?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: activity, entityName: EntityAuditEnum.ACTIVITY };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  convertDataToAE(data?, type?): AfricinvestEntity {
    let ae = new AfricinvestEntity();
    ae.id = data.id;
    ae.name = data.name;
    ae.subType = data.subType;
    ae.type = type;
    ae.category = data.category;
    return ae;
  }

  async showPanel(event, overlaypanel: OverlayPanel, activity) {
    const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
    activity.permissionLevel = permissionLevel;
    overlaypanel.toggle(event);
  }

  closeFilterSideBar() {
    this.displaySearch = false;
  }

  isActivityEditable(activity: Activity) {
    return activity.permissionLevel > 2;
  }

  isActivityDeletable(activity: Activity): boolean {
    return activity.permissionLevel === 4;
  }

  onExternalParticipantClick(contact: any) {
    this.entityComponentBuilderService.openContactWindowDetails(contact.id).then();
  }

  onRelatedToClick(entity: any) {
    let objectWithKeyType = getValueWithKeyEqual(entityBuilderTypeEnum, entity, 'type');
    if (objectWithKeyType) {
      let mappedEntity: EntityRelatedDto = {
        entityRelatedId: objectWithKeyType.id,
        entityRelatedType: objectWithKeyType.type,
      };
      this.entityComponentBuilderService.openEntityWindow(mappedEntity).then();
    }
  }

  onTypeClick(type: string) {
    this.displaySearch = true;
    this.clickableColumnsFormPickerService.patchFormList(this.activityTypes, type, 'type', 'value', this.filterForm);
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.filterForm.patchValue({
      ...savedForm.formPatcher,
      startDate: savedForm.formPatcher.startDate != null ? new Date(savedForm.formPatcher.startDate) : null,
      endDate: savedForm.formPatcher.endDate != null ? new Date(savedForm.formPatcher.endDate) : null,
    });
    this.updateSavedSearchInfoName(savedForm.name);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  onFilterClick() {
    this.updateQTableFilter(this.filterForm.value);
    this.updateFilterCounter();
    this.reloadTable();
    this.closeFilterSideBar();
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.updateQTableFilter(this.filterForm.value);
    this.reloadTable();
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private cleanForm() {
    this.filterForm.patchValue({
      type: [],
      startDate: null,
      endDate: null,
      relatedTo: [],
    });
  }

  private reloadTable() {
    this.tableDirective.reloadTable();
  }

  private updateQTableFilter(activityFilter: ActivityFilterDto) {
    this.activityService.activityFilter.next(activityFilter);
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.filterForm,
      this.formControlProperties,
    );
  }
}
