export class ExitTerm {
  asOfDate: Date;
  currency: any;
  documents: any;
  exitCharacteristics: Text;
  exitType: any;
  id: number;
  multipleEbitda: number;
  multipleSales: number;
  netDebt: number;
  netEquity: number;
  netIncome: number;
  numberOfEmployees: number;
  totalAssets: number;
  withholdingTax: number;
  salaries: number;
  /** multiples common fields **/
  sales: number;
  priceEarning: number;
  priceToBook: number;
  postmoneyEval: number;
  premoneyEval: number;
  multipleComment: string; //comments

  constructor() {
    this.documents = [];
  }
}
