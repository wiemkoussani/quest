import {
  AfterContentInit,
  AfterViewChecked,
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { GridsterComponent, GridsterConfig, GridsterItem, GridsterItemComponentInterface } from 'angular-gridster2';
// import * as domtoimage from 'dom-to-image';
import { saveAs } from 'file-saver';
import { Window, WindowService } from 'window-lib';
import { DashboardLayoutService } from '../../../services/dashboard-layout.service';
import { DashboardLayout } from '../../../models/dashboard-layout';
import { WidgetsConfigService } from '../../../services/widgets-config.service';
import { DashboardStore } from '../../../store/dashboard.store';
import { DashboardLayoutTemplateService } from '../../../services/dashboard-layout-template.service';
import { ReportingTypes } from '../../../../utils/config/Reporting-Utils';
import { noop, Subscription } from 'rxjs';
import { MetricsCarouselComponent } from '../../../widgets/containers/metrics-carousel/metrics-carousel.component';
import { GridsterConfigService } from '../../../services/gridster-config.service';
import { SelectedFilter } from 'src/app/reporting-dashboard/models/SelectedFilter';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { DashboardLayoutComponent } from '../dashboard-layout/dashboard-layout.component';
import { SubSink } from 'subsink';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'qt-dashboard-view',
  templateUrl: './dashboard-view.component.html',
  styleUrls: ['./dashboard-view.component.css'],
})
export class DashboardViewComponent extends Window implements OnInit, AfterViewInit, OnDestroy {
  @Input() dashboardLayout: DashboardLayout;
  @Input() isAutoOpenedInMainPage: boolean = false;

  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @ViewChild(DashboardLayoutComponent) dashboardLayoutComponent!: DashboardLayoutComponent;
  public viewOptions: GridsterConfig;
  public showDownloadingSpinner = false;
  public gridResizeEvent: EventEmitter<any> = new EventEmitter();
  public itemResizeEvent: EventEmitter<any> = new EventEmitter();
  usedWidgets: string[] = this.dashboardStore.usedWidgets;
  initializer: Function = this.widgetsConfigService.getInitialData;
  widgetsMap: Map<string, any> = this.widgetsConfigService.allWidgetsMap;
  private subs = new SubSink();

  constructor(
    private widgetsConfigService: WidgetsConfigService,
    private dashboardStore: DashboardStore,
    private resolver: ComponentFactoryResolver,
    private gridsterService: GridsterConfigService,
    private dashboardLayoutService: DashboardLayoutService,
    private dashboardLayoutTemplateService: DashboardLayoutTemplateService,
    private _wm: WindowService,
    private eventService: ReportingEventsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
    this.viewOptions = this.gridsterService.gridsterViewOptions;
  }

  private static positionHtmlForPdf(gridsterHtmlElements: string[]) {
    gridsterHtmlElements.splice(1, 0, '<div style="left: 11%;position: absolute;">');
    gridsterHtmlElements.push('</div>');
  }

  ngOnInit() {
    this.dashboardLayout = this.data.dashboardLayout;
    this.isAutoOpenedInMainPage = this.data.isAutoOpenedInMainPage;
    if (this.dashboardLayout) {
      this.updateStore();
    } else {
      this.subs.sink = this.dashboardLayoutService.getDashboardLayoutById(this.data.id).subscribe((res) => {
        this.dashboardLayout = res;
        this.updateStore();
      });
    }
    setTimeout(() => {
      this.dashboardLayoutComponent.reflow();
    }, 600);
    this.subs.sink = this.sizeChangeEvent.subscribe(() => this.dashboardLayoutComponent.reflow());
  }

  ngAfterViewInit(): void {
    const isReportingTypeDealOrReportingTypeVariousDashboards =
      this.dashboardLayout.reportingType == 0 ||
      this.dashboardLayout.reportingType == 0 ||
      this.dashboardLayout.reportingType == 6 ||
      this.dashboardLayout.reportingType == 6;
    if (isReportingTypeDealOrReportingTypeVariousDashboards) {
      this.subs.sink = this.dashboardLayoutService.setReportingData().subscribe(() => {
        this.dashboardStore.dealFilter.next(this.dashboardLayout.reportingFilter);
      });
    }
  }

  updateStore() {
    const isPersistedDashboard = this.dashboardLayout.id;
    if (isPersistedDashboard) {
      this.getSelectedFilterById(this.dashboardLayout.id);
    }
    switch (this.dashboardLayout.reportingType) {
      case 0:
        this.dashboardStore.selectedFilter.next(this.dashboardLayout.reportingFilter);
        break;
      case 1:
        this.dashboardStore.fundRaisingFilter.next(this.dashboardLayout.reportingFilter);
        break;
      case 4:
        this.dashboardStore.esgActionPlansFilter.next(this.dashboardLayout.reportingFilter);
        break;
      default:
        this.dashboardStore.cashflowFilter.next(this.dashboardLayout.reportingFilter);
        break;
    }
  }

  ngAfterContentInit() {
    this.dashboardLayout.reportingType == ReportingTypes.DEAL ? this.createMetricsComponent() : noop();
  }

  getSelectedFilterById(id: number) {
    this.subs.sink = this.dashboardLayoutService.getSelectedFilterById(id).subscribe((filter: SelectedFilter) => {
      this.dashboardStore.selectedFields.next(filter);
    });
  }

  updateDashboardLayout($event) {
    let filterSubscription: Subscription;
    let dashboardLayout = this.dashboardLayout;
    if ($event[0] != '') {
      dashboardLayout.name = $event[0];
    }
    if ($event[1] != '') {
      dashboardLayout.description = $event[1];
    }
    switch (this.dashboardLayout.reportingType) {
      case 0:
        {
          filterSubscription = this.dashboardStore.dealFilter.subscribe((filter) => {
            dashboardLayout.reportingFilter = filter;
            this.update(dashboardLayout);
          });
        }
        break;
      case 1:
        {
          filterSubscription = this.dashboardStore.fundRaisingFilter.subscribe((filter) => {
            dashboardLayout.reportingFilter = filter;
            this.update(dashboardLayout);
          });
        }
        break;
      case 4:
        {
          filterSubscription = this.dashboardStore.esgActionPlansFilter.subscribe((filter) => {
            dashboardLayout.reportingFilter = filter;
            this.update(dashboardLayout);
          });
        }
        break;
      default:
        {
          filterSubscription = this.dashboardStore.cashflowFilter.subscribe((filter) => {
            dashboardLayout.reportingFilter = filter;
            this.update(dashboardLayout);
          });
        }
        break;
    }
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Dashboard updated successfully',
      'Success',
    );
    filterSubscription.unsubscribe();
  }

  update(dashboardLayout: DashboardLayout) {
    this.subs.sink = this.dashboardLayoutService.updateDashboardLayout(dashboardLayout).subscribe((res) => {
      this.eventService.dataUpdated.next(true);
    });
  }

  public windowParameters(): any {
    return { width: 1230 };
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private createMetricsComponent = () => {
    this.container.createComponent(this.resolver.resolveComponentFactory(MetricsCarouselComponent));
  };

  private async loadPdfStyle() {
    const htmlElements = document.getElementsByTagName('style');
    let style = '';
    style = this.loadEmbedCss(htmlElements, style);
    style = await this.loadLinkedCss(style);
    return style;
  }

  private loadEmbedCss(htmlElements: any, style: string) {
    for (let j = 0; j < htmlElements.length; j++) {
      style += '<style type="text/css">';
      style += `${htmlElements[j].textContent}\n`;
      style += '</style> \n';
    }
    return style;
  }

  private async loadLinkedCss(style: string) {
    let styleSheets: StyleSheetList;
    styleSheets = document.styleSheets;
    for (let i = 0; i < styleSheets.length; i++) {
      const href = styleSheets.item(i).href;
      if (href) {
        const res = await this.dashboardLayoutService.getCssFileContent(href).toPromise();
        style += '<style type="text/css">';
        style += `${res}\n`;
        style += '</style> \n';
      }
    }
    return style;
  }

  private convertAndSavePdf(gridsterHtmlElements: string[]) {
    this.subs.sink = this.dashboardLayoutService.getPdf(gridsterHtmlElements).subscribe((res) => {
      const blob = new Blob([res], { type: 'application/pdf' });
      saveAs(blob, 'dasboard.pdf');
    });
  }
}
