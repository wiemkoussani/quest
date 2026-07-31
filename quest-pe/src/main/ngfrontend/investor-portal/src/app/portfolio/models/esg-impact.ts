export class Impact {
  nbOfEmployees: number;
  nbOfWomenEmployees: number;
  year: number;

  constructor() {}

  convert(data: any) {
    this.nbOfEmployees = data.nbOfEmployees;
    this.nbOfWomenEmployees = data.nbOfEmployedWomen;
    this.year = data.year;
  }
}
