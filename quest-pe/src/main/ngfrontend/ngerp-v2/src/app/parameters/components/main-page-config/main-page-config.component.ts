import { Component, ComponentFactoryResolver, OnDestroy, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { LARGE } from 'utils-lib';

import { DashboardsListComponent } from 'src/app/reporting-dashboard/layout/containers/dashboards-list/dashboards-list.component';
import { DashboardLayout } from 'src/app/reporting-dashboard/models/dashboard-layout';
import { DashboardLayoutService } from 'src/app/reporting-dashboard/services/dashboard-layout.service';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { ConfirmationDialogService, WindowService, Window } from 'window-lib';
import { SubSink } from 'subsink';
import { DisplayConfigService } from '../../services/DisplayConfig.service';
import { DisplayConfig } from '../../models/display-config';

@Component({
  selector: 'app-main-page-config',
  templateUrl: './main-page-config.component.html',
  styleUrls: ['./main-page-config.component.css'],
})
export class MainPageConfigComponent extends Window implements OnInit, OnDestroy {
  @ViewChild('dashboardContainer', { read: ViewContainerRef, static: true }) dashboardContainer: ViewContainerRef;
  dashboard: DashboardLayout;
  preview = false;
  reportingType = 'Workflow Reporting';
  stateOptions;
  homePages = ['Dashboard Reporting', 'Workflow Reporting'];
  displayChoose = false;
  private subs = new SubSink();
  constructor(
    private dashboardLayoutService: DashboardLayoutService,
    private reportingEventsService: ReportingEventsService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private displayConfigService: DisplayConfigService,
    private _wm: WindowService,
  ) {
    super();
  }

  ngOnInit(): void {
    this.subs.sink = this.reportingEventsService.choosedDashboard.subscribe((id) => {
      this.subs.sink = this.dashboardLayoutService.getDashboardLayoutById(id).subscribe((dashboard) => {
        if (id != null) {
          this.dashboard = dashboard;
          this.preview = true;
        }
      });
    });
  }
  saveDisplayConfig(displayConfig: DisplayConfig) {
    this.displayConfigService.addDisplayConfiguration(displayConfig).subscribe(() => {});
  }
  onSave() {
    this.subs.sink = this.confirmationDialogService
      .displayConfirmModal('Do you really want to choose this Configuration?')
      .subscribe(() => {
        let displayConfig = new DisplayConfig();
        displayConfig.reportingType = this.reportingType;
        displayConfig.dashboardLayout = this.dashboard;
        this.saveDisplayConfig(displayConfig);
      });
  }
  openDashboardList() {
    this.windowService.openWindowDeprecated(DashboardsListComponent, { type: 'config' }, LARGE);
  }
  displayChooseLink() {
    if (this.reportingType == 'Dashboard Reporting') this.displayChoose = true;
    else this.displayChoose = false;
  }
  onCancel() {
    this.closeEvent.emit();
    this.subs.unsubscribe();
  }
  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
