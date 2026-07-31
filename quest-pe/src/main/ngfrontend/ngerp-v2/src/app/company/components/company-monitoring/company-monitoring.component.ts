import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CompanyService } from '../../services/company.service';
import { AlertDTO, MonitoringResponseDTO, MonitoringService, TimeoutError } from '../../services/monitoring.service';
import { MonitoringHistoryService, MonitoringReportHistorySummaryDTO } from '../../services/monitoring-history.service';
import { ArticleResultDTO } from '../../services/news-scraper.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

type AlertFilter = 'all' | AlertDTO['type'];

@Component({
  selector: 'app-company-monitoring',
  templateUrl: './company-monitoring.component.html',
  styleUrls: ['./company-monitoring.component.css'],
})
export class CompanyMonitoringComponent implements OnInit, OnDestroy {
  private initialized = false;
  private loadedCompanyName = '';
  private _companyName = '';
  private _companyId = '';
  private routeCompanyId = '';

  /** Company display name — shown in the header. */
  @Input()
  set companyName(value: string) {
    this._companyName = (value ?? '').trim();
    this.tryAutoLoad();
  }

  get companyName(): string {
    return this._companyName;
  }

  @Input()
  set companyId(value: string | number | null) {
    this._companyId = value == null ? '' : String(value).trim();

    if (this.data && this.companyCacheKey) {
      this.monitoringService.cacheMonitoring(this.companyCacheKey, this.data);
    }

    this.tryAutoLoad();
  }

  get companyId(): string {
    return this._companyId;
  }

  data: MonitoringResponseDTO | null = null;
  isLoading = false;
  exportingPdf = false;
  errorMessage: string | null = null;
  emptyMessage: string | null = null;

  /** 1 = fetching articles, 2 = stage-1 extraction, 3 = stage-2 synthesis */
  loadingStep: 1 | 2 | 3 = 1;
  private loadingStepTimers: ReturnType<typeof setTimeout>[] = [];

  showAlerts = false;
  showSwot = false;
  filteredAlerts: AlertDTO[] = [];
  activeAlertFilter: AlertFilter = 'all';
  expandedAlertIndex: number | null = null;
  sourcePage = 0;
  alertCounts = { risk: 0, opportunity: 0, total: 0 };

  showHistory = false;
  historyList: MonitoringReportHistorySummaryDTO[] = [];
  historyLoading = false;
  historyError: string | null = null;
  historyDetail: MonitoringResponseDTO | null = null;
  historyDetailId: number | null = null;
  historyDetailLoading = false;
  exportingHistoryPdf: number | null = null;

  constructor(
    private monitoringService: MonitoringService,
    private monitoringHistoryService: MonitoringHistoryService,
    private companyService: CompanyService,
    private route: ActivatedRoute,
    private router: Router,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    this.initialized = true;
    if (!this.companyName && !this._companyId) {
      this.loadCompanyFromRoute();
    }
    this.tryAutoLoad();
  }

  fetch(forceRefresh = false): void {
    if (!this.companyName) return;

    this.isLoading = true;
    this.loadingStep = 1;
    this.errorMessage = null;
    this.emptyMessage = null;
    this.data = null;
    this.sourcePage = 0;
    this.showSwot = false;
    this.showAlerts = false;
    this.showHistory = false;
    this.historyDetail = null;
    this.historyDetailId = null;
    this.scheduleLoadingSteps();

    this.monitoringService.getMonitoring(this.companyName, this.companyCacheKey, forceRefresh).subscribe({
      next: (res) => {
        this.clearLoadingStepTimers();
        this.data = res;
        this.loadedCompanyName = this.companyName;
        if (this.companyCacheKey) {
          this.monitoringService.cacheMonitoring(this.companyCacheKey, res);
        }
        this.syncAlerts();
        this.isLoading = false;
      },
      error: (error) => {
        this.clearLoadingStepTimers();
        if (error instanceof TimeoutError) {
          this.errorMessage = 'Analysis timed out (20 min). The LLM pipeline may be under load — please retry.';
        } else if (error?.status === 404) {
          this.emptyMessage = `No recent articles found for ${this.companyName}.`;
        } else {
          this.errorMessage = 'Monitoring could not fetch data. Please try again.';
        }
        this.isLoading = false;
      },
    });
  }

  refresh(): void {
    this.fetch(true);
  }

  exportPdf(): void {
    if (!this.data) return;

    this.exportingPdf = true;

    this.monitoringService.exportPdf(this.companyName, this.data).subscribe({
      next: (blob) => {
        this.exportingPdf = false;
        const date = new Date().toISOString().slice(0, 10);
        const sanitized = this.companyName.replace(/[^a-zA-Z0-9\-_]/g, '_').replace(/_+/g, '_').toLowerCase();
        const filename = `monitoring-report_${sanitized}_${date}.pdf`;
        this.downloadFile(blob, filename);
      },
      error: () => {
        this.exportingPdf = false;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Failed to export PDF. Please try again.',
          'Export Error',
        );
      },
    });
  }

  private downloadFile(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  openAlerts(): void {
    this.showSwot = false;
    this.showHistory = false;
    this.showAlerts = true;
    this.activeAlertFilter = 'all';
    this.syncAlerts();
  }

  closeAlerts(): void {
    this.showSwot = false;
    this.showAlerts = false;
    this.expandedAlertIndex = null;
  }

  openSwot(): void {
    this.showSwot = true;
    this.showAlerts = false;
    this.showHistory = false;
  }

  closeSwot(): void {
    this.showSwot = false;
  }

  openHistory(): void {
    this.showSwot = false;
    this.showAlerts = false;
    this.showHistory = true;
    this.historyDetail = null;
    this.historyDetailId = null;
    this.loadHistoryList();
  }

  closeHistory(): void {
    this.showHistory = false;
    this.historyDetail = null;
    this.historyDetailId = null;
  }

  onBackClick(): void {
    if (this.showSwot) { this.closeSwot(); return; }
    if (this.showAlerts) { this.closeAlerts(); return; }
  }

  loadHistoryList(): void {
    if (!this.companyName) return;

    this.historyLoading = true;
    this.historyError = null;

    this.monitoringHistoryService.getHistory(this.companyName).subscribe({
      next: (list) => {
        this.historyList = list;
        this.historyLoading = false;
      },
      error: () => {
        this.historyError = 'Could not load report history. Please try again.';
        this.historyLoading = false;
      },
    });
  }

  viewHistoryEntry(id: number): void {
    this.historyDetailLoading = true;
    this.historyDetailId = id;

    this.monitoringHistoryService.getHistoryDetail(id).subscribe({
      next: (detail) => {
        this.historyDetail = detail;
        this.historyDetailLoading = false;
      },
      error: () => {
        this.historyDetailLoading = false;
        this.historyDetailId = null;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Failed to load this report. Please try again.',
          'History Error',
        );
      },
    });
  }

  backToHistoryList(): void {
    this.historyDetail = null;
    this.historyDetailId = null;
  }

  exportHistoryPdf(id: number): void {
    this.exportingHistoryPdf = id;

    this.monitoringHistoryService.exportHistoryPdf(id).subscribe({
      next: (blob) => {
        this.exportingHistoryPdf = null;
        const entry = this.historyList.find(e => e.id === id);
        const dateSrc = entry?.generated_at ?? this.historyDetail?.generated_at ?? new Date().toISOString();
        const date = dateSrc.slice(0, 10);
        const sanitized = this.companyName.replace(/[^a-zA-Z0-9\-_]/g, '_').replace(/_+/g, '_').toLowerCase();
        this.downloadFile(blob, `monitoring-report_${sanitized}_${date}.pdf`);
      },
      error: () => {
        this.exportingHistoryPdf = null;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'Failed to export PDF. Please try again.',
          'Export Error',
        );
      },
    });
  }

  get historyRiskAlertCount(): number {
    return (this.historyDetail?.alerts ?? []).filter(a => a.type.toLowerCase() === 'risk').length;
  }

  get historyOppAlertCount(): number {
    return (this.historyDetail?.alerts ?? []).filter(a => a.type.toLowerCase() === 'opportunity').length;
  }

  riskClassFor(level: string | undefined | null): string {
    switch (level) {
      case 'Critical': return 'badge-risk-critical';
      case 'High': return 'badge-risk-high';
      case 'Low': return 'badge-risk-low';
      default: return 'badge-risk-medium';
    }
  }

  applyAlertFilter(filter: AlertFilter): void {
    this.activeAlertFilter = filter;
    const raw = this.data?.alerts ?? [];
    const alerts = this.buildAlerts(filter === 'all' ? raw : raw.filter(a => a.type.toLowerCase() === filter));
    this.filteredAlerts = alerts;
    this.expandedAlertIndex = null;
  }

  toggleAlert(index: number): void {
    this.expandedAlertIndex = this.expandedAlertIndex === index ? null : index;
  }

  nextPage(): void {
    const total = this.data?.source_articles?.length ?? 0;
    if ((this.sourcePage + 1) * 3 < total) this.sourcePage++;
  }

  prevPage(): void {
    if (this.sourcePage > 0) this.sourcePage--;
  }

  computeAlertCounts(): void {
    const alerts = this.data?.alerts ?? [];
    this.alertCounts.risk = alerts.filter(a => a.type.toLowerCase() === 'risk').length;
    this.alertCounts.opportunity = alerts.filter(a => a.type.toLowerCase() === 'opportunity').length;
    this.alertCounts.total = alerts.length;
  }

  get alertCount(): number {
    return this.data?.alerts?.length ?? 0;
  }

  get visibleSourceArticles(): ArticleResultDTO[] {
    const articles = this.data?.source_articles ?? [];
    return articles.slice(this.sourcePage * 3, this.sourcePage * 3 + 3);
  }

  get sourceRangeLabel(): string {
    const total = this.data?.source_articles?.length ?? 0;
    if (total === 0) return '0/0';
    const start = this.sourcePage * 3 + 1;
    const end = Math.min((this.sourcePage + 1) * 3, total);
    return `${start}\u2013${end}/${total}`;
  }

  get riskClass(): string {
    return this.riskClassFor(this.data?.analysis?.risk_level);
  }

  get stressRatio(): number {
    const signals = this.data?.signal_count ?? 0;
    const stressSignals = this.data?.stress_signal_count ?? 0;
    if (signals <= 0) {
      return 0;
    }
    return Math.max(0, Math.min(1, stressSignals / signals));
  }

  get waveformStyle(): string {
    const ratio = this.stressRatio;
    const duration = (3 - ratio * 2).toFixed(1);
    const opacity = (0.55 + ratio * 0.35).toFixed(2);
    return `--wave-dur: ${duration}s; --wave-opacity: ${opacity};`;
  }

  get formattedTimestamp(): string {
    if (!this.data?.generated_at) return '';
    return new Date(this.data.generated_at).toLocaleString('en-US', {
      year: 'numeric', month: 'short', day: '2-digit',
      hour: '2-digit', minute: '2-digit',
    });
  }

  /**
   * Only auto-loads when a report is already cached (instant, no pipeline call).
   * Without a cache, we show the landing choice instead of forcing the expensive
   * pipeline just because the tab was opened — the user picks Run or History.
   */
  private tryAutoLoad(): void {
    if (!this.initialized || !this.companyName || this.loadedCompanyName === this.companyName || this.isLoading) {
      return;
    }

    if (this.monitoringService.getCachedMonitoring(this.companyCacheKey)) {
      this.fetch();
    }
  }

  get showLanding(): boolean {
    return !this.isLoading && !this.data && !this.errorMessage && !this.emptyMessage;
  }

  private loadCompanyFromRoute(): void {
    const routeCompanyId = this.route.snapshot.paramMap.get('id');
    if (!routeCompanyId || this._companyId) {
      return;
    }

    this.routeCompanyId = routeCompanyId;
    this.isLoading = true;
    this.errorMessage = null;
    this.emptyMessage = null;

    this.companyService.getCompany(Number(routeCompanyId)).subscribe({
      next: (company) => {
        const resolvedName = (company?.name ?? company?.companyName ?? '').trim();
        if (!resolvedName) {
          this.errorMessage = 'Monitoring could not resolve the company name. Please try again.';
          this.isLoading = false;
          return;
        }

        this._companyId = routeCompanyId;
        this.isLoading = false;
        this.companyName = resolvedName;
      },
      error: () => {
        this.errorMessage = 'Monitoring could not resolve the company. Please try again.';
        this.isLoading = false;
      },
    });
  }

  private syncAlerts(): void {
    this.computeAlertCounts();
    this.applyAlertFilter(this.activeAlertFilter);
  }

  buildAlerts(alerts: AlertDTO[]): AlertDTO[] {
    return alerts.map(alert => ({
      ...alert,
      recommendation: this.getRecommendation(alert.type, alert.severity),
    }));
  }

  private getRecommendation(type: string, severity: string): string {
    const t = type.toLowerCase();
    if (t === 'risk') {
      if (severity === 'high') return 'Escalate to investment committee before next scheduled meeting. Prepare a written memo detailing exposure, mitigants, and recommended next steps.';
      if (severity === 'medium') return 'Monitor closely over the next two reporting cycles. Assign an analyst to track developments and flag any escalation triggers.';
      if (severity === 'watch') return 'Flag for weekly review — no immediate action required, but log in the risk register for visibility.';
    }
    if (t === 'opportunity') {
      if (severity === 'high') return 'Prioritize due diligence — assign a deal lead this week. Commission initial market and legal assessments.';
      if (severity === 'medium') return 'Add to watchlist and track confirming signals. Prepare a preliminary opportunity memo for the next investment meeting.';
      if (severity === 'watch') return 'Note for next pipeline review. Gather additional context before making a go/no-go call.';
    }
    return '';
  }

  private get companyCacheKey(): string {
    return this._companyId || this.routeCompanyId || this.companyName;
  }

  ngOnDestroy(): void {
    this.clearLoadingStepTimers();
  }

  private scheduleLoadingSteps(): void {
    this.clearLoadingStepTimers();
    // After ~4 s the first batch of articles should be fetched and Stage 1 starts
    this.loadingStepTimers.push(setTimeout(() => { this.loadingStep = 2; }, 4000));
    // After ~20 s Stage 1 is likely done and Stage 2 synthesis is running
    this.loadingStepTimers.push(setTimeout(() => { this.loadingStep = 3; }, 20000));
  }

  private clearLoadingStepTimers(): void {
    this.loadingStepTimers.forEach(t => clearTimeout(t));
    this.loadingStepTimers = [];
  }
}
