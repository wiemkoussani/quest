import { Table } from 'primeng/table';
import { Subject } from 'rxjs';

export class TableFilterConfig {
  table: Table;
  collection: any[];
  filterFields: string[];
  tableObservable: Subject<Table> = new Subject();
  tableValuesObservable: Subject<any[]> = new Subject();
  constructor() {
    this.collection = [];
    this.filterFields = [];
  }

  public setConfig(table: Table, arrayModel: any, fields: string[]) {
    this.table = table;
    this.collection = arrayModel;
    this.filterFields = fields;
    this.tableObservable.next(table);
  }
}
