import { Component, OnDestroy, OnInit } from '@angular/core';
import { DashboardLayoutComponent } from '../dashboard-layout/dashboard-layout.component';
import { DashboardViewComponent } from '../dashboard-view/dashboard-view.component';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_PORTFOLIO,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { DashboardLayoutService } from '../../../services/dashboard-layout.service';
import { DashboardLayout } from '../../../models/dashboard-layout';
import { LARGE } from 'utils-lib';

import { CustomWidgetConfiguration } from '../../../models/custom-widget-configuration';
import { DashboardStore } from 'src/app/reporting-dashboard/store/dashboard.store';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { SubSink } from 'subsink';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'qt-dashboards-list',
  templateUrl: './dashboards-list.component.html',
  styleUrls: ['./dashboards-list.component.css'],
})
export class DashboardsListComponent extends Window implements OnInit, OnDestroy {
  choosedDashboard: number;
  openedDashboards = 0;
  selectDashboard = false;
  public dashboardsLayouts: DashboardLayout[] = [];
  private subs = new SubSink();

  constructor(
    private dashboardLaoutService: DashboardLayoutService,
    private _wm: WindowService,
    private windowConfigService: WindowConfigService,
    private store: DashboardStore,
    private eventService: ReportingEventsService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
    this.subs.sink = this.eventService.dataUpdated.subscribe(() => {
      this.getDashboardsList();
    });
  }

  ngOnInit() {
    this.getDashboardsList();
    if (this.data.type == 'config') this.selectDashboard = true;
  }

  public modifyDashboard(dashboardLayout: DashboardLayout) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_PORTFOLIO.modifyDashboard;
    console.log({ dashboardLayout });
    dashboardLayout.gridsterComponents.forEach((gc) => {
      const reqBody: CustomWidgetConfiguration = new CustomWidgetConfiguration();
      reqBody.chartsDefinition = gc.data;
      gc.extraConfig = reqBody;
    });
    this._wm.openWindowDeprecated(
      DashboardLayoutComponent,
      {
        dashboardLayout,
        reportingType: dashboardLayout.reportingType,
      },
      this.windowConfigService.createConfig(windowConf, 'Dashboard'),
      (data) => {
        this.editData(data);
      },
    );
  }

  public viewDashboard(dashboardLayout: DashboardLayout) {
    dashboardLayout.gridsterComponents.forEach((gc) => {
      const reqBody: CustomWidgetConfiguration = new CustomWidgetConfiguration();
      reqBody.chartsDefinition = gc.data;
      gc.extraConfig = reqBody;
    });
    this.openedDashboards++;
    this._wm.openWindowDeprecated(
      DashboardViewComponent,
      { dashboardLayout },
      this.windowConfigService.createConfig(LARGE, dashboardLayout.name),
    );
  }

  public deleteDashboard(dashboardLayoutId: number, index: number) {
    this.subs.sink = this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Dashboard?')
      .subscribe(() => {
        this.subs.sink = this.dashboardLaoutService.deleteDashboardLayout(dashboardLayoutId).subscribe((res) => {
          this.dashboardsLayouts = this.dashboardsLayouts.filter((e) => e.id != dashboardLayoutId);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Dashboard deleted',
            'Success',
          );
        });
      });
  }

  chooseDashboard(id: number) {
    this.choosedDashboard = id;
  }

  onSave() {
    this.eventService.choosedDashboard.next(this.choosedDashboard);
    this.closeEvent.emit();
  }

  onCancel() {
    this.closeEvent.emit();
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private getDashboardsList() {
    this.subs.sink = this.dashboardLaoutService
      .getDashboardsLayoutList()
      .subscribe((res) => (this.dashboardsLayouts = res));
  }

  private addData(data: any) {
    const temp = [...this.dashboardsLayouts];
    temp.push(data.dashboardLayout);
    this.dashboardsLayouts = [...temp];
  }

  private editData(data: any) {
    const temp = [...this.dashboardsLayouts];
    const index = temp.findIndex((o) => {
      return o.id === data.dashboardLayout.id;
    });
    if (index !== -1) {
      temp[index] = data.dashboardLayout;
    }
    this.dashboardsLayouts = [...temp];
  }
}
