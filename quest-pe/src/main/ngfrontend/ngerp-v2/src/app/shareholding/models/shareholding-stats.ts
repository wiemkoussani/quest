export class ShareholdingStats {
  id: number;
  shareCapital: number;
  totalNbOfShares: number;
  nominalValue: number;
  remainingNumberOfshares: number;
  company: any;
  numberOfBoardSeats: number;
  ekuityCapitalAtTheBoardOfDirectors: number;
  shareholding: number;

  constructor() {
    this.shareCapital = 0;
    this.totalNbOfShares = 0;
    this.nominalValue = 0;
    this.remainingNumberOfshares = 0;
    this.numberOfBoardSeats = 0;
    this.ekuityCapitalAtTheBoardOfDirectors = 0;
    this.shareholding = 0;
  }
}
