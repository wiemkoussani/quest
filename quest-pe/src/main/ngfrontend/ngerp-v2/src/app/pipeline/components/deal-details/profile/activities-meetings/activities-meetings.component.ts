import {
  Component,
  OnInit,
  Input,
  ViewContainerRef,
  ViewChild,
  ComponentFactoryResolver,
  ChangeDetectorRef,
  QueryList,
  ViewChildren,
  DoCheck,
  AfterViewInit,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { GovernanceMeetingsComponent } from './governance-meetings/governance-meetings.component';
import { ActionsStepsListComponent } from '../../../../../actions-steps/components/actions-steps-list/actions-steps-list.component';
import { ActivitiesWindowComponent } from 'src/app/crm-activity/components/activities-window/activities-window.component';
import { ModuleLoadService } from '../../../../../utils/services/module-load.service';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { ActivitiesMeetingsService } from 'src/app/pipeline/services/activities-meetings.service';
import { MeetingCategory } from 'src/app/pipeline/models/meeting-category';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { PermissionService } from 'src/app/utils/services/permission.service';

enum SECTION {
  GOVERNANCE_MEETING = 'Gov_Meeting',
  ACTION = 'Action',
  ACTIVITY = 'Activity',
}

@Component({
  selector: 'app-activities-meetings',
  templateUrl: './activities-meetings.component.html',
  styleUrls: ['./activities-meetings.component.css'],
})
export class ActivitiesMeetingsComponent extends AuditComponent implements OnInit, DoCheck, AfterViewInit {
  @ViewChildren('GovernanceMeetings', { read: ViewContainerRef })
  governanceMeetingsContainer: QueryList<ViewContainerRef>;
  // @ViewChild('GovernanceMeetings', { read: ViewContainerRef }) governanceMeetingsContainer: ViewContainerRef;
  @ViewChild('Actions', { read: ViewContainerRef, static: true }) actionsContainer: ViewContainerRef;
  @ViewChild('Activities', { read: ViewContainerRef, static: true }) activitiesContainer: ViewContainerRef;

  meetingCategories: MeetingCategory[] = [];
  governanceMeetingComponent: GovernanceMeetingsComponent[] = [];
  actionsComponent: ActionsStepsListComponent;
  activitiesComponent: ActivitiesWindowComponent;
  meetingSectionsInjected: boolean = false;
  hasUpdateAccess: boolean = true;

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private componentFactoryResolver: ComponentFactoryResolver,
    private changeDetectorRef: ChangeDetectorRef,
    private moduleLoadService: ModuleLoadService,
    private activitiesMeetingService: ActivitiesMeetingsService,
    private permissionService: PermissionService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    console.log(this.data);
    this.displayDynamicMeetingComponents();
    await this.insertActionsComponent();
    await this.insertActivitiesComponent();
  }

  ngAfterViewInit(): void {
    this.governanceMeetingsContainer.changes.subscribe((containers) => {
      containers.toArray().forEach((container, index) => {
        this.insertGovernanceMeetingsComponent(container, this.meetingCategories[index]);
      });
    });
  }
  ngDoCheck(): void {
    // console.log('ngDoCheck = ', this.meetingCategories);
    // (!isNil(this.meetingCategories) && !this.meetingSectionsInjected) ? this.insertGovernanceMeetingsComponent() : noop();
  }

  displayDynamicMeetingComponents() {
    this.activitiesMeetingService.getMeetingCategories().subscribe((res) => {
      res.map((meeting) => {
        console.log(this.data.operationOrigin);
        console.log('meeting==>', meeting);
        if (this.data.operationOrigin == 'portfolio' && (meeting.inPortfolio || meeting.exited)) {
          this.meetingCategories.push(meeting);
        } else if (this.data.operationOrigin == 'pipeline' && meeting.identified) {
          this.meetingCategories.push(meeting);
        }
      });
      //this.meetingCategories = [...res];
    });
  }

  insertGovernanceMeetingsComponent(container, category: MeetingCategory) {
    const governanceMeetingsFactory =
      this.componentFactoryResolver.resolveComponentFactory(GovernanceMeetingsComponent);
    const governanceMeetingsComponent = governanceMeetingsFactory.create(container.parentInjector);
    // let governanceMeetingsComponent: any = this.governanceMeetingsContainer.toArray()[0].createComponent(governanceMeetingsFactory);
    let data: any = {
      dealId: this.data.deal != null ? this.data.deal.id : null,
      companyId: this.data.company != null ? this.data.company.id : null,
      category,
      readOnly: this.data.readOnly,
      revisionId: this.data.revisionId,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      relatedToEntity: this.data?.relatedToEntity,
      documentSource: this.data?.documentSource,
    };
    governanceMeetingsComponent.instance.data = data;
    this.governanceMeetingComponent[this.meetingCategories.indexOf(category)] = governanceMeetingsComponent.instance;
    container.insert(governanceMeetingsComponent.hostView);
  }

  async insertActionsComponent() {
    await this.moduleLoadService.loadModule(ActionsStepsListComponent).then(() => {
      const actionsFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActionsStepsListComponent);
      const actionsComponent = actionsFactory.create(this.actionsContainer.parentInjector);
      let data: any = {
        ...this.data,
        dealId: this.data.deal != null ? this.data.deal.id : null,
        companyId: this.data.company != null ? this.data.company.id : null,
        isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      };
      actionsComponent.instance.data = data;
      actionsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.actionsComponent = actionsComponent.instance;
      this.actionsContainer.insert(actionsComponent.hostView);
    });
  }

  async insertActivitiesComponent() {
    await this.moduleLoadService.loadModule(ActivitiesWindowComponent).then(() => {
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivitiesWindowComponent);
      const activitiesComponent = activitiesFactory.create(this.actionsContainer.parentInjector);
      let data: any = {
        ...this.data,
        company: !isNil(this.data.deal) ? this.data.deal.company : this.data.company,
        isByDeal: true,
        isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      };
      activitiesComponent.instance.data = data;
      activitiesComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      this.activitiesComponent = activitiesComponent.instance;
      this.activitiesContainer.insert(activitiesComponent.hostView);
    });
  }

  add(section: string, index?: number) {
    section == SECTION.GOVERNANCE_MEETING ? this.governanceMeetingComponent[index].addMeeting() : noop();
    section == SECTION.ACTION ? this.actionsComponent.addAction() : noop();
    section == SECTION.ACTIVITY ? this.activitiesComponent.addActivity() : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }
}
