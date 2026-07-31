import { Component, Input, OnInit } from '@angular/core';
import { ScenarioPeriod } from '../../models/scenario-period';

@Component({
  selector: 'app-task-period-selection',
  templateUrl: './task-period-selection.component.html',
  styleUrls: ['./task-period-selection.component.css'],
})
export class TaskPeriodSelectionComponent implements OnInit {
  @Input() task: any;
  submitted: boolean = false;

  constructor() {}

  ngOnInit() {}

  setIdentifiers(event: ScenarioPeriod[]) {
    this.task.scenarioPeriods = event;
  }
}
