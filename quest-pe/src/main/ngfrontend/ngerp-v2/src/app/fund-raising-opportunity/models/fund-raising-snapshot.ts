import { isNil } from 'lodash';

export class FundRaisingSnapshot {
  id: number;
  fundName: string;
  investor: string;
  investorVehicle: string;
  amount: number;
  fundRaisingStatus: any;
  low: number;
  high: number;

  constructor() {}

  convertToFrSnapshot(data) {
    this.id = data.id;
    this.amount = data.amount;
    this.fundName = !isNil(data.fundName) ? data.fundName.name : null;
    this.investor =
      !isNil(data.investor) && !isNil(data.investor.investorEntity)
        ? !isNil(data.investorVehicle)
          ? data.investor.investorEntity.name
          : data.investor.investorEntity.name
        : null;
    this.investorVehicle =
      !isNil(data.investor) &&
      !isNil(data.investor.investorEntity) &&
      !isNil(data.investorVehicle)
        ? data.investorVehicle.name
        : null;
    this.fundRaisingStatus = data.fundRaisingStatus;
    this.high = data.high;
    this.low = data.low;
  }
}
