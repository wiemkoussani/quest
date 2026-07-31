import { Component, OnInit } from '@angular/core';
import { WidgetsConfigService } from '../../../services/widgets-config.service';
import { DashboardStore } from '../../../store/dashboard.store';
import { SubSink } from 'subsink';
import { filter, tap } from 'rxjs/operators';
import { Widgets } from '../../../models/Widgets-Utils';

@Component({
  selector: 'metrics-carousel',
  templateUrl: './metrics-carousel.component.html',
  styleUrls: ['./metrics-carousel.component.css'],
})
export class MetricsCarouselComponent implements OnInit {
  metrics: any;
  subs = new SubSink();

  constructor(private widgetsConfigService: WidgetsConfigService, private store: DashboardStore) {
    this.subs.sink = this.store.overallStatsData
      .pipe(
        filter((source) => !!source),
        tap((metrics) => (this.metrics = metrics)),
      )
      .subscribe();
  }

  ngOnInit(): void {
    this.widgetsConfigService.getInitialData(Widgets.OVERALL_METRICS);
  }
}
