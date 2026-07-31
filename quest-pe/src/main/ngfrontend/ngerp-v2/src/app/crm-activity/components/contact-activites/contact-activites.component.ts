import { Component, ElementRef, OnInit, Renderer2, ViewChild } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { AddActivityComponent } from '../add-activity/add-activity.component';
import { Table } from 'primeng/table';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUNDRAISING,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ContactConverter } from '../../../crm-contact/converter/contact-converter';
import { OverlayPanel } from 'primeng/overlaypanel';
import { isNil, isUndefined } from 'lodash';
import { ADD_ACTIVITY_CONFIG } from '../../crm-activity.config';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import { ActivityService } from '../../services/activity.service';
import { EventService } from '../../services/event.service';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, FilterService } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { Activity, Contact, EntityAuditEnum, TableFilterConfig } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { Mission } from 'src/app/mission-request/models/Mission';
import { MissionConverter } from 'src/app/mission-request/converter/mission-conveter';
import { NotificationService } from 'src/app/utils/services/notification.service';

@Component({
  selector: 'app-contact-activites',
  templateUrl: './contact-activites.component.html',
  styleUrls: ['./contact-activites.component.css'],
})
export class ContactActivitesComponent extends AuditComponent implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  activities: Activity[];
  contact: Contact;
  mission: Mission;
  missionRelated: boolean = false;
  contactConverter: ContactConverter;
  missionConverter: MissionConverter;
  cols: any[];
  data: any;
  activityComponent: AddActivityComponent;
  list: any[];
  letterColors: any;
  filterWord: string;

  idCurrentUser: number;
  allowEdit: boolean = false;
  filterFields: any[] = [
    'introducedDate',
    'externalParticipants-name',
    'internalParticipants-name',
    'relatedToGrid',
    'type.value',
    'subject',
    'notes',
  ];
  destroyed$: Subject<{}> = new Subject();
  removedActivites: Subject<{}> = new Subject();
  filterConfig: TableFilterConfig = new TableFilterConfig();
  activitiesTranslation: any;

  constructor(
    renderer: Renderer2,
    elementRef: ElementRef,
    private sanitizer: DomSanitizer,
    private windowService: WindowService,
    private permissionService: PermissionService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    public globalDeleteService: GlobalDeleteService,
    public activityService: ActivityService,
    private eventService: EventService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {
    super(sharedService);
    this.contactConverter = new ContactConverter();
    this.missionConverter = new MissionConverter();
    this.activities = [];
  }

  ngOnInit() {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
    console.log('Activity Component');
    this.setColumns();
    this.setColors();
    this.initFilter();
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe((entityId) => {
        let index = this.activities.findIndex((a) => a.id == entityId);
        this.activities.splice(index, 1);
        this.eventService.onUpdateData.next('update');
        console.log('#####', this.activities);
      });
  }

  initFilter() {
    this.filterConfig.setConfig(
      this.table,
      this.activities,
      this.cols.map((col) => col.field),
    );
  }

  setColors() {
    this.letterColors = {
      A: '#dda905',
      B: '#ff6633',
      C: '#3399cc',
      D: '#43c184',
      E: '#E85C2F',
      F: '#FFC1C1',
      G: '#BD1D33',
      H: '#006865',
      I: '#35ACA5',
      J: '#0707B1',
      K: '#979296',
      L: '#E82F80',
      M: '#36802D',
      N: '#839',
      O: '#FFA891',
      P: '#91298A',
      Q: '#A86887',
      R: '#E47127',
      S: '#B1075F',
      T: '#35AC',
      U: '#655',
      V: '#D57946',
      W: '#E5B900',
      X: '#E82F80',
      Y: '#912',
      Z: '#9D6AE4',
    };
  }

  getColor(name) {
    var color = '';
    if (!isUndefined(name)) {
      color = this.letterColors[name[0].toUpperCase()];
      const style = `background : ${color}`;
      return this.sanitizer.bypassSecurityTrustStyle(style);
    }
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  setColumns() {
    this.cols = [
      { field: 'Date', header: 'Date' },
      { field: 'ExternalParticipants', header: 'External participants', width: '135px' },
      { field: 'InternalParticipant', header: 'Internal Participants', width: '135px' },
      { field: 'RelatedTo', header: 'Related to' },
      { field: 'Type', header: 'Type' },
      { field: 'Subject', header: 'Subject' },
      { field: 'Notes', header: 'Notes' },
    ];
  }

  updateRow(activity: any) {
    let index = this.activities.findIndex((a) => a.id == activity.id);
    this.activities[index] = activity;
  }

  showList(event, overlaypanel: OverlayPanel, entry: any[]) {
    this.list = [];
    this.list = [...entry];
    overlaypanel.toggle(event);
  }

  addActivity() {
    this.editActivity();
  }

  async editActivity(activity?) {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addActivity;
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = activity != null ? translation.EDIT_ACTIVITY : translation.ADD_ACTIVITY;
    });
    this.translateService.get('ACTIVITIES').subscribe((res) => {
      this.activitiesTranslation = res;
    });
    let data: any;
    if (this.missionRelated) {
      data = {
        activity,
        mission: this.missionConverter.toMissionLabel(this.mission),
        isMissionActivity: true,
      };
      console.log(data.mission);
    } else
      data = {
        activity,
        contact: this.contactConverter.toContactName(this.contact),
        isContactActivity: true,
      };
    if (activity != null) {
      const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
      activity.permissionLevel = permissionLevel;
      data = {
        ...data,
        isReadOnlyAccessRights: !this.isActivityEditable(activity),
        relatedToEntity: this.data?.relatedToEntity,
        documentSource: this.data?.documentSource,
      };
    }
    if (!activity || activity?.permissionLevel > 1) {
      this.windowService
        .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            if (activity == null) {
              this.activities.push(res);
            } else {
              this.updateRow(res);
            }
          });
        });
    } else {
      this.confirmationDialogService.displayAlertModal(this.activitiesTranslation.WARNING_LIST);
    }
  }

  viewHistory(activity?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Revisions';
    const data = { entity: activity, entityName: EntityAuditEnum.ACTIVITY };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateActivities: Activity[] = this.table.first != 0 ? this.activities.slice(0, this.table.first) : [];
      let page: Activity[] = this.activities.slice(this.table.first, this.table.first + 5);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateActivities.push(entry);
      });
      this.table.value = duplicateActivities;
      this.table.totalRecords = this.activities.length;
    } else {
      this.table.value = this.activities;
      this.table.totalRecords = this.activities.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.activities;
      this.table.totalRecords = this.activities.length;
    }
  }

  deleteActivity(id) {}

  isActivityViewable(activity: Activity) {
    return activity.permissionLevel > 1;
  }

  isActivityEditable(activity: Activity) {
    return activity.permissionLevel > 2;
  }

  isActivityDeletable(activity: Activity): boolean {
    return activity.permissionLevel === 4;
  }

  async showPanel(event, overlaypanel: OverlayPanel, activity) {
    const permissionLevel = await this.activityService.getActivityPermissionLevel(activity.id).toPromise();
    activity.permissionLevel = permissionLevel;
    overlaypanel.toggle(event);
  }
}
