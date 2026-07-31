import { FundShareholdingTypeEnum } from '../enumerations/FundShareholdingTypeEnum';

export class FundShareholding {
  id: number;
  closingDate: number;
  closingType: any;
  commitment: number;
  fund: any;
  investorEntity: any;
  stats: any;
  investorGroup: string;
  fundShareholdingType: FundShareholdingTypeEnum;
  constructor() {
    this.commitment = 0;
  }
}
