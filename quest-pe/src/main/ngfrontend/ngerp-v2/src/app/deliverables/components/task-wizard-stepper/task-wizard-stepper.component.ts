import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-task-wizard-stepper',
  templateUrl: './task-wizard-stepper.component.html',
  styleUrls: ['./task-wizard-stepper.component.css'],
})
export class TaskWizardStepperComponent implements OnInit {
  @Input() steps: any[] = [];
  @Input() active: number = 0;
  @Output() stepChanged = new EventEmitter();

  constructor() {}

  ngOnInit() {}

  onClickHandler($event: number) {
    this.stepChanged.emit(this.steps[$event]);
  }
}
