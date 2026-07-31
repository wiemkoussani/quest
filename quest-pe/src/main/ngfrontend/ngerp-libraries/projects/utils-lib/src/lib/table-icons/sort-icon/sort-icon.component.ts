import { Component, Input, OnInit } from '@angular/core';
import { SortMeta } from 'primeng/api';
import { TableDirective } from '../../quest-table/directives';

@Component({
  selector: 'q-sortIcon',
  templateUrl: './sort-icon.component.html',
  styleUrls: ['./sort-icon.component.css'],
})
export class SortIconComponent implements OnInit {
  @Input() field: string;

  sortOrder: number = 0;

  constructor(public tableDirective: TableDirective) {
    this.tableDirective.sortEventSource.asObservable().subscribe((sortMeta: SortMeta) => this.updateSortState());
  }

  ngOnInit() {
    this.updateSortState();
  }

  updateSortState() {
    this.sortOrder = this.tableDirective.isSortedBy(this.field) ? this.tableDirective.sortOrder : 0;
  }
}
