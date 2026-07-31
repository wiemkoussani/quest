import { Component, OnChanges, OnInit, SimpleChanges, EventEmitter, Input, Output } from '@angular/core';
import { of } from 'rxjs';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';
import { DashboardStore } from 'src/app/reporting-dashboard/store/dashboard.store';
import { CustomGridsterItem } from '../../../models/custom-gridster';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-sideBar',
  templateUrl: './sideBar.component.html',
  styleUrls: ['./sideBar.component.css'],
})
export class SideBarComponent implements OnInit {
  @Input() widgetDisplayNames: string[] = [];
  @Output() displayFilter = new EventEmitter<boolean>();
  @Output() draggedWidget = new EventEmitter<any>();
  @Output() applyLayoutTemplate = new EventEmitter<any>();
  @Output() displayCustomGrids = new EventEmitter<any>();
  @Output() diplayTemplates = new EventEmitter<any>();
  @Input() displayVariousDashboard: boolean;
  @Input() widgetNames: Map<string, string[]>;
  usedWidgets: string[] = this.dashboardStore.usedWidgets;
  componentNames = ['Deals', 'FundRaising', 'Investement Cashflows', 'Investor Cashflow', 'ESG action plans'];
  dashboardLayoutTemplates: any[] = [];

  constructor(
    private reportingEventsService: ReportingEventsService,
    private dashboardStore: DashboardStore,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit() {
    this.getDashboardLayoutTemplates();
  }

  public dragStart(event, element: string) {
    this.draggedWidget.emit(element);
  }

  public dragEnd() {
    this.draggedWidget.emit(null);
  }

  isDraggable(content) {
    return !this.usedWidgets.includes(content);
  }

  draggableMessage(content) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Error,
      'This widget is already used',
      'ERROR',
    );
  }

  public applyTemplate(customGridsterItems: CustomGridsterItem[]) {
    let customGridsterComponents = [];
    customGridsterItems.forEach((elt) => {
      customGridsterComponents.push({
        cols: elt.cols,
        rows: elt.rows,
        x: elt.x,
        y: elt.y,
        id: undefined,
        key: undefined,
        initData: undefined,
      });
    });
    this.applyLayoutTemplate.emit(customGridsterComponents);
  }

  getDashboardLayoutTemplates() {
    // this.dashboardLayoutTemplateService.getDashboardLayoutTemplates().subscribe(res => this.dashboardLayoutTemplates = res);
    this.dashboardLayoutTemplates = [
      {
        id: 1,
        customGridsterItems: [
          {
            id: 2,
            x: 0,
            y: 0,
            rows: 2,
            cols: 2,
          },
          {
            id: 3,
            x: 2,
            y: 0,
            rows: 2,
            cols: 2,
          },
          {
            id: 4,
            x: 0,
            y: 1,
            rows: 2,
            cols: 2,
          },
          {
            id: 5,
            x: 2,
            y: 1,
            rows: 2,
            cols: 2,
          },
        ],
      },
      {
        id: 6,
        customGridsterItems: [
          {
            id: 7,
            x: 0,
            y: 0,
            rows: 1,
            cols: 3,
          },
          {
            id: 8,
            x: 3,
            y: 0,
            rows: 1,
            cols: 1,
          },
          {
            id: 9,
            x: 0,
            y: 1,
            rows: 2,
            cols: 4,
          },
          {
            id: 10,
            x: 0,
            y: 2,
            rows: 1,
            cols: 4,
          },
        ],
      },
      {
        id: 11,
        customGridsterItems: [
          {
            id: 12,
            x: 0,
            y: 0,
            rows: 2,
            cols: 3,
          },
          {
            id: 13,
            x: 3,
            y: 0,
            rows: 1,
            cols: 4,
          },
          {
            id: 14,
            x: 3,
            y: 1,
            rows: 3,
            cols: 4,
          },
          {
            id: 15,
            x: 0,
            y: 2,
            rows: 2,
            cols: 3,
          },
        ],
      },
      {
        id: 16,
        customGridsterItems: [
          {
            id: 17,
            x: 0,
            y: 0,
            rows: 1,
            cols: 3,
          },
          {
            id: 18,
            x: 3,
            y: 0,
            rows: 1,
            cols: 1,
          },
          {
            id: 19,
            x: 0,
            y: 1,
            rows: 3,
            cols: 2,
          },
          {
            id: 20,
            x: 2,
            y: 1,
            rows: 3,
            cols: 2,
          },
        ],
      },
    ];
  }
}
