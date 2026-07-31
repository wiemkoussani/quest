import { Fund } from './fund';

export class FundName {
  id: number;
  name: string;
  shortName: string;
  currency: string;
  subFunds: any;

  constructor() {}

  fromFund(fund: Fund): FundName {
    let fname: FundName;
    fname = new FundName();
    fname.id = fund.id;
    fname.name = fund.name;
    fname.shortName = fund.name;
    fname.subFunds = fund.subFunds;
    fname.currency = fund.currency.name;
    return fname;
  }
}
