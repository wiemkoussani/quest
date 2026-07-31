export class DocumentsFilter {
  funds: string[] = [];
  categories: string[] = [];
  years: number[] = [];

  constructor() {
    this.funds = [];
    this.categories = [];
    this.years = [];
  }
}
