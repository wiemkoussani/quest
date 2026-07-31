export class VisitHistory {
  id: number;
  date: Date;
  visits: string;
  madeBy: string = '';
  dueDiligence: string;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    this.date = data.date;
    this.visits = data.visitQues;
    if (data.madeBy != null) {
      data.madeBy.map((name) => {
        if (data.madeBy.indexOf(name) == 0) {
          this.madeBy += name.name;
        } else {
          this.madeBy += `, ${name.name}`;
        }
      });
    }
    this.dueDiligence = data.dueDilMon;
  }
}
