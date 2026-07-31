import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-import-wizard-stepper',
  templateUrl: './import-wizard-stepper.component.html',
  styleUrls: ['./import-wizard-stepper.component.css'],
})
export class ImportWizardStepperComponent implements OnInit {
  @Input() steps: any[] = [];
  @Input() active: number = 0;
  @Output() stepChanged = new EventEmitter();

  constructor() {}

  ngOnInit() {}

  onClickHandler($event: number) {
    this.stepChanged.emit(this.steps[$event]);
  }
}
