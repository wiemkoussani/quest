import { Component, OnInit, ViewChild } from '@angular/core';
import { Observable } from 'rxjs';
import { DataStreamProvider } from '../../../services/data-stream-provider';
import { DashboardStore } from '../../../store/dashboard.store';
import { filter, tap } from 'rxjs/operators';
import { GroupedBarChartDrilldownComponent } from 'qt-dashboard';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { EventsService } from 'src/app/events/services/events.service';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';

@Component({
  selector: 'app-company-distribution',
  templateUrl: './company-distribution.component.html',
  styleUrls: ['./company-distribution.component.css'],
})
export class CompanyDistributionComponent implements OnInit {
  @ViewChild('groupedBarChartDrilldownComponent', { static: false })
  groupedBarChartDrilldownComponent: GroupedBarChartDrilldownComponent;

  chartConfig: any;
  widget: string;
  dataSource$: Observable<any>;
  isLoading$: Observable<boolean>;
  fieldNames: string[];
  dataStreamProvider: DataStreamProvider = new DataStreamProvider(this.dashboardStore);
  selectedWidgets = [];
  displayWidget = true;
  widgetName = '';
  constructor(
    private dashboardStore: DashboardStore,
    private globalMessageService: GlobalMessageService,
    private eventService: ReportingEventsService,
  ) {}

  ngOnInit(): void {
    this.eventService.dashboardResized.subscribe(() => {
      this.reflow();
    });
    if (this.dashboardStore.usedWidgets.filter((e) => e == this.widget).length > 1) {
      this.displayWidget = false;
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'This widget is used',
        'ERROR',
      );
      this.widgetName = this.chartConfig.title;
      let set = new Set<string>();
      this.dashboardStore.usedWidgets.forEach((e) => set.add(e));
      this.dashboardStore.usedWidgets = Array.from(set);
    }
    this.widgetName = this.chartConfig.title;
    this.dashboardStore.usedWidgets;
    this.dataSource$ = this.dataStreamProvider.getDataStream(this.widget).pipe(
      filter((source) => !!source),
      tap((source: any[]) => this.getFieldNames(source)),
    );
    this.isLoading$ = this.dataStreamProvider.getLoadingStream(this.widget);
  }

  reflow() {
    this.groupedBarChartDrilldownComponent.reflow();
  }

  getFieldNames(source: any[]) {
    let tmp: string[] = Object.keys(source[0]);
    tmp.splice(0, 1);
    tmp.splice(tmp.length - 1, 1);
    this.fieldNames = tmp;
  }
}
