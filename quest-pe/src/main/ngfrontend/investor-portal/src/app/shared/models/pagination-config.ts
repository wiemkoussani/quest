export class PaginationConfig {
  currentPage: number = 1;
  numberOfPages: number;
  _totalRecords: number;
  _rowsPerPage: number = 20;

  set totalRecords(tr: number) {
    this._totalRecords = tr;
    this.numberOfPages = Math.ceil(tr / this._rowsPerPage);
  }

  set rowsPerPage(rpp: number) {
    this._totalRecords = rpp;
    this.numberOfPages = Math.ceil(this._totalRecords / rpp);
  }

  get totalRecords() {
    // console.log(this._totalRecords);
    return this._totalRecords;
  }

  get rowsPerPage() {
    //   console.log(this._rowsPerPage);
    return this._rowsPerPage;
  }
}
