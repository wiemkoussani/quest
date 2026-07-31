import { Component, Input, OnInit } from '@angular/core';
import { SortMeta } from 'primeng/api';
import { TableDirective } from '../../quest-table/directives';

@Component({
  selector: 'q-groupByIcon',
  templateUrl: './group-by-icon.component.html',
  styleUrls: ['./group-by-icon.component.css'],
})
export class GroupByIconComponent implements OnInit {
  @Input() field: string;

  selected: boolean = false;

  constructor(public tableDirective: TableDirective) {
    this.tableDirective.sortEventSource.asObservable().subscribe((sortMeta: SortMeta) => this.updateSortState());
  }

  ngOnInit() {
    this.updateSortState();
  }

  updateSortState() {
    this.selected = this.tableDirective.isGroupedBy(this.field);
  }
}
