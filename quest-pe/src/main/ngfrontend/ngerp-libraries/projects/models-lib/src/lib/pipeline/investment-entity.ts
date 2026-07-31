import { FundName } from '../fund/fund-name';

export class InvestmentEntity {
  id: number;
  investmentEntity: FundName;
  investmentSize: number;
  initialTicket: number;
  investmentSizeLcy: number;
  initialTicketLcy: number;
  potentialFollowOnInvestment: number;

  constructor() {}
}
