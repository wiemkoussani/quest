import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { UntypedFormBuilder, FormControl, FormGroup } from '@angular/forms';
import { MONTHS } from '../../../../models/time-sheet.config';
import { TimeSheetService } from '../../../../services/time-sheet.service';
import { tap } from 'rxjs/operators';
import { PositionsEnum } from '../charts.component';
import { isNil } from 'lodash';
import { ComparatorConstants } from 'src/app/portfolio/models/comparator-constants';

@Component({
  selector: 'app-filter',
  templateUrl: './filter.component.html',
  styleUrls: ['./filter.component.css'],
})
export class FilterComponent implements OnInit, OnChanges {
  @Input() withPosition: boolean = false;
  @Input() position: PositionsEnum;
  @Output() filterChanged: EventEmitter<any> = new EventEmitter<any>();
  months = MONTHS;
  @Input() parameters: any = {};

  form: FormGroup = this.fb.group({
    months: [[]],
    collaboratorList: [[]],
    positions: [[]],
    year: [],
  });

  collaborators: any[] = [];
  positions: any[];
  years: any[] = [];
  filterYear: any;

  constructor(private fb: UntypedFormBuilder, private timeSheetService: TimeSheetService) {}
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['parameters']?.currentValue != null) {
      if (!isNil(this.position)) {
        if (this.position == PositionsEnum.DEAL_MANAGERS) this.collaborators = this.parameters.dealManagers;
        else if (this.position == PositionsEnum.ASSOCIATES) {
          this.parameters.analysts.map((user) => this.collaborators.push(user));
          this.parameters.associates.map((user) => this.collaborators.push(user));
        }
      } else
        this.collaborators = [
          ...this.parameters.dealManagers,
          ...this.parameters.analysts,
          ...this.parameters.associates,
        ];
    }
  }

  ngOnInit() {
    this.years = ComparatorConstants.YEARS;
    this.filterYear = this.years.find((elt) => elt.label == new Date().getFullYear());
    if (this.withPosition) {
      this.form.addControl('positions', new FormControl([]));
    }

    this.form.valueChanges
      .pipe(
        tap((value) => {
          this.filterChanged.emit(this.convert(value));
        }),
      )
      .subscribe();
  }

  changeSuggestions() {
    console.log(this.form.value.positions);
    this.collaborators = [];
    this.form.patchValue({ collaboratorList: [] });
    this.form.value.positions.map((position) => {
      if (position.value == 'Deal Managers') {
        this.parameters.dealManagers.map((dm) => this.collaborators.push(dm));
      }
      if (position.value == 'Analysts') this.parameters.analysts.map((dm) => this.collaborators.push(dm));
      if (position.value == 'Associates') this.parameters.associates.map((dm) => this.collaborators.push(dm));
    });
    if (this.form.value.positions.length == 0)
      this.collaborators = [
        ...this.parameters.dealManagers,
        ...this.parameters.analysts,
        ...this.parameters.associates,
      ];
  }

  convert(value) {
    let filter: any = {};
    filter.months = value.months;
    filter.collaboratorList = [];
    filter.year = isNil(value.year) ? new Date().getFullYear() : +value.year.value;
    value.collaboratorList.map((user) => {
      filter.collaboratorList.push(user.id);
    });
    filter.positions = [];
    value.positions.map((p) => filter.positions.push(p.id));
    return filter;
  }
}
