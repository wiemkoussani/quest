import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';
import { ChartConfiguration } from '../../../models/chart-configuration';
import { Observable, Subject } from 'rxjs';
import { DashboardStore } from '../../../store/dashboard.store';
import { MetricInstanceService } from '../../../../deliverables/services/metric-instance.service';
import { WidgetBuilderComponent } from '../../../layout/components/widget-builder/widget-builder.component';
import { LARGE } from 'utils-lib';

import { CustomWidgetConfiguration } from '../../../models/custom-widget-configuration';

@Component({
  selector: 'app-custom-widget',
  templateUrl: './custom-widget.component.html',
  styleUrls: ['./custom-widget.component.css'],
})
export class CustomWidgetComponent implements OnInit {
  @Input() extraConfig: CustomWidgetConfiguration;
  @Input() chartConfig: ChartConfiguration;
  @Output() onDataChange: EventEmitter<any> = new EventEmitter<any>();
  widget: string;
  dataSource: Observable<any>[] = [];
  isLoading: Observable<boolean>[] = [];
  isSingleBar: boolean[] = [];
  reflowSubject = new Subject<any>();
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private dashboardStore: DashboardStore,
    private metricInstanceService: MetricInstanceService,
  ) {}
  ngOnInit() {}
  getInitResult(anExtraConfig: CustomWidgetConfiguration) {
    this.extraConfig = anExtraConfig;
    this.metricInstanceService.getFilteredData(this.extraConfig).subscribe(this.dispatchResult());
  }
  openWidgetBuilderWindow() {
    this.windowService
      .openWindowDeprecated(
        WidgetBuilderComponent,
        this.extraConfig,
        this.windowConfigService.createConfig(LARGE, 'Add new widgets'),
      )
      .then((window) =>
        window.onDataChange.subscribe((anExtraConfig) => {
          this.dataSource = [];
          this.isLoading = [];
          this.extraConfig = anExtraConfig;
          this.onDataChange.emit(this.extraConfig.chartsDefinition);
          this.metricInstanceService.getFilteredData(this.extraConfig).subscribe(this.dispatchResult());
        }),
      );
  }
  private dispatchResult() {
    return (res) => {
      this.dataSource = [];
      this.isLoading = [];
      res.forEach((res) => {
        this.dataSource.push(
          Observable.create((observer) => {
            observer.next([...res]);
            observer.complete();
          }),
        );
        this.isLoading.push(
          Observable.create((observer) => {
            observer.next(false);
            observer.complete();
          }),
        );
      });
    };
  }
  reflow() {
    this.reflowSubject.next(true);
    setTimeout(() => {
      this.reflowSubject.next(true);
    }, 500);
    setTimeout(() => {
      this.reflowSubject.next(true);
    }, 2000);
    setTimeout(() => {
      this.reflowSubject.next(true);
    }, 3000);
  }
}
