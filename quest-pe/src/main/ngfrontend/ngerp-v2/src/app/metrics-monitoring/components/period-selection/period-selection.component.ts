import { Component, OnInit, Output } from '@angular/core';
import { Window } from 'window-lib';

@Component({
  selector: 'app-period-selection',
  templateUrl: './period-selection.component.html',
  styleUrls: ['./period-selection.component.css'],
})
export class PeriodSelectionComponent extends Window implements OnInit {
  associatedPeriod: string[] = [];
  @Output() selectedPeriods: any[] = [];
  constructor() {
    super();
  }

  ngOnInit() {
    this.associatedPeriod = ['Month', 'Quarter', 'Half year', 'Annual'];
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.dataChangeEvent.emit(this.selectedPeriods);
    this.closeEvent.emit();
  }
}
