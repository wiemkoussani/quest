export class ContactState {
  filterOn: boolean;
  isDataFiltered: boolean;
  isCrmContact: boolean;
  tableMode: boolean;
  submitted: boolean;

  constructor() {
    this.tableMode = true;
  }
}
