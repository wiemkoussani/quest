export class Company {
  id: number;
  name: string;
  sectors: any[];
  countries: any[];
  office: any;
  description: string;
  funds: any[];
  sector: any[] = [];
  groupIndustry: any[] = [];
  industry: any[] = [];
  subIndustry: any[] = [];
  constructor() {
    this.countries = [];
    this.sectors = [];
    this.funds = [];
  }
}
