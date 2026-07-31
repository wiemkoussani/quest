export class ShareholderState {
  editMode: boolean;
  submitted: boolean;
  emptySharesCount: boolean;

  constructor() {
    this.editMode = false;
    this.submitted = false;
    this.emptySharesCount = false;
  }
}
