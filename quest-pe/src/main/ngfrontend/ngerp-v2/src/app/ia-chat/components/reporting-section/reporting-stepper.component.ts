import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-reporting-stepper',
  templateUrl: './reporting-stepper.component.html',
  styleUrl: './reporting-stepper.component.css',
})
export class ReportingStepperComponent {
  @Input() activePhase: number = 1;

  readonly steps = [
    { n: 1, label: 'Subject' },
    { n: 2, label: 'Outline' },
    { n: 3, label: 'Template' },
    { n: 4, label: 'Generate' },
  ];
}
