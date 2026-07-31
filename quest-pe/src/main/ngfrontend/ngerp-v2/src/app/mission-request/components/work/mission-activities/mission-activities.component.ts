import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { EventService } from 'src/app/crm-activity/services/event.service';
import { ActivityDetailsComponent } from 'src/app/crm-contact/components/activity-details/activity-details.component';
import { Mission } from 'src/app/mission-request/models/Mission';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-mission-activities',
  templateUrl: './mission-activities.component.html',
  styleUrls: ['./mission-activities.component.css'],
})
export class MissionActivitiesComponent implements OnInit {
  @ViewChild('ActivitiesContainer', { read: ViewContainerRef }) activitiesContainer: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();
  data: any;
  mission: Mission;
  validation: any;
  constructor(
    private missionService: MissionService,
    private moduleLoadService?: ModuleLoadService,
    private activityService?: ActivityService,
    private eventService?: EventService,
    private windowConfigService?: WindowConfigService,
    sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
    private windowService?: WindowService,
    private translateService?: TranslateService,
  ) {}

  ngOnInit(): void {
    this.moduleLoadService.loadModule(ActivityDetailsComponent).then(() => {
      const activitiesListFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityDetailsComponent);
      const activitiesListComponent = activitiesListFactory.create(this.activitiesContainer.parentInjector);
      activitiesListComponent.instance.data = { ...this.data };
      activitiesListComponent.instance.missionRelated = true;
      this.activitiesContainer.insert(activitiesListComponent.hostView);
    });
  }
}
