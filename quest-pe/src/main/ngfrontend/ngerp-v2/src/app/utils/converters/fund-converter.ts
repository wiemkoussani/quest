import { FundName } from 'models-lib';

export class FundConverter {
  toFundName(fund: any): FundName {
    let fundName: FundName = new FundName();
    fundName.id = fund.id;
    fundName.name = fund.name;
    fundName.shortName = fund.shortName;
    fundName.subFunds = fund.subFunds;

    return fundName;
  }
}
