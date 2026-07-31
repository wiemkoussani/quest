import { ComparatorChart } from './comparator-chart';
import { PortalComparatorBloc } from './Portal-comparator-bloc';
import { FundName } from 'models-lib';
import { CompanyName } from 'src/app/esg/models/company-name';

export class ComparatorConfiguration {
  id: number;
  name: string;
  type: string;
  companies: CompanyName[];
  funds: FundName[];
  countries: number[];
  sectorsGICS: number[];
  blocs: PortalComparatorBloc[];
  filteredCompanies: CompanyName[];
  chartConfiguration: ComparatorChart;

  constructor() {
    this.companies = [];
    this.countries = [];
    this.sectorsGICS = [];
    this.blocs = [];
    this.filteredCompanies = [];
    this.chartConfiguration = new ComparatorChart();
  }
}
