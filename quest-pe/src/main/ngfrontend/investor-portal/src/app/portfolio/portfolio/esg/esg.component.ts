import { Component, OnInit, Output, EventEmitter, ViewChild } from '@angular/core';
import { EsgEntity } from '../../models/esg-entity';
import { Impact } from '../../models/esg-impact';
import { Table } from 'primeng/table';

@Component({
  selector: 'app-esg',
  templateUrl: './esg.component.html',
  styleUrls: ['./esg.component.css'],
})
export class EsgComponent implements OnInit {
  @ViewChild('actionsTable', { static: true }) table: Table;
  @Output() paginationEvent: EventEmitter<any> = new EventEmitter();
  esg: EsgEntity = new EsgEntity();
  impacts: Impact[] = [];
  totalRecords: number;
  nbOfRows: number = 5;

  constructor() {}

  ngOnInit() {}

  onPageChange(event) {
    this.paginationEvent.emit(event.first / this.nbOfRows + 1);
  }
}
