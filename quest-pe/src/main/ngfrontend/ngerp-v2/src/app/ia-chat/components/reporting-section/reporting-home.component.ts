import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { AiReportingService, SavedReportSummary } from '../../services/ai-reporting.service';

@Component({
  selector: 'app-reporting-home',
  templateUrl: './reporting-home.component.html',
  styleUrl: './reporting-home.component.css',
})
export class ReportingHomeComponent implements OnInit {
  @Output() newReport = new EventEmitter<void>();
  @Output() openReport = new EventEmitter<number>();

  recent: SavedReportSummary[] = [];
  loading = false;

  // Scaled-down live preview of each report's first page, keyed by report id. Loaded lazily so the
  // card grid (which lists reports without their html) stays light.
  previews = new Map<number, SafeHtml>();

  constructor(
    private readonly api: AiReportingService,
    private readonly sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    this.loadRecent();
  }

  loadRecent(): void {
    this.loading = true;
    this.api.listReports().subscribe({
      next: (reports) => {
        this.recent = reports;
        this.loading = false;
        reports.forEach((r) => this.loadPreview(r.id));
      },
      error: (err) => {
        console.error('Failed to load report history', err);
        this.recent = [];
        this.loading = false;
      },
    });
  }

  /** Fetches a report's html and stores it as sanitized markup for the card's preview iframe. */
  private loadPreview(id: number): void {
    this.api.getReport(id).subscribe({
      next: (report) => {
        this.previews.set(id, this.sanitizer.bypassSecurityTrustHtml(report.html || ''));
      },
      error: () => {
        // A failed preview just leaves the placeholder — it must not break the card grid.
      },
    });
  }

  onNewReport(): void {
    this.newReport.emit();
  }

  onOpen(report: SavedReportSummary): void {
    this.openReport.emit(report.id);
  }

  onDelete(report: SavedReportSummary, event: Event): void {
    event.stopPropagation();
    this.api.deleteReport(report.id).subscribe({
      next: () => {
        this.recent = this.recent.filter((r) => r.id !== report.id);
        this.previews.delete(report.id);
      },
      error: (err) => console.error('Failed to delete report', err),
    });
  }

  formatDate(iso: string): string {
    if (!iso) return '';
    const date = new Date(iso);
    if (isNaN(date.getTime())) return '';
    return date.toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' });
  }
}
