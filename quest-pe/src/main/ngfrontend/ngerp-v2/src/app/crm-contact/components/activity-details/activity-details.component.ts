import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ContactActivitesComponent } from '../../../crm-activity/components/contact-activites/contact-activites.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { Contact } from 'models-lib';
import { ActivityService } from '../../../crm-activity/services/activity.service';
import * as Highcharts from 'highcharts';
import moment from 'moment';
import { EventService } from 'src/app/crm-activity/services/event.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AddActivityComponent } from '../../../crm-activity/components/add-activity/add-activity.component';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';
import { WindowService, WindowConfigService, INTRO_CONFIG_INVESTOR, INTRO_CONFIG_CONTACT } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { ContactConverter } from '../../converter/contact-converter';
import { Mission } from 'src/app/mission-request/models/Mission';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { INVESTOR_DETAILS_CONFIG } from '../../../investors/investors.config';
import { isNil } from 'lodash';
import { PermissionService } from 'src/app/utils/services/permission.service';

@Component({
  selector: 'app-activity-details',
  templateUrl: './activity-details.component.html',
  styleUrls: ['./activity-details.component.css'],
})
export class ActivityDetailsComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('activityModule', { read: ViewContainerRef, static: true }) activityModuleContainerRef: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  @Input() validation: any;
  activitiesColumns: any[] = [];
  activitiesComponent: ContactActivitesComponent;
  data: any;
  missionRelated: boolean = false;
  mission: Mission;
  contact: Contact;
  labels: any[] = [];
  setOfLabels: any[] = [];
  datasets = [];
  updateFlag = false;
  selectedFilter: any = { name: 'All', code: 'ALL' };
  filters = [
    { name: 'All', code: 'ALL' },
    { name: 'Last Month', code: 'LM' },
    { name: 'Last Year', code: 'LY' },
  ];
  xAxisLabels: any[] = [];
  display: boolean;
  highcharts = Highcharts;

  chartMonths: any = [];
  chartData: any = [];
  chartOptions: any;

  totalActivities: number;
  timeSinceLastInteraction: string;
  labels_all: any[] = [];
  setOfLabels_all = [
    {
      month: '',
      year: '',
    },
  ];
  mostUsedActivity: string = '';
  mostUsedActivityByMission: string = '';

  idCurrentUser: number;
  allowEdit: boolean = false;
  activitiesCount: number[] = [];
  contactOwner = '';
  monthMap: Map<number, string> = new Map<number, string>();
  contactConverter: ContactConverter;
  constructor(
    private permissionService: PermissionService,
    private moduleLoadService?: ModuleLoadService,
    private activityService?: ActivityService,
    private eventService?: EventService,
    private windowConfigService?: WindowConfigService,
    sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
    private windowService?: WindowService,
    private notificationService?: NotificationService,
    private translateService?: TranslateService,
  ) {
    super(sharedService);
    this.contactConverter = new ContactConverter();
  }

  async ngOnInit() {
    let user = { ...this.notificationService.user };
    this.idCurrentUser = user.id;
    if (this.data.validator != null) {
      this.idCurrentUser == this.data.validator?.id ? (this.allowEdit = true) : (this.allowEdit = false);
    }
    if (this.missionRelated) {
      this.getMostUsedTypeByMission();
    } else {
      this.getMostUsedType();
    }
    await this.loadActivities();
    this.initiazeMonthMap();
  }

  initiazeMonthMap() {
    this.monthMap.set(0, 'Jan');
    this.monthMap.set(1, 'Feb');
    this.monthMap.set(2, 'Mar');
    this.monthMap.set(3, 'Apr');
    this.monthMap.set(4, 'May');
    this.monthMap.set(5, 'Jun');
    this.monthMap.set(6, 'Jul');
    this.monthMap.set(7, 'Aug');
    this.monthMap.set(8, 'Sep');
    this.monthMap.set(9, 'Oct');
    this.monthMap.set(10, 'Nov');
    this.monthMap.set(11, 'Dec');
  }

  async initializeChart() {
    await this.activityService
      .getActivityTypes()
      .toPromise()
      .then(async (res) => {
        this.chartData = [];
        res.forEach((element) => {
          this.chartData.push({ name: element, data: [] });
        });
        this.display = true;
      });
  }

  async loadActivities() {
    await this.initializeChart();
    if (this.missionRelated) {
      this.mission = this.data;
      this.activityService.getActivitiesOfMission(this.mission.id).subscribe(async (res) => {
        this.mission.activities = res;
        this.chartMonths = [];
        res.forEach((element) => {
          let month: string = `${this.monthMap.get(new Date(element.introducedDate).getMonth())} ${new Date(
            element.introducedDate,
          ).getFullYear()}`;
          if (!this.chartMonths.find((el) => el == month)) this.chartMonths.push(month);
        });
        if (this.activitiesColumns.length == 0) {
          this.setActivityColumns();
          await this.insertActivityModule();
        }
        this.chartData.forEach((el) => {
          let initData = new Array(this.chartMonths.length).fill(0);
          el.data = initData;
        });
        res.forEach((elt) => {
          for (let i: number = 0; i < this.chartMonths.length; i++) {
            if (
              this.chartMonths[i] ==
              `${this.monthMap.get(new Date(elt.introducedDate).getMonth())} ${new Date(
                elt.introducedDate,
              ).getFullYear()}`
            ) {
              let element = this.chartData.find((el) => el.name == elt.type.value);
              if (element != null) {
                element.data[i] += 1;
              }
            }
          }
        });
        this.chartOptions = {
          chart: {
            type: 'column',
          },
          title: {
            text: 'Activities by month',
          },
          subtitle: {
            text: '',
          },
          xAxis: {
            categories: this.chartMonths,
            crosshair: true,
          },
          yAxis: {
            min: 0,
            title: {
              text: 'number',
            },
            allowDecimals: false,
          },
          tooltip: {
            headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
            pointFormat:
              '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
              '<td style="padding:0"><b>{point.y:.1f}</b></td></tr>',
            footerFormat: '</table>',
            shared: true,
            useHTML: true,
          },
          plotOptions: {
            column: {
              pointPadding: 0.2,
              borderWidth: 0,
            },
          },
          series: this.chartData,
        };
        this.totalActivities = res.length;
        if (res.length == 0) {
          this.display = false;
          this.timeSinceLastInteraction = '';
        } else {
          await this.activityService
            .getlastActivityDateByMission(this.mission.id)
            .toPromise()
            .then((date) => {
              let diff = moment(new Date()).diff(date, 'days');
              if (date == 0) this.timeSinceLastInteraction = '0';
              else {
                if (diff == 1) this.timeSinceLastInteraction = `${diff} day `;
                else if (diff == 0) this.timeSinceLastInteraction = 'Today';
                else this.timeSinceLastInteraction = `${diff} days ago`;
              }
            });
        }
        if (res.length == 0) {
          this.display = false;
          this.timeSinceLastInteraction = '';
        }
      });
    } else {
      this.contact = this.data;
      if (this.contact.contactOwner != undefined && this.contactOwner == '') {
        if (this.contact.contactOwner.length > 0) {
          this.contactOwner = this.contact.contactOwner[0].name;
          for (let index = 1; index < this.contact.contactOwner.length; index++) {
            this.contactOwner += `, ${this.contact.contactOwner[index].name}`;
          }
        }
      }

      this.activityService.getActivitiesOfParticipant(this.contact.id).subscribe(async (res) => {
        this.contact.activities = res;
        this.chartMonths = [];
        res.forEach((element) => {
          let month: string = `${this.monthMap.get(new Date(element.introducedDate).getMonth())} ${new Date(
            element.introducedDate,
          ).getFullYear()}`;
          if (!this.chartMonths.find((el) => el == month)) this.chartMonths.push(month);
        });
        this.chartData.forEach((el) => {
          el.data = new Array(this.chartMonths.length).fill(0);
        });
        res.forEach((elt) => {
          for (let i: number = 0; i < this.chartMonths.length; i++) {
            if (
              this.chartMonths[i] ==
              `${this.monthMap.get(new Date(elt.introducedDate).getMonth())} ${new Date(
                elt.introducedDate,
              ).getFullYear()}`
            ) {
              let element = this.chartData.find((el) => el.name == elt.type.value);
              if (element != null) {
                element.data[i] += 1;
              }
            }
          }
        });
        this.chartOptions = {
          chart: {
            type: 'column',
          },
          title: {
            text: 'Activities by month',
          },
          subtitle: {
            text: '',
          },
          xAxis: {
            categories: this.chartMonths,
            crosshair: true,
          },
          yAxis: {
            min: 0,
            title: {
              text: 'number',
            },
            allowDecimals: false,
          },
          tooltip: {
            headerFormat: '<span style="font-size:10px">{point.key}</span><table>',
            pointFormat:
              '<tr><td style="color:{series.color};padding:0">{series.name}: </td>' +
              '<td style="padding:0"><b>{point.y:.1f}</b></td></tr>',
            footerFormat: '</table>',
            shared: true,
            useHTML: true,
          },
          plotOptions: {
            column: {
              pointPadding: 0.2,
              borderWidth: 0,
            },
          },
          series: this.chartData,
        };
        this.totalActivities = res.length;
        if (res.length == 0) {
          this.display = false;
          this.timeSinceLastInteraction = '';
        } else {
          await this.getLastActivityDate()
            .toPromise()
            .then((date) => {
              let diff = moment(new Date()).diff(date, 'days');
              if (date == 0) this.timeSinceLastInteraction = '0';
              else {
                if (diff == 1) this.timeSinceLastInteraction = `${diff} day `;
                else if (diff == 0) this.timeSinceLastInteraction = 'Today';
                else this.timeSinceLastInteraction = `${diff} days ago`;
              }
            });
        }
        if (this.activitiesColumns.length == 0) {
          this.setActivityColumns();
          await this.insertActivityModule();
        }
      });
    }
  }

  getLastActivityDate() {
    if (!isNil(this.data.revisionId))
      return this.activityService.getlastActivityDateAtSpecificRevision(this.contact.id, this.data.revisionId);
    return this.activityService.getlastActivityDate(this.contact.id);
  }
  getMostUsedType() {
    this.activityService.getMostUsedType(this.data.id).subscribe((res) => {
      this.mostUsedActivity = res.result;
    });
  }
  getMostUsedTypeByMission() {
    this.activityService.getMostUsedTypeByMission(this.data.id).subscribe((res) => {
      this.mostUsedActivity = res.result;
    });
  }

  setActivityColumns() {
    this.activitiesColumns = [
      { field: 'Date', header: 'Date', width: '80px' },
      { field: 'InternalParticipant', header: 'Internal Participants', width: '135px' },
      { field: 'ExternalParticipants', header: 'External participants', width: '135px' },
      { field: 'RelatedTo', header: 'Related to' },
      { field: 'Type', header: 'Type', width: '80px' },
      { field: 'Subject', header: 'Subject' },
      { field: 'Notes', header: 'Notes' },
    ];
  }

  addActivity() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addActivity;
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.ADD_ACTIVITY;
    });
    if (this.missionRelated) {
      let data = { ...this.data, mission: this.mission };
      this.windowService
        .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            this.activitiesComponent.activities.push(res);
            this.loadActivities();
          });
        });
    } else {
      let data = {
        mission: this.mission,
        contact: this.contactConverter.toContactName(this.contact),
        isContactActivity: true,
        relatedToEntity: this.data?.relatedToEntity,
        documentSource: this.data.documentSource,
      };
      this.windowService
        .openWindowDeprecated(AddActivityComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          editWindow.onDataChange.subscribe((res) => {
            this.activitiesComponent.activities.push(res);
            this.loadActivities();
          });
        });
    }
  }

  async insertActivityModule() {
    if (this.missionRelated) {
      await this.moduleLoadService.loadModule(ContactActivitesComponent).then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(ContactActivitesComponent);
        const component = factory.create(this.activityModuleContainerRef.parentInjector);
        if (this.mission.activities) {
          component.instance.activities = this.mission.activities;
        } else {
          component.instance.activities = [];
        }
        component.instance.missionRelated = true;
        component.instance.mission = this.data;
        component.instance.data = { ...this.data };
        this.activitiesComponent = component.instance;
        this.activityModuleContainerRef.insert(component.hostView);
        this.eventService.onUpdateData.subscribe(() => {
          this.loadActivities();
        });
      });
    } else {
      await this.moduleLoadService.loadModule(ContactActivitesComponent).then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(ContactActivitesComponent);
        const component = factory.create(this.activityModuleContainerRef.parentInjector);
        if (this.contact.activities) {
          component.instance.activities = this.contact.activities;
        } else {
          component.instance.activities = [];
        }
        component.instance.contact = this.data;
        component.instance.data = { ...this.data };
        this.activitiesComponent = component.instance;
        this.activityModuleContainerRef.insert(component.hostView);
        this.eventService.onUpdateData.subscribe(() => {
          this.initializeChart();
          this.loadActivities();
        });
      });
    }
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
