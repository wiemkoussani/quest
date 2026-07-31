export class State {
  show: boolean = false;
  disabledFundTotalColumn: boolean;
  disabledBarChart: boolean;
  disabledGlobalPortfolioChart: boolean;
  disabledCutOffDate: boolean = true;
  disabledMoveRight: boolean = true;
  disabledMoveLeft: boolean = true;
  isMCPorFti: boolean = false;
  isMCPOrFtiOrIandPOrRedMedOrCdg: boolean = false;

  constructor() {
    this.disabledCutOffDate = true;
  }
}
