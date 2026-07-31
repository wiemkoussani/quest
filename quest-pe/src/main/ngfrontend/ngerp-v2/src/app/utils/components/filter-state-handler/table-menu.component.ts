import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-table-menu',
  templateUrl: './table-menu.component.html',
  styleUrls: ['./table-menu.component.css'],
})
export class TableMenuComponent {
  _counter = 0;
  _isButtonHidden = false;
  @Input() demoFilterId?: string;
  @Input() speedDialId?: string;
  @Input() set filterCounter(count: number) {
    this._counter = count;
  }
  @Input() items: any[] = [];
  _totalFilterStatusAppear = false;
  @Input() _filterElements: any[];
  @Input() set filterElements(filterElements: any[]) {
    this._filterElements = filterElements;
  }

  @Input() set isButtonHidden(isButtonHidden: boolean) {
    this._isButtonHidden = isButtonHidden;
  }

  @Output() filterButtonClick = new EventEmitter();
  @Input() tableMenuClass = '';

  public hideFilterStatus() {
    this._totalFilterStatusAppear = false;
  }

  showFilterStatus() {
    this._totalFilterStatusAppear = true;
  }
}
