import { AfterViewInit, Component, ComponentFactoryResolver, Input, OnInit, ViewChild } from '@angular/core';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { Observable } from 'rxjs';
import { DataStreamProvider } from '../../../services/data-stream-provider';
import { DashboardStore } from '../../../store/dashboard.store';
import { filter } from 'rxjs/operators';
import { Widgets } from '../../../models/Widgets-Utils';
import {
  BasicLineComponent,
  ColumnChartDrilldownComponent,
  CombinedColumnPieChartComponent,
  CombinedColumnSplineChartComponent,
  FunnelChartComponent,
  GroupedBarLineChartComponent,
  GroupedColumnChartComponent,
  StackedColumnChartComponent,
  TopNTableComponent,
  TreeMapChartComponent,
} from 'qt-dashboard';
import { ReportingEventsService } from 'src/app/reporting-dashboard/SharedEvents/ReportingEvents.service';

@Component({
  selector: 'global-container',
  templateUrl: './global-container.component.html',
  styleUrls: ['./global-container.component.css'],
})
export class GlobalContainerComponent implements OnInit, AfterViewInit {
  @ViewChild('presentationComponent') presentationComponent: any;
  @Input() chartConfig: ChartConfiguration;
  widget: string;
  dataSource: Observable<any>;
  isLoading: Observable<boolean>;
  dataStreamProvider: DataStreamProvider = new DataStreamProvider(this.dashboardStore);
  widgets = Widgets;

  constructor(
    private resolver: ComponentFactoryResolver,
    private dashboardStore: DashboardStore,
    private reportingEventsService: ReportingEventsService,
  ) {}
  ngAfterViewInit(): void {
    this.reportingEventsService.dashboardResized.subscribe((res) => {
      this.presentationComponent.reflow();
    });
  }

  ngOnInit(): void {
    this.dataSource = this.dataStreamProvider.getDataStream(this.widget).pipe(filter((source) => !!source));
    this.isLoading = this.dataStreamProvider.getLoadingStream(this.widget);
  }
  reflow() {
    this.presentationComponent.reflow();
  }
}
