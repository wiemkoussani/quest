export class MetricListFilter {
  companies: any[];
  categories: any[];

  constructor(filterValue) {
    if (filterValue !== null) {
      this.companies = filterValue.companies;
      this.categories = filterValue.categories;
    }
  }
}
