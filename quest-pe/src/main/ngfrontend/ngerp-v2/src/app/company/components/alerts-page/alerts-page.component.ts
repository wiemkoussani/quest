import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize, of, switchMap } from 'rxjs';
import { CompanyService } from '../../services/company.service';
import {
  AlertDTO,
  MonitoringResponseDTO,
  MonitoringService,
} from '../../services/monitoring.service';

export type AlertFilter = 'all' | 'risk' | 'opportunity' | 'anomaly';

@Component({
  selector: 'app-alerts-page',
  templateUrl: './alerts-page.component.html',
  styleUrls: ['./alerts-page.component.scss'],
})
export class AlertsPageComponent implements OnInit {
  companyId = '';
  companyName = '';
  generatedAt = '';

  alerts: AlertDTO[] = [];
  filteredAlerts: AlertDTO[] = [];
  activeFilter: AlertFilter = 'all';
  loading = true;
  error: string | null = null;

  counts = {
    risk: 0,
    opportunity: 0,
    anomaly: 0,
    total: 0,
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private monitoringService: MonitoringService,
    private companyService: CompanyService,
  ) {}

  ngOnInit(): void {
    this.companyId = this.route.snapshot.paramMap.get('id') ?? '';
    if (!this.companyId) {
      this.error = 'Invalid company route.';
      this.loading = false;
      return;
    }

    const cachedById = this.monitoringService.getCachedMonitoring(this.companyId);
    if (cachedById) {
      this.applyResponse(cachedById);
      this.loading = false;
      return;
    }

    this.companyService
      .getCompany(Number(this.companyId))
      .pipe(
        switchMap((company) => {
          this.companyName = (company?.name ?? company?.companyName ?? '').trim();
          if (!this.companyName) {
            return of(null);
          }

          const cachedByName = this.monitoringService.getCachedMonitoring(this.companyName);
          if (cachedByName) {
            this.monitoringService.cacheMonitoring(this.companyId, cachedByName);
            return of(cachedByName);
          }

          return this.monitoringService.getMonitoring(this.companyName, 10, this.companyId);
        }),
        finalize(() => {
          this.loading = false;
        }),
      )
      .subscribe({
        next: (data) => {
          if (!data) {
            this.error = 'Failed to load alerts.';
            return;
          }

          this.applyResponse(data);
        },
        error: () => {
          this.error = 'Failed to load alerts.';
        },
      });
  }

  applyFilter(filter: AlertFilter): void {
    this.activeFilter = filter;
    this.filteredAlerts =
      filter === 'all'
        ? this.alerts
        : this.alerts.filter((alert) => alert.type === filter);
  }

  computeCounts(): void {
    this.counts.risk = this.alerts.filter((alert) => alert.type === 'risk').length;
    this.counts.opportunity = this.alerts.filter((alert) => alert.type === 'opportunity').length;
    this.counts.anomaly = this.alerts.filter((alert) => alert.type === 'anomaly').length;
    this.counts.total = this.alerts.length;
  }

  goBack(): void {
    this.router.navigate(['../'], { relativeTo: this.route });
  }

  private applyResponse(response: MonitoringResponseDTO): void {
    this.companyName = response.company ?? this.companyName;
    this.generatedAt = response.generated_at
      ? new Date(response.generated_at).toLocaleString('en-US', {
          year: 'numeric',
          month: 'short',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
        })
      : '';
    this.alerts = response.alerts ?? [];
    this.computeCounts();
    this.applyFilter('all');
  }
}
