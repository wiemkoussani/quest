import { CompanyName } from '../../esg/models/company-name';
import { FundName, Parameter, Currency } from 'models-lib';
import { ReceivableType } from 'src/app/parameters/models/receivable-type';

export class ReceivableParameters {
  companies: CompanyName[];
  funds: FundName[];
  beneficiaries: any[];
  lenders: any[];
  fundShareholdersAndCompanies: any[];
  receivableTypes: Parameter[];
  payableTypes: Parameter[];
  receivableTypesObj: ReceivableType[];
  payableTypesObj: ReceivableType[];
  countries: any[];
  currencies: Currency[];
  payablesAndReceivablesTypes: any[];
  constructor() {
    this.companies = [];
    this.funds = [];
    this.fundShareholdersAndCompanies = [];
    this.receivableTypes = [];
    this.payableTypes = [];
    this.countries = [];
    this.currencies = [];
    this.receivableTypesObj = [];
    this.payableTypesObj = [];
    this.payablesAndReceivablesTypes = [];
  }
}
