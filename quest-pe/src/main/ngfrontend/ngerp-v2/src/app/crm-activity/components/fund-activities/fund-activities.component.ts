import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Activity, EntityAuditEnum, Fund, FundName, Investor, NotificationStatusEnum, PageQuery } from 'models-lib';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { ConfirmationService, MessageService } from 'primeng/api';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import { isNil, isUndefined } from 'lodash';
import { DomSanitizer } from '@angular/platform-browser';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { ConfirmationDialogService, INTRO_CONFIG_CONTACT, WindowConfigService, WindowService } from 'window-lib';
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
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { ActivitiesWindowComponent } from '../activities-window/activities-window.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-fund-activities',
  templateUrl: './fund-activities.component.html',
  styleUrls: ['./fund-activities.component.css'],
})
export class FundActivitiesComponent extends AuditComponent implements OnInit {
  @ViewChild('Activities', { read: ViewContainerRef, static: true }) activitiesContainer: ViewContainerRef;
  hasUpdateAccess: boolean = true;
  fund: FundName;
  componentName: any;
  activitiesComponent: ActivitiesWindowComponent;

  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private windowService: WindowService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    public featureToggleService: FeatureToggleService,
    private moduleLoadService: ModuleLoadService,
    private translateService: TranslateService,
  ) {
    super(sharedAuditService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  async ngOnInit() {
    await this.insertActivitiesComponent();
  }

  async insertActivitiesComponent() {
    await this.moduleLoadService.loadModule(ActivitiesWindowComponent).then(() => {
      this.activitiesContainer.clear();
      const activitiesFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivitiesWindowComponent);
      const activitiesComponent = activitiesFactory.create(this.activitiesContainer.parentInjector);
      activitiesComponent.instance.data = { ...this.data, fundName: this.fund, defaultType: 'fund meeting' };
      activitiesComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      activitiesComponent.instance.isGlobal = false;
      activitiesComponent.instance.isFundRelated = true;
      this.activitiesComponent = activitiesComponent.instance;
      this.activitiesContainer.insert(activitiesComponent.hostView);
    });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
}
