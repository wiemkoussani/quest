import {
  AfterContentInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewChildren,
  ViewContainerRef,
  ViewEncapsulation,
} from '@angular/core';
import { DashboardLayout } from '../../../models/dashboard-layout';
import { CustomGridsterComponent } from '../../../models/custom-gridster-component';
import { Window } from 'window-lib';
import { DashboardLayoutService } from '../../../services/dashboard-layout.service';
import { Subscription } from 'rxjs';
import { DashboardStore } from '../../../store/dashboard.store';
import { WidgetsConfigService } from '../../../services/widgets-config.service';
import { Filter } from 'src/app/reporting-dashboard/models/Filter';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { SubSink } from 'subsink';
import { DealFilterComponent } from '../../components/deal-filter/deal-filter.component';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { GridsComponent } from '../../components/grids/grids.component';

@Component({
  selector: 'dashboard-layout',
  templateUrl: './dashboard-layout.component.html',
  styleUrls: ['./dashboard-layout.component.css'],
})
export class DashboardLayoutComponent extends Window implements OnInit, AfterContentInit, OnDestroy {
  @Input() reportingType;
  @Input() isAutoOpenedInMainPage;
  @Input() dashboard: DashboardLayout;
  @Input() viewMode: boolean;
  @Output() saved: EventEmitter<any> = new EventEmitter();
  @Output() updated: EventEmitter<string[]> = new EventEmitter<string[]>();

  @ViewChild(DealFilterComponent) dealFilterComponent: DealFilterComponent;
  @ViewChild('Container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  @ViewChild('mainGridComponent', { static: true }) mainGridComponent: GridsComponent;
  isEditorMode = true;
  viewDashboard = true;
  dashboardName: string = '';
  description: string = '';
  displaySidebar = true;
  displayFilter = false;
  displayVariousDashboard = false;
  public dashboardLayout = new DashboardLayout();
  public customGridsterComponents: CustomGridsterComponent[] = [];
  usedWidgets: string[] = this.dashboardStore.usedWidgets;
  widgetsMap: Map<string, any> = this.widgetsConfigService.allWidgetsMap;
  widgetDisplayNames: string[] = [];
  form: FormGroup;
  isDashboardChanged: boolean = false;
  isDashboardSaved: boolean = false;
  grids: any[] = new Array(4);
  dashboardNumber: number;
  templateNumber: number;
  templateTotalNumbers: number;
  saveFailed = false;
  private subs = new SubSink();
  widgetNames: Map<string, string[]> = new Map<string, []>();
  customGridChanged = false;
  savedDashboard: DashboardLayout;
  constructor(
    public widgetsConfigService: WidgetsConfigService,
    private dashboardStore: DashboardStore,
    private resolver: ComponentFactoryResolver,
    private dashboardLayoutService: DashboardLayoutService,
    private eventService: ReportingEventsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
  }

  ngOnInit() {
    this.getAllWidgetNames();
    this.variousDashboardConfig();
    this.dashboardNumber = this.eventService.gridNumber;
    this.eventService.incrementDashboardNumber();
    if (this.viewMode) {
      this.isEditorMode = false;
    }
    this.widgetDisplayNames = this.widgetsConfigService.getWidgetNames(
      this.data ? this.data.reportingType : this.dashboard.reportingType,
    );
    this.sizeChangeEvent.subscribe(() => this.reflow());
    if (this.data && this.data.dashboardLayout) {
      this.dashboardLayout = this.data.dashboardLayout;
      this.customGridsterComponents = this.dashboardLayout.gridsterComponents;
    }
    this.form = new FormGroup({
      name: new FormControl(this.dashboardName, [Validators.required, Validators.minLength(1)]),
      description: new FormControl('', []),
    });
    this.subs.sink = this.form.valueChanges.subscribe(() => {
      this.isDashboardChanged = true;
    });
    this.subs.sink = this.eventService.updatePageNumber.subscribe((number) => {
      this.dashboardNumber = this.dashboardNumber - number;
    });
    this.subs.sink = this.eventService.updateTemplateNumber.subscribe((number) => {
      this.templateNumber = this.templateNumber - number;
    });
    this.eventService.onClearAll.subscribe(() => {
      this.applyStyleOnSelectedGrid(-100);
    });
    const grids = [];
    const gridObserver = [];
    for (let i = 0; i < 8; i++) {
      grids[i] = document.getElementsByTagName('gridster-item')[i];
      gridObserver[i] = new ResizeObserver((entries) => {
        entries.forEach((entry) => {
          let currentHeight = entry.contentRect.height;
          let currentWidth = entry.contentRect.width;
          console.log(currentWidth);
        });
      });

      gridObserver[i].observe(grids[i]);
    }
  }
  variousDashboardConfig() {
    if (this.data && this.data.reportingType > 5) {
      this.displayVariousDashboard = true;
    } else if (this.dashboard && this.dashboard.reportingType > 5) {
      this.displayVariousDashboard = true;
    }
  }
  raiseResizeEvent() {
    this.eventService.dashboardResized.next(true);
  }

  getAllWidgetNames() {
    let widgetNames = ['Deals', 'FundRaising', 'Investement Cashflows', 'Investor Cashflow', 'ESG action plans'];
    let widgetMap = this.widgetsConfigService.getAllWidgetNames();
    widgetMap.forEach((value, key) => {
      let namesList = [];
      value.forEach((value, key) => {
        namesList.push(key);
      });
      if (key < 5) this.widgetNames.set(widgetNames[key], namesList);
    });
  }
  ngAfterContentInit() {
    if (!this.dashboard) {
      this.viewDashboard = false;
      this.dashboard = new DashboardLayout();
      this.dashboard.gridsterComponents = this.customGridsterComponents;
    } else {
      this.dashboardName = this.dashboard.name;
      this.description = this.dashboard.description;
    }
  }
  saveDashboard() {
    if (!this.isDashboardSaved) {
      this.subs.sink = this.dashboardLayoutService.saveDashboardLayout(this.dashboardLayout).subscribe((res) => {
        this.data.dashboardLayout = res;
        this.savedDashboard = res;
      });
    }
  }
  save(customGridsterComponents: CustomGridsterComponent[], dashboardName: string, description: string) {
    if (dashboardName != '') {
      this.dashboardLayout.reportingType = this.data.reportingType;
      this.dashboardLayout.description = description;
      this.dashboardLayout.name = dashboardName;
      this.dashboardLayout.gridsterComponents = customGridsterComponents;
      switch (this.data.reportingType) {
        case 0: {
          this.subs.sink = this.dashboardStore.dealFilter.subscribe((filter: Filter) => {
            this.dashboardLayout.reportingFilter = filter;
            this.saveDashboard();
          });
          break;
        }
        case 1: {
          this.subs.sink = this.dashboardStore.fundRaisingFilter.subscribe((filter: Filter) => {
            this.dashboardLayout.reportingFilter = filter;
            this.saveDashboard();
          });
          break;
        }
        case 4: {
          this.subs.sink = this.dashboardStore.esgActionPlansFilter.subscribe((filter: any) => {
            this.dashboardLayout.reportingFilter = filter;
            this.saveDashboard();
          });
          break;
        }
        case 6: {
          this.subs.sink = this.dashboardStore.esgActionPlansFilter.subscribe((filter: any) => {
            this.dashboardLayout.reportingFilter = filter;
            this.saveDashboard();
          });
          break;
        }
        default: {
          this.subs.sink = this.dashboardStore.cashflowFilter.subscribe((filter: any) => {
            this.dashboardLayout.reportingFilter = filter;
            this.saveDashboard();
          });
          break;
        }
      }
      this.isDashboardSaved = true;
      this.isDashboardChanged = false;
      this.saveFailed = false;
    } else {
      this.saveFailed = true;
    }
    if (!this.saveFailed) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Dashboard added successfully',
        'Success',
      );
    }
  }
  reflow() {
    this.mainGridComponent.reflow();
  }
  applyFilter($event) {
    this.mainGridComponent.customGridsterComponents = $event;
    if (this.dashboard) this.dashboard.gridsterComponents = $event;
    this.isDashboardChanged = true;
  }
  onDraggedWidget($event) {
    this.mainGridComponent.draggedWidget = $event;
    this.isDashboardChanged = true;
  }
  goToViewMode() {
    if (this.isAutoOpenedInMainPage) {
      this.eventService.decrementDashboardNumber();

      this.dashboardNumber = this.eventService.gridNumber;
    }
    this.isEditorMode = false;
    this.displaySidebar = !this.displaySidebar;
    this.reflow();
  }
  goToEditMode() {
    if (this.isAutoOpenedInMainPage) {
      this.eventService.incrementDashboardNumber();
    }
    this.isEditorMode = true;
    this.displaySidebar = !this.displaySidebar;
    this.reflow();
  }
  updateSavedDashboard(dashboardLayout: DashboardLayout) {
    this.subs.sink = this.dashboardLayoutService.updateDashboardLayout(dashboardLayout).subscribe((res) => {
      this.eventService.dataUpdated.next(true);
    });
  }
  updateDashboard() {
    let filterSubscription: Subscription;
    const dashboardLayout = this.savedDashboard;
    const name = this.form.get('name').value;
    if (name != dashboardLayout.name) dashboardLayout.name = name;
    let description = this.form.get('description').value;
    if (dashboardLayout.description != description) dashboardLayout.description = description;
    dashboardLayout.gridsterComponents = this.dashboardLayout.gridsterComponents;
    if (dashboardLayout.name != '') {
      dashboardLayout.name = name;
    }
    if (dashboardLayout.description) {
      dashboardLayout.description = description;
    }
    switch (dashboardLayout.reportingType) {
      case 0: {
        filterSubscription = this.dashboardStore.dealFilter.subscribe((filter) => {
          dashboardLayout.reportingFilter = filter;
          this.updateSavedDashboard(dashboardLayout);
        });
        break;
      }
      case 1: {
        filterSubscription = this.dashboardStore.fundRaisingFilter.subscribe((filter) => {
          dashboardLayout.reportingFilter = filter;
          this.updateSavedDashboard(dashboardLayout);
        });
        break;
      }
      case 4: {
        filterSubscription = this.dashboardStore.esgActionPlansFilter.subscribe((filter) => {
          dashboardLayout.reportingFilter = filter;
          this.updateSavedDashboard(dashboardLayout);
        });
        break;
      }
      case 6: {
        this.updateSavedDashboard(dashboardLayout);
        break;
      }
      default: {
        filterSubscription = this.dashboardStore.cashflowFilter.subscribe((filter) => {
          dashboardLayout.reportingFilter = filter;
          this.updateSavedDashboard(dashboardLayout);
        });
        break;
      }
    }
    this.isDashboardChanged = false;
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Dashboard updated successfully',
      'Success',
    );
    filterSubscription.unsubscribe();
  }
  applyStyleOnSelectedGrid(i: number) {
    let dashboardNumber = this.dashboardNumber;
    if (this.isAutoOpenedInMainPage) dashboardNumber = 0;
    const customGrid = Array.from(document.getElementsByTagName('mat-grid-list') as HTMLCollectionOf<HTMLElement>);
    for (let j = dashboardNumber; j < dashboardNumber + 4; j++) if (j != i) customGrid[j].style.border = '';
    customGrid[i].style.border = '2px solid red';
  }
  showSelectedCustomGrid() {
    this.customGridChanged = true;
    let dashboardNumber = this.dashboardNumber;
    if (this.isAutoOpenedInMainPage) dashboardNumber = 0;
    if (this.dashboard.gridsterComponents[3].cols == this.dashboard.gridsterComponents[3].rows)
      this.applyStyleOnSelectedGrid(dashboardNumber);
    else if (this.dashboard.gridsterComponents[3].cols == 4 && this.dashboard.gridsterComponents[3].rows == 1)
      this.applyStyleOnSelectedGrid(dashboardNumber + 1);
    else if (this.dashboard.gridsterComponents[3].cols == 3 && this.dashboard.gridsterComponents[3].rows == 2)
      this.applyStyleOnSelectedGrid(dashboardNumber + 2);
    else if (this.dashboard.gridsterComponents[3].cols == 2 && this.dashboard.gridsterComponents[3].rows == 3)
      this.applyStyleOnSelectedGrid(dashboardNumber + 3);
  }
  ngOnDestroy(): void {
    this.eventService.decrementDashboardNumber();
    if (this.isEditorMode && !this.displaySidebar) {
      this.eventService.decrementDashboardNumber();
    }
    this.subs.unsubscribe();
  }
}
