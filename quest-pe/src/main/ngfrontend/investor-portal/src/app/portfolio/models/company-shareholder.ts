export class CompanyShareholder {
  id: number;
  name: string;
  type: string;
  date: Date;
  nbShares: number;
  holds: number;

  constructor() {}

  convertToShareholder(data: any) {
    this.id = data.id;
    if (data.shareholder != null) {
      this.name = data.shareholder.name;
    } else {
      this.name = 'Other Shareholder';
    }
    if (data.type != null) {
      this.type = data.type.value;
    }
    this.date = data.date;
    this.nbShares = data.sharesCount;
    this.holds = data.hold;
  }
}
