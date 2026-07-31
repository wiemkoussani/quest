export class RiskRating {
  id: number;
  name: string;
  levelatEntry: string;
  exitLevel: string;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    this.name = data.name;
    if (data.entryLevel != null) {
      this.levelatEntry = data.entryLevel.value;
    }
    if (data.currExitLevel) {
      this.exitLevel = data.currExitLevel.value;
    }
  }
}
