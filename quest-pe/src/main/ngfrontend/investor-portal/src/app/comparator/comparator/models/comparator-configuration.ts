import { PortalComparatorBloc } from './Portal-comparator-bloc';

export class ComparatorConfiguration {
  id: number;
  name: string;
  type: string;
  companies: any[];
  countries: number[];
  financialSectors: any[];
  sectorsGICS: number[];
  funds: any[];
  financialComparisonParameters: PortalComparatorBloc[];
  filteredCompanies: any[];
  xValues: number[];
  yValues: number[];
  xTitle: string;
  yTitle;

  constructor() {
    this.companies = [];
    this.countries = [];
    this.financialSectors = [];
    this.sectorsGICS = [];
    this.funds = [];
    this.financialComparisonParameters = [];
    this.filteredCompanies = [];
    this.xValues = [];
    this.yValues = [];
  }
}
