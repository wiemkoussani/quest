export class PageQuery {
  pageNumber: number;
  pageSize: number;
  first: number;
  sortField?: string;
  sortOrder?: number;
  groupByField?: string;
  searchTerm?: string;
  contactType?: string;
  constructor(pageNumber: number, pageSize: number, first: number) {
    this.pageNumber = pageNumber;
    this.pageSize = pageSize;
    this.first = first;
  }

  setFields(sortField, sortOrder, groupByField, searchTerm) {
    this.sortField = sortField;
    this.sortOrder = sortOrder;
    this.groupByField = groupByField;
    this.searchTerm = searchTerm;
  }
}
