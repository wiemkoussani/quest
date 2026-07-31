export class Financial {
  entrySales: number;
  entryEbitda: number;
  entryEquity: number;
  entryDebt: number;
  entryAssets: number;
  entryEmployees: number;
  exitSales: number;
  exitEbitda: number;
  exitEquity: number;
  exitDebt: number;
  exitAssets: number;
  exitEmployees: number;
  multipleEbitda: number;
  pe: number;
  pb: number;

  constructor() {}

  convert(data: any) {
    this.entrySales = data.financialsasAtEntry.sales;
    this.entryEbitda = data.financialsasAtEntry.ebitda;
    this.entryEquity = data.financialsasAtEntry.netEquity;
    this.entryDebt = data.financialsasAtEntry.netDebt;
    this.entryAssets = data.financialsasAtEntry.totalAssets;
    this.entryEmployees = data.financialsasAtEntry.numberOfEmployees;
    this.exitSales = data.financialsasOfDateExit.sales;
    this.exitEbitda = data.financialsasOfDateExit.ebitda;
    this.exitEquity = data.financialsasOfDateExit.netEquity;
    this.exitDebt = data.financialsasOfDateExit.netDebt;
    this.exitAssets = data.financialsasOfDateExit.totalAssets;
    this.exitEmployees = data.financialsasOfDateExit.numberOfEmployees;
    this.multipleEbitda = data.multipleEbitda;
    this.pe = data.priceEarning;
    this.pb = data.priceToBook;
  }
}
