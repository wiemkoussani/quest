import { Component } from '@angular/core';
import { Observable } from 'rxjs';
import { ReportingPhase, ReportingStateService } from './reporting-state.service';
import { AiReportingService } from '../../services/ai-reporting.service';

@Component({
  selector: 'app-reporting-section',
  templateUrl: './reporting-section.component.html',
  styleUrl: './reporting-section.component.css',
  providers: [ReportingStateService],
})
export class ReportingSectionComponent {
  readonly phase$: Observable<ReportingPhase>;
  showHome = true;
  openingReport = false;

  constructor(
    public readonly state: ReportingStateService,
    private readonly api: AiReportingService
  ) {
    this.phase$ = state.phase$;
  }

  startNewReport(): void {
    this.state.goToPhase(1);
    this.showHome = false;
  }

  /** Reopen a saved report from the history grid: load its html, then jump to the editor. */
  openSavedReport(id: number): void {
    if (this.openingReport) return;
    this.openingReport = true;
    this.api.getReport(id).subscribe({
      next: (report) => {
        this.state.openSavedReport(report);
        this.showHome = false;
        this.state.goToPhase(4);
        this.openingReport = false;
      },
      error: () => {
        this.openingReport = false;
      },
    });
  }

  backToHome(): void {
    this.showHome = true;
    this.state.goToPhase(1);
  }

  goPreviousPhase(): void {
    const current = this.state.phase;

    // Template-fill is its OWN flow — Subject/upload (1) → Generate (4), where Generate holds the
    // mark review and then the filled result. It must not fall back into the from-scratch step
    // ladder (Outline/Template-picker), which is what sent the user to use-case-1 template selection.
    if (this.state.isTemplateMode) {
      if (current === 4 && this.state.templateFilledView) {
        this.state.setTemplateFilledView(false); // filled result → back to the mark review (same phase)
      } else {
        this.state.goToPhase(1); // mark review → back to the subject/upload page
      }
      return;
    }

    // From-scratch flow: plain step-back through Subject → Outline → Template → Generate.
    if (current > 1) {
      this.state.goToPhase((current - 1) as 1 | 2 | 3 | 4);
    }
  }
}
