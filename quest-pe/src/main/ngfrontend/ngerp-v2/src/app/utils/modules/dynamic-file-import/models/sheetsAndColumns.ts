export class SheetsAndColumns {
  sheets: string[];
  columns: Map<string, string[]>;

  constructor() {
    this.sheets = [];
    this.columns = new Map<string, string[]>();
  }
}
