import { Component, ComponentFactoryResolver, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Activity, EntityAuditEnum, Investor, NotificationStatusEnum } from 'models-lib';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { ConfirmationService, MessageService } from 'primeng/api';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import { isNil, isUndefined } from 'lodash';
import { DomSanitizer } from '@angular/platform-browser';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { ADD_ACTIVITY_CONFIG } from '../../crm-activity.config';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService } from 'utils-lib';
import { TableOperationsConfig } from '../../../utils/models/table-operation-config';
import { noop } from 'rxjs';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { AuditsService } from '../../../utils/services/audits.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-investor-activities',
  templateUrl: './investor-activities.component.html',
  styleUrls: ['./investor-activities.component.css'],
})
export class InvestorActivitiesComponent extends AuditComponent implements OnInit {
  @ViewChild('dt', { static: false }) table: Table;

  id: number;
  data: any;
  limit: number = 20;
  itemPerPage: number;
  investor: Investor;
  activitiesList: Activity[] = [];
  totalRecords: number;
  // criteria: any[] = [{ label: 'All Activities', value: 'all' }, { label: 'FR Activities', value: 'fr' }];
  selectedCriteria: any = { label: 'All Activities', value: 'all' };
  cols: any[];

  activityId: number;
  displayRemove: boolean = false;
  activityComponent: AddActivityComponent;
  currentCriteria: string;
  filterWord: string;
  filterFields: any[] = [
    'activity.introducedDate',
    'externalParticipantsNames',
    'internalParticipantsNames',
    'relatedToNames',
    'activity.introducer.name',
    'activity.type.value',
    'activity.subject',
    'activity.notes',
  ];
  hasUpdateAccess: boolean = true;
  activitiesTranslation: any;

  constructor(
    private activityService: ActivityService,
    private sanitizer: DomSanitizer,
    private confirmationService: ConfirmationService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private filterService: FilterService,
    private auditService: AuditsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
  ) {
    super(sharedAuditService);
    this.currentCriteria = 'all';
    this.itemPerPage = 10;
    this.cols = [
      { header: 'Creation Date', width: '100px' },
      { header: 'External Participants', width: '135px' },
      { header: 'Internal Participants', width: '135px' },
      { header: 'Related To' },
      { header: 'Created By' },
      { header: 'Type', width: '80px' },
      { header: 'Subject' },
      { header: 'Notes' },
    ];
  }

  ngOnInit() {
    this.translateService.get('ACTIVITIES').subscribe((res) => {
      this.activitiesTranslation = res;
    });
    console.log(this.data);
    this.getActivitiesByInvestorId('all');
  }
  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  getActivitiesByInvestorId(criteria: string) {
    let page: number;
    page = !isNil(this.table) ? this.table.first / this.itemPerPage + 1 : 1;
    this.totalRecords = 0;
    this.currentCriteria = criteria;
    if (criteria == 'all') {
      this.activitiesList = [];
      if (this.data.readOnly) {
        this.auditService.getEntityActivitiesAtSpecificRevision(this.data.id, this.data.revisionId).subscribe((res) => {
          this.totalRecords = res.length;
          let config = new TableOperationsConfig((page - 1) * this.itemPerPage, res, this.activitiesList);
          this.activitiesList = [...config.updateTable()];
          this.table.first = page * this.itemPerPage;
        });
      } else {
        this.activityService.getActivitiesByInvestorId(this.id).subscribe((res) => {
          this.totalRecords = res.results.length;
          let config = new TableOperationsConfig((page - 1) * this.itemPerPage, res.results, this.activitiesList);
          this.activitiesList = [...config.updateTable()];
          this.table.first = page * this.itemPerPage;
        });
      }
    }
    if (criteria == 'fr') {
      this.activitiesList = [];
      this.activityService.getFRActivitiesByInvestorId(this.id).subscribe((res) => {
        let config = new TableOperationsConfig((page - 1) * this.itemPerPage, res.results, this.activitiesList);
        this.activitiesList = [...config.updateTable()];
        this.table.first = page * this.itemPerPage;
        /* res.results.map(a => {
          let activity: DisplayActivity = new DisplayActivity();
          activity.convertToDisplayActivity(a);
          this.activitiesList.push(activity);
        });
        this.totalRecords = res.count; */
      });
    }
  }
  updateRow(activity: Activity) {
    /*  let act: DisplayActivity = new DisplayActivity();
    act.convertToDisplayActivity(activity); */
    let index = this.activitiesList.findIndex((a) => {
      if (!isUndefined(a)) return a.id == activity.id;
    });
    this.activitiesList[index] = activity;
  }

  addActivity() {
    this.editActivity();
  }

  async editActivity(activity?: Activity) {
    let title: string;
    let data: any;

    data = { activity, investor: this.investor, ...this.data };
    if (activity != null) {
      const permissionLevel: any = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = { ...data, isReadOnlyAccessRights: !this.isActivityEditable(activity) };
      title = 'Edit activity';
    } else {
      title = 'Add activity';
    }
    if (!activity || activity?.permissionLevel > 1) {
      this.windowService
        .openWindowDeprecated(
          AddActivityComponent,
          data,
          this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, title),
        )
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            if (activity != null) {
              this.updateRow(res);
            } else {
              this.currentCriteria = 'all';
              /*             this.activitiesList.push(res);
              this.totalRecords++; */
              this.getActivitiesByInvestorId(this.currentCriteria);
            }
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal(this.activitiesTranslation.WARNING_LIST);
    }
  }

  async removeActivity(activityId: number) {
    if (this.hasPermission('removeActivity')) {
      const permissionLevel: any = await this.activityService.getActivityPermissionLevel(activityId).toPromise();
      if (permissionLevel == 4) {
        this.confirmationDialogService
          .displayConfirmModal('Do you really want to delete this activity?')
          .subscribe(() => {
            this.activityService.removeActivity(activityId).subscribe(() => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Activity had been removed successfully',
                'Success',
              );
              this.activitiesList = [];
              this.getActivitiesByInvestorId(this.currentCriteria);
            });
          });
      } else {
        this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to remove activity');
      }
    } else {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to remove activity');
    }
  }

  getPage(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.activitiesList;
      this.table.totalRecords = this.totalRecords;
    }
    let page: number;
    page = event.first / this.itemPerPage + 1;
    let index: number = event.first;

    if (this.activitiesList[index] == undefined) {
      this.activityService.getActivitiesByInvestorId(this.id, this.itemPerPage, page).subscribe((res) => {
        let data = res['results'];
        this.setPage(data, index);
      });
    }
  }

  setPage(data: any, index: number) {
    data.map((entry) => {
      /* let a: DisplayActivity = new DisplayActivity();
      a.convertToDisplayActivity(entry); */
      this.activitiesList[index] = entry;
      index++;
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateActivities: Activity[] = this.table.first != 0 ? this.activitiesList.slice(0, this.table.first) : [];
      let page: Activity[] = this.activitiesList.slice(this.table.first, this.table.first + this.itemPerPage);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateActivities.push(entry);
      });
      this.table.value = duplicateActivities;
      this.table.totalRecords = this.totalRecords;
    } else {
      this.table.value = this.activitiesList;
      this.table.totalRecords = this.totalRecords;
    }
  }

  editDblClickEventHandler(activity) {
    this.hasUpdateAccessOperation() ? this.editActivity(activity) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  viewActivityHistory(activity?) {
    const title = 'Revisions';
    const data = { entity: activity, entityName: EntityAuditEnum.ACTIVITY };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }
  isActivityViewable(activity: Activity) {
    return activity.permissionLevel > 1;
  }

  isActivityEditable(activity: Activity) {
    return activity.permissionLevel > 2;
  }

}
