import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-reporting-layout',
  templateUrl: './reporting-layout.component.html',
  styleUrl: './reporting-layout.component.css',
})
export class ReportingLayoutComponent {
  @Input() activePhase: number = 1;
  @Output() back = new EventEmitter<void>();
  @Output() previous = new EventEmitter<void>();

  onBack(): void {
    this.back.emit();
  }

  onPrevious(): void {
    this.previous.emit();
  }
}
