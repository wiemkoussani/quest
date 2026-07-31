import { Component, OnInit } from '@angular/core';
import { ReportingStateService } from './reporting-state.service';
import { ReportTemplate, REPORT_TEMPLATES } from './models/template.model';

@Component({
  selector: 'app-phase-template',
  templateUrl: './phase-template.component.html',
  styleUrl: './phase-template.component.css',
})
export class PhaseTemplateComponent implements OnInit {
  templates: ReportTemplate[] = REPORT_TEMPLATES;
  selectedTemplate: ReportTemplate | null = null;
  currentIndex = 0;

  constructor(private reportingState: ReportingStateService) {}

  ngOnInit(): void {
    // Load previously selected template if exists
    if (this.reportingState.draft.templateId) {
      this.selectedTemplate =
        this.templates.find((t) => t.id === this.reportingState.draft.templateId) || null;
    }
  }

  selectTemplate(template: ReportTemplate): void {
    this.selectedTemplate = template;
    this.reportingState.setTemplate(template.id);
  }

  nextTemplate(): void {
    this.currentIndex = (this.currentIndex + 1) % (this.templates.length - 1);
  }

  prevTemplate(): void {
    this.currentIndex = (this.currentIndex - 1 + (this.templates.length - 1)) % (this.templates.length - 1);
  }

  getVisibleTemplates(): ReportTemplate[] {
    return [
      this.templates[this.currentIndex],
      this.templates[this.currentIndex + 1],
    ];
  }

  onContinue(): void {
    if (this.selectedTemplate) {
      this.reportingState.goToPhase(4);
    }
  }
}
