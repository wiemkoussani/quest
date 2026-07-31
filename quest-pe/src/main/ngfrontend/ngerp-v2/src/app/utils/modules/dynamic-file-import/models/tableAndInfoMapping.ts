export class TableAndInfoMapping {
  tableColumnsMapping: { columnName: string; fieldAccessor: string }[];
  infoMapping: { fieldName: string; fieldAccessor: any }[];

  constructor(
    tableColumnsMapping: { columnName: string; fieldAccessor: string }[],
    infoMapping: { fieldName: string; fieldAccessor: any }[],
  ) {
    this.tableColumnsMapping = tableColumnsMapping;
    this.infoMapping = infoMapping;
  }
}
