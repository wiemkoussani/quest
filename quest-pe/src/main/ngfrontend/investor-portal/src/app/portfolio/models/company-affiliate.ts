export class CompanyAffiliate {
  id: number;
  name: string;
  hold: number;
  activity: string;
  boardReps: string = '';

  constructor() {}

  convertToAffiliate(data: any) {
    this.id = data.id;
    if (data.name != null) {
      this.name = data.name.name;
    }
    this.hold = data.hold;
    data.boardRepresentatives.map((rep) => {
      if (data.boardRepresentatives.indexOf(rep) == 0) {
        this.boardReps += rep.name;
      } else {
        this.boardReps += `, ${rep.name}`;
      }
    });
    this.activity = data.activity;
  }
}
