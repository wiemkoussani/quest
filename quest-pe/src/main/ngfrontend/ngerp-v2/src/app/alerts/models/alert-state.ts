export class AlertState {
  isGlobal: boolean;
  filterOn: boolean;
  filterMode: boolean;
  isValidCombination: boolean;
  submitted: boolean;

  constructor() {
    this.isValidCombination = true;
  }
}
