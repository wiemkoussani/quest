import { Component, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { UserService } from '../../../utils/services/user.service';
import { WindowConfig, WindowConfigService, WindowService } from 'window-lib';
import { TasksListComponent } from 'src/app/task/components/tasks-list/tasks-list.component';
import { TASKS_HISTORY_CONFIG, TASKS_LIST_CONFIG, TEMPLATE_METRICS_LIST_CONFIG } from '../../../task/tasks-config';
import { TasksHistoryComponent } from '../../../task/components/tasks-history/tasks-history.component';
import { TaskValidationComponent } from '../../../task/components/task-validation/task-validation.component';
import { ParameterStorageService } from '../../../utils/services/parameter-storage.service';
import { CompaniesListComponent } from '../../../company/components/companies-list/companies-list.component';
import { LARGE, NotificationsListComponent } from 'utils-lib';
import { DealsListComponent } from '../../../deal/components/deals-list/deals-list.component';
import { PushNotificationService } from '../../../utils/services/push-notification.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationService } from '../../../utils/services/notification.service';
import { CustomAboutCompanyComponent } from '../../../company/components/custom-about-company/custom-about-company.component';
import { CustomAboutDealComponent } from '../../../deal/components/custom-about-deal/custom-about-deal.component';
import { DealCompanyOverviewService } from 'src/app/deal/services/deal-company-overview.service';
import { TranslateService } from '@ngx-translate/core';
import { MetricExcelLikeComponent } from '../../../utils/modules/metric-excel-like/metric-excel-like.component';
import { CssService } from '../../../utils/services/css.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css'],
})
export class HomeComponent implements OnInit {
  @ViewChild('component', { read: ViewContainerRef, static: true }) component: ViewContainerRef;
  user: string;
  companyId: number;
  hasSicarPermission: boolean;
  size = 0;
  list: any[] = [];
  componentName: any;

  constructor(
    protected cssService: CssService,
    protected featureToggleService: FeatureToggleService,
    private notificationService: NotificationService,
    private globalMessageService: GlobalMessageService,
    private pushNotificationService: PushNotificationService,
    private windowConfigService: WindowConfigService,
    private parameterStorageService: ParameterStorageService,
    private userService: UserService,
    private translate: TranslateService,
    private windowService: WindowService,
  ) {
    this.componentName = this.translate.instant('COMPONENT_NAME');
  }

  ngOnInit() {
    this.windowService.setViewContainer(this.component);
    this.getUser();
    this.initParameters();
    this.initNotification();
    this.initPushNotification();
  }

  initNotification() {
    this.notificationService.getUnseenNotificationsNumber().subscribe((size: number) => {
      console.log('size', size);
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${size}) ${document.title}`;
        this.size = size;
      }
    });
  }

  private initPushNotification() {
    const serverEventHandler = (message) => {
      switch (message.type) {
        case 'validatedOpportunity': {
          this.msgNotificationHandler(message, NotificationStatusEnum.Info, 'Deal Validation Status');
          break;
        }
        case 'rejectedOpportunity': {
          this.msgNotificationHandler(message, NotificationStatusEnum.Error, 'Deal Validation Status');
          break;
        }
        case 'newTask': {
          this.msgNotificationHandler(message, NotificationStatusEnum.Info, 'Metric Task');
          break;
        }
        case 'rejectedTask': {
          this.msgNotificationHandler(message, NotificationStatusEnum.Error, 'Metric Task');
          break;
        }
      }
    };
    this.pushNotificationService.listen(serverEventHandler);
  }

  private msgNotificationHandler(message, severity: NotificationStatusEnum, summary: string) {
    this.globalMessageService.customNotificationPopupGenerator(severity, message.data, summary);
    this.notificationService.getUnseenNotificationsNumber().subscribe((size: number) => {
      if (size > 0) {
        if (document.title.indexOf(')') > 0) {
          document.title = document.title.substring(document.title.indexOf(')') + 2);
        }
        document.title = `(${size}) ${document.title}`;
        this.size = size;
      }
    });
  }

  getUser() {
    this.userService.getUser().subscribe((res) => {
      this.companyId = res.companyId;
      this.hasSicarPermission = res.companyTypeValue === 'SICAR';
      this.user = `${res.firstName} ${res.lastName}`;
    });
  }

  show(component) {
    switch (component) {
      case 'Tasks': {
        this.windowService.openWindow(TasksListComponent, null, TASKS_LIST_CONFIG);
        break;
      }
      case 'TasksHistory': {
        this.windowService.openWindow(TasksHistoryComponent, null, TASKS_HISTORY_CONFIG);
        break;
      }
      case 'MetricsList': {
        const data: any = {
          edit: false,
          isMetricsList: true,
          company: {
            id: this.companyId,
          },
        };
        this.windowService.openWindow(MetricExcelLikeComponent, data, TEMPLATE_METRICS_LIST_CONFIG);
        break;
      }
      case 'newCompany': {
        const windowConf: WindowConfig = {
          width: 1800,
          title: '',
        };

        this.windowService
          .openWindowDeprecated(
            CustomAboutCompanyComponent,
            null,
            this.windowConfigService.createConfig(windowConf, 'Add New Company'),
          )
          .then((addWindow) => {
            addWindow.onClose.subscribe();
          });
        break;
      }
      case 'CompanyList': {
        this.windowService.openWindow(
          CompaniesListComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.componentName.DEAL_COMPANIES),
        );
        break;
      }
      case 'addNewDeal': {
        const windowConf: WindowConfig = {
          width: 1400,
          title: '',
        };
        this.windowService
          .openWindowDeprecated(
            CustomAboutDealComponent,
            null,
            this.windowConfigService.createConfig(windowConf, 'Add New Deal'),
          )
          .then((addWindow) => {
            addWindow.onClose.subscribe();
          });
        break;
      }
      case 'DealList': {
        this.windowService.openWindow(
          DealsListComponent,
          null,
          this.windowConfigService.createConfig(LARGE, this.componentName.DEALS),
        );
        break;
      }
    }
  }

  logout() {
    window.location.href = '/quest-pe/company-portal/auth-company/logout-ws';
  }

  initParameters() {
    this.parameterStorageService.updateParameters();
    setInterval(() => {
      this.parameterStorageService.checkForUpdates();
    }, 30 * 1000);
  }

  openAllNotification() {
    this.windowService.setViewContainer(this.component);
    this.windowService.openWindowDeprecated(
      NotificationsListComponent,
      null,
      this.windowConfigService.createConfig(LARGE, 'Notifications'),
    );
    this.size = 0;
    if (document.title.indexOf(')') > 0) {
      document.title = document.title.substring(document.title.indexOf(')') + 2);
    }
  }
}
