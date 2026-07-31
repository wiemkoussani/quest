import { AIUserDto } from 'models-lib';
export class CommitteeFilter {
  type: string[];
  typeObj: any[];
  startDate: Date;
  locations: any[];
  participants: AIUserDto[];
  dealId: number;
  deals: number[];
  funds: number[];
  companyId: number;
  fundId: number;

  constructor() {
    this.type = [];
    this.typeObj = [];
    this.locations = [];
    this.participants = [];
    this.deals = [];
    this.funds = [];
  }
}
