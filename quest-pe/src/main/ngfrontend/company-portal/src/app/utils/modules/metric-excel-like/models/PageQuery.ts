export class PageQuery {
  pageNumber: number;
  pageSize: number;
  sortParam?: any;
  first: number;

  constructor(pageNumber: number, pageSize: number, first: number) {
    this.pageNumber = pageNumber;
    this.pageSize = pageSize;
    this.first = first;
  }
}
