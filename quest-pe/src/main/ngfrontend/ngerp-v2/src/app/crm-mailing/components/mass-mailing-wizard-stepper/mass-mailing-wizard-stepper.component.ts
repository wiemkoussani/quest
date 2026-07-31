import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-mass-mailing-wizard-stepper',
  templateUrl: './mass-mailing-wizard-stepper.component.html',
  styleUrls: ['./mass-mailing-wizard-stepper.component.css'],
})
export class MassMailingWizardStepperComponent implements OnInit {
  @Input() steps: any[] = [];
  @Input() active: number = 0;
  @Output() stepChanged = new EventEmitter();

  constructor() {}

  ngOnInit() {}

  onClickHandler($event: number) {
    this.stepChanged.emit(this.steps[$event]);
  }
}
