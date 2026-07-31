export class Certification {
  id: number;
  name: string;
  year: number;
  futureYear: number;
  planned: boolean;

  constructor() {}

  convert(data: any) {
    this.id = data.id;
    this.name = data.name;
    this.year = data.year;
    this.futureYear = data.futureYear;
    this.planned = data.planned;
  }
}
