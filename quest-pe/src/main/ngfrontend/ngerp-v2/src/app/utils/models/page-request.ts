export class PageRequest {
  pageNumber: number;
  pageSize: number;
  sortParameter?: string;

  constructor(pageNumber: number, pageSize: number, sortParam?: string) {
    this.pageNumber = pageNumber;
    this.pageSize = pageSize;
    this.sortParameter = sortParam;
  }
}
