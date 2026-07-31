export class TableOperationsConfig {
  index: number;
  data: any[] = [];
  entryTable: any[] = [];

  constructor(index: number, data: any[], entryTable: any[]) {
    this.index = index;
    this.data = data;
    this.entryTable = entryTable;
  }
  updateTable(transform?: (any) => any): any[] {
    let result: any[] = [];
    if (transform) this.data.map((o) => transform(o));
    if (this.index > 0) result = [...this.entryTable.slice(0, this.index)];
    this.data.map((elt) => {
      result.push(elt);
    });
    return result;
  }
}
